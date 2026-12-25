package com.example.ui.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MediaAssets
import com.example.data.model.PostWithMeta
import com.example.data.model.StoryEntity
import com.example.ui.components.AnimatedLikeButton
import com.example.ui.components.AvatarWithRing
import com.example.ui.components.DoubleTapHeartBurst
import com.example.ui.components.SrAsyncImage
import com.example.ui.components.VerifiedBadge
import com.example.ui.theme.BrandAccentGradient
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianOutlineVariant
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.SrAmber
import com.example.ui.theme.SrCoral
import com.example.ui.theme.SrRose
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun HomeFeedScreen(
    posts: List<PostWithMeta>,
    stories: List<StoryEntity>,
    onToggleLike: (Long) -> Unit,
    onDoubleTapLike: (Long) -> Unit,
    onToggleSave: (Long, Boolean) -> Unit,
    onOpenComments: (Long) -> Unit,
    onSharePost: (PostWithMeta) -> Unit,
    onStoryClick: (StoryEntity) -> Unit,
    onDeletePost: (Long) -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenCreate: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack),
    ) {
        HomeTopBar(
            onOpenNotifications = onOpenNotifications,
            onOpenMessages = {
                if (posts.isNotEmpty()) onSharePost(posts.first())
            },
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("home_feed_list"),
            contentPadding = PaddingValues(bottom = 24.dp),
        ) {
            item(key = "stories_tray") {
                StoriesTray(
                    stories = stories,
                    onStoryClick = { story ->
                        if (story.isOwnStory) onOpenCreate() else onStoryClick(story)
                    },
                )
                HorizontalDivider(
                    thickness = 0.5.dp,
                    color = ObsidianOutlineVariant,
                )
            }

            if (posts.isEmpty()) {
                item(key = "empty_feed") {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 72.dp, horizontal = 32.dp),
                    ) {
                        Text(
                            text = "Your feed is warming up",
                            style = MaterialTheme.typography.headlineSmall,
                            color = TextPrimary,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Tap the + button below to share your first moment on SR Social.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                        )
                    }
                }
            } else {
                items(items = posts, key = { it.post.id }) { item ->
                    FeedPostCard(
                        item = item,
                        onToggleLike = { onToggleLike(item.post.id) },
                        onDoubleTapLike = { onDoubleTapLike(item.post.id) },
                        onToggleSave = { onToggleSave(item.post.id, item.post.isSaved) },
                        onOpenComments = { onOpenComments(item.post.id) },
                        onSharePost = { onSharePost(item) },
                        onDeletePost = { onDeletePost(item.post.id) },
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeTopBar(
    onOpenNotifications: () -> Unit,
    onOpenMessages: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .background(ObsidianBlack)
            .padding(start = 16.dp, end = 6.dp, top = 8.dp, bottom = 6.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "SR",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    brush = BrandAccentGradient,
                    letterSpacing = (-0.6).sp,
                ),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Social",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-0.4).sp,
                ),
                color = TextPrimary,
            )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(contentAlignment = Alignment.Center) {
                IconButton(
                    onClick = onOpenNotifications,
                    modifier = Modifier.testTag("home_notifications_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Notifications,
                        contentDescription = "Notifications",
                        tint = TextPrimary,
                        modifier = Modifier.size(25.dp),
                    )
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = (-12).dp, y = 12.dp)
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(SrRose),
                )
            }

            IconButton(
                onClick = onOpenMessages,
                modifier = Modifier.testTag("home_messages_button"),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Send,
                    contentDescription = "Share post",
                    tint = TextPrimary,
                    modifier = Modifier.size(23.dp),
                )
            }
        }
    }
}

@Composable
private fun StoriesTray(
    stories: List<StoryEntity>,
    onStoryClick: (StoryEntity) -> Unit,
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("stories_row"),
    ) {
        items(items = stories, key = { it.id }) { story ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .width(74.dp)
                    .clickable(onClick = { onStoryClick(story) })
                    .testTag("story_item_${story.id}"),
            ) {
                AvatarWithRing(
                    avatarResKey = story.avatarResKey,
                    contentDescription = "${story.handle} story",
                    size = 62.dp,
                    showRing = !story.isOwnStory,
                    isViewed = story.isViewed,
                    isOwnStory = story.isOwnStory,
                    isLive = story.isLive,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = story.handle,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (story.isViewed) TextMuted else TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun FeedPostCard(
    item: PostWithMeta,
    onToggleLike: () -> Unit,
    onDoubleTapLike: () -> Unit,
    onToggleSave: () -> Unit,
    onOpenComments: () -> Unit,
    onSharePost: () -> Unit,
    onDeletePost: () -> Unit,
) {
    val post = item.post
    val haptics = LocalHapticFeedback.current
    var heartBurstTrigger by remember { mutableIntStateOf(0) }
    var captionExpanded by remember { mutableStateOf(false) }
    var showMenu by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 14.dp)
            .testTag("feed_post_card_${post.id}"),
    ) {
        // Post header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 4.dp, top = 10.dp, bottom = 8.dp),
        ) {
            AvatarWithRing(
                avatarResKey = post.authorAvatarKey,
                contentDescription = "${post.authorHandle} avatar",
                size = 36.dp,
                showRing = !post.isOwnPost,
                isViewed = false,
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = post.authorHandle,
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (post.authorVerified) {
                        Spacer(modifier = Modifier.width(4.dp))
                        VerifiedBadge(size = 14.dp)
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "• ${MediaAssets.formatRelativeTime(post.timestampMillis)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                    )
                }
                if (post.location.isNotBlank()) {
                    Text(
                        text = post.location,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Box {
                IconButton(
                    onClick = { showMenu = true },
                    modifier = Modifier.testTag("post_more_${post.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.MoreHoriz,
                        contentDescription = "More options",
                        tint = TextSecondary,
                    )
                }
                DropdownMenu(
                    expanded = showMenu,
                    onDismissRequest = { showMenu = false },
                    modifier = Modifier.background(ObsidianSurfaceElevated),
                ) {
                    DropdownMenuItem(
                        text = { Text("Save post", color = TextPrimary) },
                        onClick = {
                            showMenu = false
                            onToggleSave()
                        },
                    )
                    DropdownMenuItem(
                        text = { Text("Share post", color = TextPrimary) },
                        onClick = {
                            showMenu = false
                            onSharePost()
                        },
                    )
                    if (post.isOwnPost) {
                        DropdownMenuItem(
                            text = { Text("Delete post", color = SrRose) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.DeleteOutline,
                                    contentDescription = null,
                                    tint = SrRose,
                                )
                            },
                            onClick = {
                                showMenu = false
                                onDeletePost()
                            },
                        )
                    }
                }
            }
        }

        // Photo with double-tap-to-like + animated heart burst overlay
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp)
                .clip(RoundedCornerShape(18.dp))
                .aspectRatio(post.aspectRatio.coerceIn(0.72f, 1.25f))
                .background(ObsidianSurfaceElevated)
                .pointerInput(post.id) {
                    detectTapGestures(
                        onDoubleTap = {
                            heartBurstTrigger += 1
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onDoubleTapLike()
                        }
                    )
                }
                .testTag("post_media_${post.id}"),
        ) {
            SrAsyncImage(
                imageResKey = post.imageResKey,
                imageUri = post.imageUri,
                filterPreset = post.filterPreset,
                contentDescription = post.caption,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )

            // Subtle bottom cinema vignette for depth
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(64.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.28f))
                        )
                    ),
            )

            if (post.isReel && post.audioTitle.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color.Black.copy(alpha = 0.55f),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(12.dp),
                ) {
                    Text(
                        text = "♪  ${post.audioTitle}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                }
            }

            DoubleTapHeartBurst(triggerKey = heartBurstTrigger)
        }

        // Action bar: like, comment, share, save
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 2.dp),
        ) {
            AnimatedLikeButton(
                isLiked = post.isLiked,
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onToggleLike()
                },
                testTag = "like_button_${post.id}",
            )

            IconButton(
                onClick = onOpenComments,
                modifier = Modifier.testTag("comment_button_${post.id}"),
            ) {
                Icon(
                    imageVector = Icons.Outlined.ChatBubbleOutline,
                    contentDescription = "Open comments",
                    tint = TextPrimary,
                    modifier = Modifier.size(24.dp),
                )
            }

            IconButton(
                onClick = onSharePost,
                modifier = Modifier.testTag("share_button_${post.id}"),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Send,
                    contentDescription = "Share post",
                    tint = TextPrimary,
                    modifier = Modifier.size(23.dp),
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            IconButton(
                onClick = onToggleSave,
                modifier = Modifier.testTag("save_button_${post.id}"),
            ) {
                Icon(
                    imageVector = if (post.isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                    contentDescription = if (post.isSaved) "Remove saved post" else "Save post",
                    tint = if (post.isSaved) SrAmber else TextPrimary,
                    modifier = Modifier.size(25.dp),
                )
            }
        }

        // Likes count + caption + comments preview
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .animateContentSize(),
        ) {
            Text(
                text = "${MediaAssets.formatExactCount(post.likesCount)} ${if (post.likesCount == 1) "like" else "likes"}",
                style = MaterialTheme.typography.labelLarge,
                color = TextPrimary,
                modifier = Modifier.testTag("likes_count_${post.id}"),
            )

            Spacer(modifier = Modifier.height(5.dp))

            val captionAnnotated = buildAnnotatedString {
                withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = TextPrimary)) {
                    append(post.authorHandle)
                    append("  ")
                }
                withStyle(SpanStyle(color = TextPrimary.copy(alpha = 0.92f))) {
                    append(post.caption)
                }
            }

            Text(
                text = captionAnnotated,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = if (captionExpanded) 8 else 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.clickable { captionExpanded = !captionExpanded },
            )

            if (post.tags.isNotBlank()) {
                val tagLine = post.tags.split(",")
                    .map { it.trim() }
                    .filter { it.isNotEmpty() }
                    .take(4)
                    .joinToString(" ") { "#$it" }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = tagLine,
                    style = MaterialTheme.typography.bodySmall,
                    color = SrCoral.copy(alpha = 0.88f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            val commentsPrompt = if (item.commentCount > 0) {
                "View all ${item.commentCount} ${if (item.commentCount == 1) "comment" else "comments"}"
            } else {
                "Add a comment…"
            }
            Text(
                text = commentsPrompt,
                style = MaterialTheme.typography.bodyMedium,
                color = TextMuted,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenComments)
                    .padding(vertical = 4.dp)
                    .testTag("view_comments_${post.id}"),
            )
        }

        Spacer(modifier = Modifier.height(6.dp))
        HorizontalDivider(
            thickness = 0.5.dp,
            color = ObsidianOutlineVariant.copy(alpha = 0.65f),
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}
