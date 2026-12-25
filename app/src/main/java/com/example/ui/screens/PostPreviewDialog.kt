package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.MediaAssets
import com.example.data.model.PostWithMeta
import com.example.ui.components.AnimatedLikeButton
import com.example.ui.components.AvatarWithRing
import com.example.ui.components.DoubleTapHeartBurst
import com.example.ui.components.SrAsyncImage
import com.example.ui.components.VerifiedBadge
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.SrAmber
import com.example.ui.theme.SrRose
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun PostPreviewDialog(
    post: PostWithMeta?,
    onDismiss: () -> Unit,
    onToggleLike: (Long) -> Unit,
    onDoubleTapLike: (Long) -> Unit,
    onToggleSave: (Long, Boolean) -> Unit,
    onOpenComments: (Long) -> Unit,
    onSharePost: (PostWithMeta) -> Unit,
    onDeletePost: (Long) -> Unit,
) {
    if (post == null) return
    val p = post.post
    val haptics = LocalHapticFeedback.current
    var heartBurstTrigger by remember(p.id) { mutableIntStateOf(0) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = ObsidianSurface,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                ) {
                    AvatarWithRing(
                        avatarResKey = p.authorAvatarKey,
                        contentDescription = p.authorHandle,
                        size = 34.dp,
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = p.authorHandle,
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary,
                            )
                            if (p.authorVerified) {
                                Spacer(modifier = Modifier.width(4.dp))
                                VerifiedBadge(size = 13.dp)
                            }
                        }
                        if (p.location.isNotBlank()) {
                            Text(
                                text = p.location,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                            )
                        }
                    }
                    if (p.isOwnPost) {
                        IconButton(onClick = { onDeletePost(p.id) }) {
                            Icon(
                                imageVector = Icons.Filled.DeleteOutline,
                                contentDescription = "Delete post",
                                tint = SrRose,
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Close preview",
                            tint = TextPrimary,
                        )
                    }
                }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(0.9f)
                        .background(ObsidianSurface)
                        .pointerInput(p.id) {
                            detectTapGestures(
                                onDoubleTap = {
                                    heartBurstTrigger += 1
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onDoubleTapLike(p.id)
                                }
                            )
                        },
                ) {
                    SrAsyncImage(
                        imageResKey = p.imageResKey,
                        imageUri = p.imageUri,
                        filterPreset = p.filterPreset,
                        contentDescription = p.caption,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    DoubleTapHeartBurst(triggerKey = heartBurstTrigger)
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                ) {
                    AnimatedLikeButton(
                        isLiked = p.isLiked,
                        onClick = { onToggleLike(p.id) },
                        testTag = "preview_like_${p.id}",
                    )
                    IconButton(
                        onClick = { onOpenComments(p.id) },
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ChatBubbleOutline,
                            contentDescription = "Open comments",
                            tint = TextPrimary,
                        )
                    }
                    IconButton(onClick = { onSharePost(post) }) {
                        Icon(
                            imageVector = Icons.Outlined.Send,
                            contentDescription = "Share post",
                            tint = TextPrimary,
                        )
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    IconButton(onClick = { onToggleSave(p.id, p.isSaved) }) {
                        Icon(
                            imageVector = if (p.isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = if (p.isSaved) "Remove saved post" else "Save post",
                            tint = if (p.isSaved) SrAmber else TextPrimary,
                        )
                    }
                }

                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                ) {
                    Text(
                        text = "${MediaAssets.formatExactCount(p.likesCount)} ${if (p.likesCount == 1) "like" else "likes"}",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary,
                    )
                    Text(
                        text = p.caption,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary.copy(alpha = 0.9f),
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (post.commentCount > 0) "View all ${post.commentCount} comments" else "Add a comment…",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted,
                        modifier = Modifier
                            .clickable { onOpenComments(p.id) }
                            .padding(vertical = 4.dp),
                    )
                }
            }
        }
    }
}
