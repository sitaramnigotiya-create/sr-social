package com.example.data.repository

import com.example.data.MediaAssets
import com.example.data.local.SrSocialDao
import com.example.data.model.CommentEntity
import com.example.data.model.PostEntity
import com.example.data.model.PostWithMeta
import com.example.data.model.StoryEntity
import com.example.data.model.UserProfileEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class SrSocialRepository(private val dao: SrSocialDao) {

    val postsWithMeta: Flow<List<PostWithMeta>> = combine(
        dao.observeAllPosts(),
        dao.observeCommentCounts(),
    ) { posts, counts ->
        val countMap = counts.associate { it.postId to it.count }
        posts.map { post ->
            PostWithMeta(post = post, commentCount = countMap[post.id] ?: 0)
        }
    }

    val reelsWithMeta: Flow<List<PostWithMeta>> = combine(
        dao.observeReels(),
        dao.observeCommentCounts(),
    ) { reels, counts ->
        val countMap = counts.associate { it.postId to it.count }
        reels.map { reel ->
            PostWithMeta(post = reel, commentCount = countMap[reel.id] ?: 0)
        }
    }

    val stories: Flow<List<StoryEntity>> = dao.observeStories()

    val profile: Flow<UserProfileEntity?> = dao.observeProfile()

    fun commentsForPost(postId: Long): Flow<List<CommentEntity>> =
        dao.observeCommentsForPost(postId)

    suspend fun toggleLike(postId: Long) {
        dao.togglePostLike(postId)
    }

    suspend fun ensureLiked(postId: Long) {
        dao.ensurePostLiked(postId)
    }

    suspend fun toggleSave(postId: Long) {
        dao.togglePostSave(postId)
    }

    suspend fun toggleCommentLike(commentId: Long) {
        dao.toggleCommentLike(commentId)
    }

    suspend fun markStoryViewed(storyId: Long) {
        dao.markStoryViewed(storyId)
    }

    suspend fun addComment(postId: Long, text: String, authorHandle: String, authorAvatarKey: String) {
        val cleaned = text.trim()
        if (cleaned.isEmpty()) return
        dao.insertComment(
            CommentEntity(
                postId = postId,
                authorHandle = authorHandle,
                authorAvatarKey = authorAvatarKey,
                authorVerified = true,
                text = cleaned,
                likesCount = 0,
                isLiked = false,
                timestampMillis = System.currentTimeMillis(),
            )
        )
    }

    suspend fun createPost(
        authorHandle: String,
        authorName: String,
        authorAvatarKey: String,
        imageResKey: String,
        imageUri: String?,
        filterPreset: String,
        caption: String,
        location: String,
        tags: String,
        isReel: Boolean,
    ): Long {
        val cleanedCaption = caption.trim().ifEmpty { "Captured on SR Social." }
        return dao.insertPost(
            PostEntity(
                authorHandle = authorHandle,
                authorName = authorName,
                authorAvatarKey = authorAvatarKey,
                authorVerified = true,
                location = location.trim(),
                imageResKey = imageResKey,
                imageUri = imageUri,
                filterPreset = filterPreset,
                caption = cleanedCaption,
                tags = tags.trim(),
                likesCount = 1,
                isLiked = true,
                isSaved = false,
                isReel = isReel,
                isOwnPost = true,
                audioTitle = if (isReel) "Original Audio · @$authorHandle" else "",
                reelViewsLabel = if (isReel) "1.2K views" else "",
                aspectRatio = if (isReel) 0.5625f else 0.8f,
                timestampMillis = System.currentTimeMillis(),
            )
        )
    }

    suspend fun deletePost(postId: Long) {
        dao.deletePostById(postId)
    }

    suspend fun updateProfile(
        displayName: String,
        handle: String,
        bio: String,
        website: String,
    ) {
        val safeHandle = handle.trim().removePrefix("@").ifBlank { "sr.creator" }
        val safeName = displayName.trim().ifBlank { "SR Creator" }
        dao.updateProfileText(
            displayName = safeName,
            handle = safeHandle,
            bio = bio.trim(),
            website = website.trim(),
        )
    }

    suspend fun syncAuthProfile(displayName: String, handle: String) {
        if (dao.countProfiles() == 0) {
            ensureSeeded()
        }
        val safeHandle = handle.trim().removePrefix("@").ifBlank { "sr.creator" }
        val safeName = displayName.trim().ifBlank { "SR Creator" }
        dao.updateProfileText(
            displayName = safeName,
            handle = safeHandle,
            bio = "Visual stories, night streets & quiet architecture.\nShot on mobile · Curated in dark mode.",
            website = "srsocial.app",
        )
    }

    suspend fun ensureSeeded() {
        val now = System.currentTimeMillis()
        if (dao.countProfiles() == 0) {
            dao.upsertProfile(
                UserProfileEntity(
                    id = 1,
                    handle = "sr.creator",
                    displayName = "SR Social Studio",
                    bio = "Visual stories, night streets & quiet architecture.\nShot on mobile · Curated in dark mode.",
                    website = "srsocial.app",
                    avatarResKey = MediaAssets.KEY_BRAND_ICON,
                    followersCount = 18420,
                    followingCount = 312,
                )
            )
        }

        if (dao.countPosts() > 0) return

        dao.insertStories(
            listOf(
                StoryEntity(
                    handle = "Your story",
                    displayName = "SR Studio",
                    avatarResKey = MediaAssets.KEY_BRAND_ICON,
                    mediaResKey = MediaAssets.KEY_ARCHITECTURE,
                    caption = "Afternoon light study inside the curved atrium.",
                    isViewed = false,
                    isOwnStory = true,
                    sortOrder = 0,
                ),
                StoryEntity(
                    handle = "kenji.lens",
                    displayName = "Kenji Sato",
                    avatarResKey = MediaAssets.KEY_TOKYO,
                    mediaResKey = MediaAssets.KEY_TOKYO,
                    caption = "Midnight rain in Shinjuku hits different on 35mm.",
                    isViewed = false,
                    isLive = true,
                    sortOrder = 1,
                ),
                StoryEntity(
                    handle = "roast.club",
                    displayName = "Nora Patel",
                    avatarResKey = MediaAssets.KEY_ESPRESSO,
                    mediaResKey = MediaAssets.KEY_ESPRESSO,
                    caption = "First dial-in of our Ethiopian single origin.",
                    isViewed = false,
                    sortOrder = 2,
                ),
                StoryEntity(
                    handle = "alpine.drift",
                    displayName = "Lukas Weber",
                    avatarResKey = MediaAssets.KEY_ALPINE,
                    mediaResKey = MediaAssets.KEY_ALPINE,
                    caption = "Blue hour reflection at 2,800m elevation.",
                    isViewed = false,
                    sortOrder = 3,
                ),
                StoryEntity(
                    handle = "mono.forms",
                    displayName = "Maya Lin",
                    avatarResKey = MediaAssets.KEY_ARCHITECTURE,
                    mediaResKey = MediaAssets.KEY_ARCHITECTURE,
                    caption = "Concrete geometry at golden hour.",
                    isViewed = true,
                    sortOrder = 4,
                ),
            )
        )

        val insertedIds = dao.insertPosts(
            listOf(
                PostEntity(
                    authorHandle = "kenji.lens",
                    authorName = "Kenji Sato",
                    authorAvatarKey = MediaAssets.KEY_TOKYO,
                    authorVerified = true,
                    location = "Shinjuku, Tokyo",
                    imageResKey = MediaAssets.KEY_TOKYO,
                    filterPreset = "none",
                    caption = "Rain turns every alley into a cinema screen. Caught this crossing just after midnight while chasing neon reflections.",
                    tags = "nightphotography,tokyo,neon,street",
                    likesCount = 12847,
                    isLiked = false,
                    isSaved = true,
                    isReel = true,
                    audioTitle = "Midnight Rain · Lofi Tape 04",
                    reelViewsLabel = "148K views",
                    aspectRatio = 0.8f,
                    timestampMillis = now - 38 * 60_000L,
                ),
                PostEntity(
                    authorHandle = "alpine.drift",
                    authorName = "Lukas Weber",
                    authorAvatarKey = MediaAssets.KEY_ALPINE,
                    authorVerified = true,
                    location = "Fitz Roy, Patagonia",
                    imageResKey = MediaAssets.KEY_ALPINE,
                    filterPreset = "none",
                    caption = "Ten minutes of rose alpenglow before the stars took over the entire valley. Still can't believe how calm the lake stayed.",
                    tags = "mountains,travel,alpenglow,landscape",
                    likesCount = 24910,
                    isLiked = true,
                    isSaved = false,
                    isReel = true,
                    audioTitle = "Glacier Echoes · Ambient Mix",
                    reelViewsLabel = "312K views",
                    aspectRatio = 0.8f,
                    timestampMillis = now - 3 * 3_600_000L,
                ),
                PostEntity(
                    authorHandle = "roast.club",
                    authorName = "Nora Patel",
                    authorAvatarKey = MediaAssets.KEY_ESPRESSO,
                    authorVerified = false,
                    location = "Kiyosumi-Shirakawa",
                    imageResKey = MediaAssets.KEY_ESPRESSO,
                    filterPreset = "warm",
                    caption = "Golden hour steam and a clean rosetta pour on dark slate. Slow mornings always produce the best frames.",
                    tags = "coffee,espresso,minimal,lifestyle",
                    likesCount = 4682,
                    isLiked = false,
                    isSaved = false,
                    isReel = true,
                    audioTitle = "Vinyl Espresso · Warm Loop",
                    reelViewsLabel = "64K views",
                    aspectRatio = 0.8f,
                    timestampMillis = now - 7 * 3_600_000L,
                ),
                PostEntity(
                    authorHandle = "mono.forms",
                    authorName = "Maya Lin",
                    authorAvatarKey = MediaAssets.KEY_ARCHITECTURE,
                    authorVerified = true,
                    location = "Museum Atrium, Zurich",
                    imageResKey = MediaAssets.KEY_ARCHITECTURE,
                    filterPreset = "none",
                    caption = "When raw concrete meets a single diagonal shaft of sunset light, the whole hallway becomes a sculpture.",
                    tags = "architecture,minimal,design,shadows",
                    likesCount = 9340,
                    isLiked = false,
                    isSaved = true,
                    isReel = true,
                    audioTitle = "Quiet Gallery · Synth Pad",
                    reelViewsLabel = "92K views",
                    aspectRatio = 0.8f,
                    timestampMillis = now - 18 * 3_600_000L,
                ),
                PostEntity(
                    authorHandle = "sr.creator",
                    authorName = "SR Social Studio",
                    authorAvatarKey = MediaAssets.KEY_BRAND_ICON,
                    authorVerified = true,
                    location = "Tokyo Bay",
                    imageResKey = MediaAssets.KEY_TOKYO,
                    filterPreset = "noir",
                    caption = "Testing a high-contrast monochrome edit from last week's rain walk. Shadows hold so much texture in noir mode.",
                    tags = "monochrome,street,noir,editorial",
                    likesCount = 3194,
                    isLiked = false,
                    isSaved = false,
                    isReel = false,
                    isOwnPost = true,
                    aspectRatio = 0.85f,
                    timestampMillis = now - 26 * 3_600_000L,
                ),
                PostEntity(
                    authorHandle = "sr.creator",
                    authorName = "SR Social Studio",
                    authorAvatarKey = MediaAssets.KEY_BRAND_ICON,
                    authorVerified = true,
                    location = "Zurich",
                    imageResKey = MediaAssets.KEY_ARCHITECTURE,
                    filterPreset = "cool",
                    caption = "Curved glass, quiet footsteps, and cool slate shadows before closing hour.",
                    tags = "architecture,slate,design,gallery",
                    likesCount = 5421,
                    isLiked = true,
                    isSaved = true,
                    isReel = false,
                    isOwnPost = true,
                    aspectRatio = 0.85f,
                    timestampMillis = now - 48 * 3_600_000L,
                ),
            )
        )

        if (insertedIds.size >= 4) {
            dao.insertComments(
                listOf(
                    CommentEntity(
                        postId = insertedIds[0],
                        authorHandle = "mono.forms",
                        authorAvatarKey = MediaAssets.KEY_ARCHITECTURE,
                        authorVerified = true,
                        text = "The magenta reflection on the wet pavement is unreal. Pure cinema.",
                        likesCount = 84,
                        timestampMillis = now - 24 * 60_000L,
                    ),
                    CommentEntity(
                        postId = insertedIds[0],
                        authorHandle = "roast.club",
                        authorAvatarKey = MediaAssets.KEY_ESPRESSO,
                        text = "Need the exact shutter speed you used for this rain shot!",
                        likesCount = 19,
                        timestampMillis = now - 16 * 60_000L,
                    ),
                    CommentEntity(
                        postId = insertedIds[0],
                        authorHandle = "alpine.drift",
                        authorAvatarKey = MediaAssets.KEY_ALPINE,
                        authorVerified = true,
                        text = "Frame-worthy. Reminds me why Tokyo at night never gets old.",
                        likesCount = 42,
                        timestampMillis = now - 9 * 60_000L,
                    ),
                    CommentEntity(
                        postId = insertedIds[1],
                        authorHandle = "kenji.lens",
                        authorAvatarKey = MediaAssets.KEY_TOKYO,
                        authorVerified = true,
                        text = "That mirror reflection is razor sharp. Worth the freezing hike!",
                        likesCount = 112,
                        timestampMillis = now - 2 * 3_600_000L,
                    ),
                    CommentEntity(
                        postId = insertedIds[1],
                        authorHandle = "sr.creator",
                        authorAvatarKey = MediaAssets.KEY_BRAND_ICON,
                        authorVerified = true,
                        text = "Instant favorite on the feed today.",
                        likesCount = 31,
                        timestampMillis = now - 85 * 60_000L,
                    ),
                    CommentEntity(
                        postId = insertedIds[2],
                        authorHandle = "mono.forms",
                        authorAvatarKey = MediaAssets.KEY_ARCHITECTURE,
                        authorVerified = true,
                        text = "The steam catching that side light makes the whole shot.",
                        likesCount = 27,
                        timestampMillis = now - 5 * 3_600_000L,
                    ),
                    CommentEntity(
                        postId = insertedIds[3],
                        authorHandle = "alpine.drift",
                        authorAvatarKey = MediaAssets.KEY_ALPINE,
                        authorVerified = true,
                        text = "Those sweeping lines and warm shadows are perfection.",
                        likesCount = 49,
                        timestampMillis = now - 12 * 3_600_000L,
                    ),
                )
            )
        }
    }
}
