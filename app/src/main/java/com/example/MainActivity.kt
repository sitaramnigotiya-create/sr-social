package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.repository.AuthState
import com.example.ui.components.SrBottomNavigationBar
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CommentsModalSheet
import com.example.ui.screens.CreatePostScreen
import com.example.ui.screens.EditProfileSheet
import com.example.ui.screens.HomeFeedScreen
import com.example.ui.screens.NotificationsSheet
import com.example.ui.screens.PostPreviewDialog
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ReelsScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.SharePostSheet
import com.example.ui.screens.StoryViewerDialog
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.SrRose
import com.example.ui.theme.SrSocialTheme
import com.example.ui.theme.TextPrimary
import com.example.ui.viewmodel.SrSocialViewModel
import com.example.ui.viewmodel.SrTab
import kotlinx.coroutines.flow.collectLatest

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        setContent {
            SrSocialTheme {
                SrSocialApp()
            }
        }
    }
}

@Composable
fun SrSocialApp(
    viewModel: SrSocialViewModel = viewModel(),
) {
    val authState by viewModel.authState.collectAsStateWithLifecycle()
    val authLoading by viewModel.authLoading.collectAsStateWithLifecycle()
    val authError by viewModel.authError.collectAsStateWithLifecycle()

    when (val state = authState) {
        AuthState.Checking -> {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .background(ObsidianBlack),
            ) {
                CircularProgressIndicator(
                    color = SrRose,
                    strokeWidth = 3.dp,
                    modifier = Modifier.size(34.dp),
                )
            }
        }

        AuthState.SignedOut -> {
            AuthScreen(
                isLoading = authLoading,
                errorMessage = authError,
                onLogin = viewModel::login,
                onSignUp = viewModel::signUp,
                onClearError = viewModel::clearAuthError,
            )
        }

        is AuthState.SignedIn -> {
            key(state.user.uid) {
                AuthenticatedSrSocialApp(
                    viewModel = viewModel,
                    userEmail = state.user.email,
                )
            }
        }
    }
}

@Composable
private fun AuthenticatedSrSocialApp(
    viewModel: SrSocialViewModel,
    userEmail: String,
) {
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val posts by viewModel.posts.collectAsStateWithLifecycle()
    val reels by viewModel.reels.collectAsStateWithLifecycle()
    val stories by viewModel.stories.collectAsStateWithLifecycle()
    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val activeCommentPostId by viewModel.activeCommentPostId.collectAsStateWithLifecycle()
    val activeComments by viewModel.activeComments.collectAsStateWithLifecycle()
    val activeStory by viewModel.activeStory.collectAsStateWithLifecycle()
    val activeSharePost by viewModel.activeSharePost.collectAsStateWithLifecycle()
    val activePreviewPost by viewModel.activePreviewPost.collectAsStateWithLifecycle()
    val showEditProfile by viewModel.showEditProfile.collectAsStateWithLifecycle()
    val showNotifications by viewModel.showNotifications.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.snackbarEvents.collectLatest { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    // Handle system back on secondary tabs by returning to Home feed
    if (currentTab != SrTab.HOME) {
        BackHandler {
            viewModel.selectTab(SrTab.HOME)
        }
    }

    val liveCommentPost = remember(posts, activeCommentPostId) {
        activeCommentPostId?.let { id -> posts.firstOrNull { it.post.id == id } }
    }
    val livePreviewPost = remember(posts, activePreviewPost) {
        activePreviewPost?.let { preview -> posts.firstOrNull { it.post.id == preview.post.id } }
    }

    Scaffold(
        containerColor = ObsidianBlack,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = ObsidianSurfaceElevated,
                    contentColor = TextPrimary,
                    modifier = Modifier.padding(bottom = 8.dp),
                )
            }
        },
        bottomBar = {
            SrBottomNavigationBar(
                currentTab = currentTab,
                profileAvatarKey = profile.avatarResKey,
                profileAvatarUri = profile.avatarUri,
                onSelectTab = viewModel::selectTab,
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianBlack)
                .padding(innerPadding)
                .windowInsetsPadding(WindowInsets.statusBars),
        ) {
            Crossfade(
                targetState = currentTab,
                animationSpec = tween(durationMillis = 180),
                label = "tab_crossfade",
            ) { tab ->
                when (tab) {
                    SrTab.HOME -> HomeFeedScreen(
                        posts = posts,
                        stories = stories,
                        onToggleLike = viewModel::togglePostLike,
                        onDoubleTapLike = viewModel::doubleTapLike,
                        onToggleSave = viewModel::togglePostSave,
                        onOpenComments = viewModel::openComments,
                        onSharePost = viewModel::openShareSheet,
                        onStoryClick = viewModel::openStory,
                        onDeletePost = viewModel::deletePost,
                        onOpenNotifications = viewModel::openNotifications,
                        onOpenCreate = { viewModel.selectTab(SrTab.CREATE) },
                    )

                    SrTab.SEARCH -> SearchScreen(
                        posts = posts,
                        query = searchQuery,
                        selectedCategory = selectedCategory,
                        onQueryChange = viewModel::updateSearchQuery,
                        onCategorySelected = viewModel::selectCategory,
                        onPostClick = viewModel::openPostPreview,
                    )

                    SrTab.CREATE -> CreatePostScreen(
                        onPublish = viewModel::createPost,
                    )

                    SrTab.REELS -> ReelsScreen(
                        reels = reels,
                        onToggleLike = viewModel::togglePostLike,
                        onDoubleTapLike = viewModel::doubleTapLike,
                        onToggleSave = viewModel::togglePostSave,
                        onOpenComments = viewModel::openComments,
                        onSharePost = viewModel::openShareSheet,
                        onOpenCreateReel = { viewModel.selectTab(SrTab.CREATE) },
                    )

                    SrTab.PROFILE -> ProfileScreen(
                        profile = profile,
                        userEmail = userEmail,
                        allPosts = posts,
                        onEditProfile = viewModel::openEditProfile,
                        onShareProfile = { viewModel.emitMessage("Profile link copied: srsocial.app/@${profile.handle}") },
                        onCreatePost = { viewModel.selectTab(SrTab.CREATE) },
                        onPostClick = viewModel::openPostPreview,
                        onLogout = viewModel::logout,
                    )
                }
            }
        }
    }

    // Shared Interactive Modals
    CommentsModalSheet(
        post = liveCommentPost,
        comments = activeComments,
        currentProfile = profile,
        onDismiss = viewModel::closeComments,
        onAddComment = viewModel::submitComment,
        onToggleCommentLike = viewModel::toggleCommentLike,
    )

    StoryViewerDialog(
        story = activeStory,
        onDismiss = viewModel::closeStory,
        onSendReply = viewModel::emitMessage,
    )

    SharePostSheet(
        post = activeSharePost,
        onDismiss = viewModel::closeShareSheet,
        onSendTo = viewModel::notifyShareSent,
    )

    NotificationsSheet(
        visible = showNotifications,
        onDismiss = viewModel::closeNotifications,
    )

    PostPreviewDialog(
        post = livePreviewPost,
        onDismiss = viewModel::closePostPreview,
        onToggleLike = viewModel::togglePostLike,
        onDoubleTapLike = viewModel::doubleTapLike,
        onToggleSave = viewModel::togglePostSave,
        onOpenComments = { postId ->
            viewModel.closePostPreview()
            viewModel.openComments(postId)
        },
        onSharePost = { post ->
            viewModel.closePostPreview()
            viewModel.openShareSheet(post)
        },
        onDeletePost = viewModel::deletePost,
    )

    EditProfileSheet(
        visible = showEditProfile,
        profile = profile,
        onDismiss = viewModel::closeEditProfile,
        onSave = viewModel::saveProfile,
    )
}
