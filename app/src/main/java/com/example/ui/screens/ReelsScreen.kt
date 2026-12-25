package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MediaAssets
import com.example.data.model.PostWithMeta
import com.example.ui.components.AnimatedLikeButton
import com.example.ui.components.AvatarWithRing
import com.example.ui.components.DoubleTapHeartBurst
import com.example.ui.components.SrAsyncImage
import com.example.ui.components.VerifiedBadge
import com.example.ui.theme.BrandAccentGradient
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SrAmber
import com.example.ui.theme.TextPrimary
import kotlinx.coroutines.delay

@Composable
fun ReelsScreen(
    reels: List<PostWithMeta>,
    onToggleLike: (Long) -> Unit,
    onDoubleTapLike: (Long) -> Unit,
    onToggleSave: (Long, Boolean) -> Unit,
    onOpenComments: (Long) -> Unit,
    onSharePost: (PostWithMeta) -> Unit,
    onOpenCreateReel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val followStates = remember { mutableStateMapOf<String, Boolean>() }
    var isMuted by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .testTag("reels_screen"),
    ) {
        if (reels.isEmpty()) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
            ) {
                Text(
                    text = "No reels yet",
                    style = MaterialTheme.typography.headlineSmall,
                    color = TextPrimary,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Create your first reel from the + studio.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.7f),
                )
            }
        } else {
            val pagerState = rememberPagerState(pageCount = { reels.size })

            VerticalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize(),
            ) { page ->
                val item = reels[page]
                val isActive = pagerState.currentPage == page
                ReelPage(
                    item = item,
                    isActive = isActive,
                    isMuted = isMuted,
                    isFollowing = followStates[item.post.authorHandle] == true,
                    onToggleFollow = {
                        val current = followStates[item.post.authorHandle] == true
                        followStates[item.post.authorHandle] = !current
                    },
                    onToggleMute = { isMuted = !isMuted },
                    onToggleLike = { onToggleLike(item.post.id) },
                    onDoubleTapLike = { onDoubleTapLike(item.post.id) },
                    onToggleSave = { onToggleSave(item.post.id, item.post.isSaved) },
                    onOpenComments = { onOpenComments(item.post.id) },
                    onSharePost = { onSharePost(item) },
                )
            }
        }

        // Floating top bar
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(start = 18.dp, end = 6.dp, top = 10.dp),
        ) {
            Text(
                text = "Reels",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
            )
            IconButton(
                onClick = onOpenCreateReel,
                modifier = Modifier.testTag("reels_create_button"),
            ) {
                Icon(
                    imageVector = Icons.Outlined.CameraAlt,
                    contentDescription = "Create reel",
                    tint = Color.White,
                    modifier = Modifier.size(25.dp),
                )
            }
        }
    }
}

@Composable
private fun ReelPage(
    item: PostWithMeta,
    isActive: Boolean,
    isMuted: Boolean,
    isFollowing: Boolean,
    onToggleFollow: () -> Unit,
    onToggleMute: () -> Unit,
    onToggleLike: () -> Unit,
    onDoubleTapLike: () -> Unit,
    onToggleSave: () -> Unit,
    onOpenComments: () -> Unit,
    onSharePost: () -> Unit,
) {
    val post = item.post
    val haptics = LocalHapticFeedback.current
    var heartBurstTrigger by remember { mutableIntStateOf(0) }
    var showMuteIndicator by remember { mutableStateOf(false) }

    LaunchedEffect(showMuteIndicator) {
        if (showMuteIndicator) {
            delay(900)
            showMuteIndicator = false
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "reel_motion")
    val kenBurnsScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 8_500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "ken_burns",
    )
    val discRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "disc_spin",
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .pointerInput(post.id) {
                detectTapGestures(
                    onTap = {
                        onToggleMute()
                        showMuteIndicator = true
                    },
                    onDoubleTap = {
                        heartBurstTrigger += 1
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onDoubleTapLike()
                    },
                )
            }
            .testTag("reel_page_${post.id}"),
    ) {
        SrAsyncImage(
            imageResKey = post.imageResKey,
            imageUri = post.imageUri,
            filterPreset = post.filterPreset,
            contentDescription = post.caption,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val s = if (isActive) kenBurnsScale else 1f
                    scaleX = s
                    scaleY = s
                },
        )

        // Top and bottom cinema gradients for effortless legibility
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .height(120.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Black.copy(alpha = 0.55f), Color.Transparent)
                    )
                ),
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(290.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.88f))
                    )
                ),
        )

        // Mute badge animation
        AnimatedVisibility(
            visible = showMuteIndicator,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.Center),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.62f)),
            ) {
                Icon(
                    imageVector = if (isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = if (isMuted) "Muted" else "Audio on",
                    tint = Color.White,
                    modifier = Modifier.size(30.dp),
                )
            }
        }

        // Double tap heart burst
        DoubleTapHeartBurst(
            triggerKey = heartBurstTrigger,
            modifier = Modifier.align(Alignment.Center),
        )

        // Right floating action column
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 10.dp, bottom = 22.dp),
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                AnimatedLikeButton(
                    isLiked = post.isLiked,
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onToggleLike()
                    },
                    inactiveTint = Color.White,
                    testTag = "reel_like_${post.id}",
                )
                Text(
                    text = MediaAssets.formatCompactCount(post.likesCount),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = Color.White,
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                IconButton(
                    onClick = onOpenComments,
                    modifier = Modifier.testTag("reel_comment_${post.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ChatBubbleOutline,
                        contentDescription = "Open comments",
                        tint = Color.White,
                        modifier = Modifier.size(26.dp),
                    )
                }
                Text(
                    text = item.commentCount.toString(),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = Color.White,
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                IconButton(
                    onClick = onSharePost,
                    modifier = Modifier.testTag("reel_share_${post.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Send,
                        contentDescription = "Share reel",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp),
                    )
                }
                if (post.reelViewsLabel.isNotBlank()) {
                    Text(
                        text = post.reelViewsLabel.replace(" views", ""),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.85f),
                    )
                }
            }

            IconButton(
                onClick = onToggleSave,
                modifier = Modifier.testTag("reel_save_${post.id}"),
            ) {
                Icon(
                    imageVector = if (post.isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                    contentDescription = if (post.isSaved) "Remove saved reel" else "Save reel",
                    tint = if (post.isSaved) SrAmber else Color.White,
                    modifier = Modifier.size(26.dp),
                )
            }

            Spacer(modifier = Modifier.height(2.dp))

            // Rotating audio thumbnail disc
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(36.dp)
                    .graphicsLayer { rotationZ = if (isActive && !isMuted) discRotation else 0f }
                    .clip(CircleShape)
                    .background(BrandAccentGradient)
                    .padding(2.dp),
            ) {
                SrAsyncImage(
                    imageResKey = post.authorAvatarKey,
                    contentDescription = "Audio cover",
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .border(1.dp, ObsidianBlack, CircleShape),
                )
            }
        }

        // Bottom-left metadata overlay
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(start = 16.dp, end = 82.dp, bottom = 22.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AvatarWithRing(
                    avatarResKey = post.authorAvatarKey,
                    contentDescription = post.authorHandle,
                    size = 38.dp,
                    showRing = true,
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = post.authorHandle,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (post.authorVerified) {
                    Spacer(modifier = Modifier.width(4.dp))
                    VerifiedBadge(size = 14.dp)
                }
                Spacer(modifier = Modifier.width(10.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isFollowing) Color.White.copy(alpha = 0.22f) else Color.Transparent,
                    modifier = Modifier
                        .border(
                            width = 1.dp,
                            color = Color.White.copy(alpha = 0.85f),
                            shape = RoundedCornerShape(10.dp),
                        )
                        .clickable(onClick = onToggleFollow)
                        .testTag("reel_follow_${post.id}"),
                ) {
                    Text(
                        text = if (isFollowing) "Following" else "Follow",
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = post.caption,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.94f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )

            Spacer(modifier = Modifier.height(10.dp))

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.Black.copy(alpha = 0.45f),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.MusicNote,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(14.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = post.audioTitle.ifBlank { "Original Audio · @${post.authorHandle}" },
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}
