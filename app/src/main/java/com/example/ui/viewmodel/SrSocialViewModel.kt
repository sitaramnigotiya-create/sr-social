package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.MediaAssets
import com.example.data.local.SrSocialDatabase
import com.example.data.model.CommentEntity
import com.example.data.model.PostWithMeta
import com.example.data.model.StoryEntity
import com.example.data.model.UserProfileEntity
import com.example.data.repository.AuthRepository
import com.example.data.repository.AuthState
import com.example.data.repository.AuthUser
import com.example.data.repository.SrSocialRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class SrTab {
    HOME,
    SEARCH,
    CREATE,
    REELS,
    PROFILE,
}

@OptIn(ExperimentalCoroutinesApi::class)
class SrSocialViewModel(application: Application) : AndroidViewModel(application) {

    private val authRepository = AuthRepository(application.applicationContext)
    private val repository = SrSocialRepository(
        SrSocialDatabase.getInstance(application).srSocialDao()
    )

    private var removeAuthListener: (() -> Unit)? = null

    private val _authState = MutableStateFlow<AuthState>(AuthState.Checking)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    private val _authLoading = MutableStateFlow(false)
    val authLoading: StateFlow<Boolean> = _authLoading.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    private val _currentTab = MutableStateFlow(SrTab.HOME)
    val currentTab: StateFlow<SrTab> = _currentTab.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _activeCommentPostId = MutableStateFlow<Long?>(null)
    val activeCommentPostId: StateFlow<Long?> = _activeCommentPostId.asStateFlow()

    private val _activeStory = MutableStateFlow<StoryEntity?>(null)
    val activeStory: StateFlow<StoryEntity?> = _activeStory.asStateFlow()

    private val _activeSharePost = MutableStateFlow<PostWithMeta?>(null)
    val activeSharePost: StateFlow<PostWithMeta?> = _activeSharePost.asStateFlow()

    private val _activePreviewPost = MutableStateFlow<PostWithMeta?>(null)
    val activePreviewPost: StateFlow<PostWithMeta?> = _activePreviewPost.asStateFlow()

    private val _showEditProfile = MutableStateFlow(false)
    val showEditProfile: StateFlow<Boolean> = _showEditProfile.asStateFlow()

    private val _showNotifications = MutableStateFlow(false)
    val showNotifications: StateFlow<Boolean> = _showNotifications.asStateFlow()

    private val _snackbarEvents = MutableSharedFlow<String>()
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    val posts: StateFlow<List<PostWithMeta>> = repository.postsWithMeta
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val reels: StateFlow<List<PostWithMeta>> = repository.reelsWithMeta
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val stories: StateFlow<List<StoryEntity>> = repository.stories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val defaultProfile = UserProfileEntity(
        id = 1,
        handle = "sr.creator",
        displayName = "SR Social Studio",
        bio = "Visual stories, night streets & quiet architecture.\nShot on mobile · Curated in dark mode.",
        website = "srsocial.app",
        avatarResKey = MediaAssets.KEY_BRAND_ICON,
        followersCount = 18420,
        followingCount = 312,
    )

    val profile: StateFlow<UserProfileEntity> = combine(
        repository.profile,
        _authState,
    ) { localProfile, auth ->
        val base = localProfile ?: defaultProfile
        if (auth is AuthState.SignedIn) {
            base.copy(
                displayName = auth.user.name,
                handle = auth.user.username,
            )
        } else {
            base
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), defaultProfile)

    val activeComments: StateFlow<List<CommentEntity>> = _activeCommentPostId
        .flatMapLatest { postId ->
            if (postId == null) flowOf(emptyList()) else repository.commentsForPost(postId)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        viewModelScope.launch(Dispatchers.IO) {
            repository.ensureSeeded()
        }
        observeFirebaseSession()
    }

    private fun observeFirebaseSession() {
        val current = authRepository.currentFirebaseUser()
        if (current == null) {
            _authState.value = AuthState.SignedOut
        } else {
            viewModelScope.launch(Dispatchers.IO) {
                val user = authRepository.loadUserProfile(current)
                applySignedInUser(user, resetToHome = false)
            }
        }

        removeAuthListener = authRepository.addAuthStateListener { firebaseUser ->
            if (firebaseUser == null) {
                // Only flip to SignedOut if not currently mid-sign-up/sign-in transition
                if (!_authLoading.value) {
                    _authState.value = AuthState.SignedOut
                }
            }
        }
    }

    private suspend fun applySignedInUser(user: AuthUser, resetToHome: Boolean) {
        repository.syncAuthProfile(
            displayName = user.name,
            handle = user.username,
        )
        _authState.value = AuthState.SignedIn(user)
        _authError.value = null
        if (resetToHome) {
            _currentTab.value = SrTab.HOME
        }
    }

    fun clearAuthError() {
        _authError.value = null
    }

    fun login(email: String, password: String) {
        if (_authLoading.value) return
        _authLoading.value = true
        _authError.value = null

        viewModelScope.launch(Dispatchers.IO) {
            val result = authRepository.signInWithEmail(email, password)
            result.fold(
                onSuccess = { user ->
                    applySignedInUser(user, resetToHome = true)
                    _authLoading.value = false
                },
                onFailure = { error ->
                    _authError.value = error.message ?: "Unable to log in. Please try again."
                    _authLoading.value = false
                },
            )
        }
    }

    fun signUp(fullName: String, username: String, email: String, password: String) {
        if (_authLoading.value) return
        _authLoading.value = true
        _authError.value = null

        viewModelScope.launch(Dispatchers.IO) {
            val result = authRepository.signUpWithEmail(fullName, username, email, password)
            result.fold(
                onSuccess = { user ->
                    applySignedInUser(user, resetToHome = true)
                    _authLoading.value = false
                },
                onFailure = { error ->
                    _authError.value = error.message ?: "Unable to create account. Please try again."
                    _authLoading.value = false
                },
            )
        }
    }

    fun logout() {
        viewModelScope.launch(Dispatchers.IO) {
            authRepository.signOut()
            _activeCommentPostId.value = null
            _activeStory.value = null
            _activeSharePost.value = null
            _activePreviewPost.value = null
            _showEditProfile.value = false
            _showNotifications.value = false
            _currentTab.value = SrTab.HOME
            _authError.value = null
            _authState.value = AuthState.SignedOut
        }
    }

    override fun onCleared() {
        removeAuthListener?.invoke()
        removeAuthListener = null
        super.onCleared()
    }

    fun selectTab(tab: SrTab) {
        _currentTab.value = tab
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectCategory(category: String) {
        _selectedCategory.value = category
    }

    fun togglePostLike(postId: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.toggleLike(postId)
        }
    }

    fun doubleTapLike(postId: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.ensureLiked(postId)
        }
    }

    fun togglePostSave(postId: Long, currentlySaved: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.toggleSave(postId)
            _snackbarEvents.emit(if (currentlySaved) "Removed from saved" else "Saved to collection")
        }
    }

    fun openComments(postId: Long) {
        _activeCommentPostId.value = postId
    }

    fun closeComments() {
        _activeCommentPostId.value = null
    }

    fun submitComment(postId: Long, text: String) {
        val currentProfile = profile.value
        viewModelScope.launch(Dispatchers.IO) {
            repository.addComment(
                postId = postId,
                text = text,
                authorHandle = currentProfile.handle,
                authorAvatarKey = currentProfile.avatarResKey,
            )
        }
    }

    fun toggleCommentLike(commentId: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.toggleCommentLike(commentId)
        }
    }

    fun openStory(story: StoryEntity) {
        _activeStory.value = story
        viewModelScope.launch(Dispatchers.IO) {
            repository.markStoryViewed(story.id)
        }
    }

    fun closeStory() {
        _activeStory.value = null
    }

    fun openShareSheet(post: PostWithMeta) {
        _activeSharePost.value = post
    }

    fun closeShareSheet() {
        _activeSharePost.value = null
    }

    fun notifyShareSent(recipientName: String) {
        _activeSharePost.value = null
        viewModelScope.launch {
            _snackbarEvents.emit("Sent to $recipientName")
        }
    }

    fun openPostPreview(post: PostWithMeta) {
        _activePreviewPost.value = post
    }

    fun closePostPreview() {
        _activePreviewPost.value = null
    }

    fun openEditProfile() {
        _showEditProfile.value = true
    }

    fun closeEditProfile() {
        _showEditProfile.value = false
    }

    fun saveProfile(displayName: String, handle: String, bio: String, website: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateProfile(displayName, handle, bio, website)
            val currentAuth = _authState.value
            if (currentAuth is AuthState.SignedIn) {
                val safeName = displayName.trim().ifBlank { currentAuth.user.name }
                val safeHandle = handle.trim().removePrefix("@").lowercase().ifBlank { currentAuth.user.username }
                authRepository.updateCloudProfile(
                    uid = currentAuth.user.uid,
                    displayName = safeName,
                    username = safeHandle,
                    bio = bio,
                    website = website,
                )
                _authState.value = AuthState.SignedIn(
                    currentAuth.user.copy(name = safeName, username = safeHandle)
                )
            }
            _showEditProfile.value = false
            _snackbarEvents.emit("Profile updated")
        }
    }

    fun openNotifications() {
        _showNotifications.value = true
    }

    fun closeNotifications() {
        _showNotifications.value = false
    }

    fun createPost(
        imageResKey: String,
        imageUri: String?,
        filterPreset: String,
        caption: String,
        location: String,
        tags: String,
        isReel: Boolean,
    ) {
        val currentProfile = profile.value
        viewModelScope.launch(Dispatchers.IO) {
            repository.createPost(
                authorHandle = currentProfile.handle,
                authorName = currentProfile.displayName,
                authorAvatarKey = currentProfile.avatarResKey,
                imageResKey = imageResKey,
                imageUri = imageUri,
                filterPreset = filterPreset,
                caption = caption,
                location = location,
                tags = tags,
                isReel = isReel,
            )
            _currentTab.value = if (isReel) SrTab.REELS else SrTab.HOME
            _snackbarEvents.emit(if (isReel) "Reel published!" else "Post shared to feed!")
        }
    }

    fun deletePost(postId: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deletePost(postId)
            _activePreviewPost.value = null
            _snackbarEvents.emit("Post removed")
        }
    }

    fun emitMessage(message: String) {
        viewModelScope.launch {
            _snackbarEvents.emit(message)
        }
    }
}
