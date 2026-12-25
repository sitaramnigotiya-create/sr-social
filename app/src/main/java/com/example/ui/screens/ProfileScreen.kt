package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.AddBox
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.GridOn
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.PlayCircleOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.MediaAssets
import com.example.data.model.PostWithMeta
import com.example.data.model.UserProfileEntity
import com.example.ui.components.AvatarWithRing
import com.example.ui.components.SrAsyncImage
import com.example.ui.components.VerifiedBadge
import com.example.ui.theme.BrandAccentGradient
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.SrCoral
import com.example.ui.theme.SrRose
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun ProfileScreen(
    profile: UserProfileEntity,
    userEmail: String,
    allPosts: List<PostWithMeta>,
    onEditProfile: () -> Unit,
    onShareProfile: () -> Unit,
    onCreatePost: () -> Unit,
    onPostClick: (PostWithMeta) -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Posts, 1 = Reels, 2 = Saved
    var showLogoutDialog by remember { mutableStateOf(false) }

    val ownPosts = remember(allPosts) { allPosts.filter { it.post.isOwnPost } }
    val ownReels = remember(ownPosts) { ownPosts.filter { it.post.isReel } }
    val savedPosts = remember(allPosts) { allPosts.filter { it.post.isSaved } }

    val displayedPosts = when (selectedTab) {
        0 -> ownPosts
        1 -> ownReels
        else -> savedPosts
    }

    val highlights = listOf(
        "Night" to MediaAssets.KEY_TOKYO,
        "Travel" to MediaAssets.KEY_ALPINE,
        "Coffee" to MediaAssets.KEY_ESPRESSO,
        "Design" to MediaAssets.KEY_ARCHITECTURE,
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .testTag("profile_screen"),
    ) {
        // Profile top bar
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 6.dp, top = 8.dp, bottom = 4.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "@${profile.handle}",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.width(6.dp))
                VerifiedBadge(size = 18.dp)
            }
            Row {
                IconButton(
                    onClick = onCreatePost,
                    modifier = Modifier.testTag("profile_create_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AddBox,
                        contentDescription = "Create post",
                        tint = TextPrimary,
                    )
                }
                IconButton(
                    onClick = onEditProfile,
                    modifier = Modifier.testTag("profile_edit_icon_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = "Edit profile",
                        tint = TextPrimary,
                    )
                }
                IconButton(
                    onClick = { showLogoutDialog = true },
                    modifier = Modifier.testTag("profile_logout_icon_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.Logout,
                        contentDescription = "Log out",
                        tint = SrRose,
                    )
                }
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            contentPadding = PaddingValues(bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            item(span = { GridItemSpan(3) }, key = "profile_header") {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Avatar + stats
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                    ) {
                        AvatarWithRing(
                            avatarResKey = profile.avatarResKey,
                            avatarUri = profile.avatarUri,
                            contentDescription = profile.displayName,
                            size = 82.dp,
                            showRing = true,
                        )
                        Spacer(modifier = Modifier.width(20.dp))
                        Row(
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            modifier = Modifier.weight(1f),
                        ) {
                            StatBlock(
                                value = ownPosts.size.toString(),
                                label = "Posts",
                            )
                            StatBlock(
                                value = MediaAssets.formatCompactCount(profile.followersCount),
                                label = "Followers",
                            )
                            StatBlock(
                                value = profile.followingCount.toString(),
                                label = "Following",
                            )
                        }
                    }

                    // Bio
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                    ) {
                        Text(
                            text = profile.displayName,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary,
                        )
                        if (userEmail.isNotBlank()) {
                            Text(
                                text = userEmail,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted,
                            )
                        }
                        if (profile.bio.isNotBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = profile.bio,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextPrimary.copy(alpha = 0.9f),
                            )
                        }
                        if (profile.website.isNotBlank()) {
                            Spacer(modifier = Modifier.height(5.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Outlined.Link,
                                    contentDescription = null,
                                    tint = SrCoral,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = profile.website,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SrCoral,
                                )
                            }
                        }
                    }

                    // Action buttons
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                    ) {
                        Button(
                            onClick = onEditProfile,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ObsidianSurfaceElevated,
                                contentColor = TextPrimary,
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .border(1.dp, ObsidianOutline, RoundedCornerShape(12.dp))
                                .testTag("edit_profile_button"),
                        ) {
                            Text(
                                text = "Edit profile",
                                style = MaterialTheme.typography.titleSmall,
                            )
                        }
                        Button(
                            onClick = onShareProfile,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ObsidianSurfaceElevated,
                                contentColor = TextPrimary,
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .border(1.dp, ObsidianOutline, RoundedCornerShape(12.dp))
                                .testTag("share_profile_button"),
                        ) {
                            Text(
                                text = "Share profile",
                                style = MaterialTheme.typography.titleSmall,
                            )
                        }
                    }

                    // Logout button
                    Button(
                        onClick = { showLogoutDialog = true },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SrRose.copy(alpha = 0.14f),
                            contentColor = SrRose,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
                            .height(48.dp)
                            .border(1.dp, SrRose.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                            .testTag("profile_logout_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.Logout,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Log out",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        )
                    }

                    // Story Highlights
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        items(highlights) { (title, key) ->
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    modifier = Modifier
                                        .size(62.dp)
                                        .clip(CircleShape)
                                        .border(1.5.dp, ObsidianOutline, CircleShape)
                                        .padding(3.dp),
                                ) {
                                    SrAsyncImage(
                                        imageResKey = key,
                                        contentDescription = "$title highlight",
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clip(CircleShape),
                                    )
                                }
                                Spacer(modifier = Modifier.height(5.dp))
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Tab selector: Grid | Reels | Saved
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                    ) {
                        ProfileTabButton(
                            selected = selectedTab == 0,
                            contentDescription = "Posts grid",
                            testTag = "profile_tab_grid",
                            onClick = { selectedTab = 0 },
                            modifier = Modifier.weight(1f),
                        ) { selected ->
                            Icon(
                                imageVector = if (selected) Icons.Filled.GridOn else Icons.Outlined.GridOn,
                                contentDescription = "Posts",
                                tint = if (selected) TextPrimary else TextMuted,
                            )
                        }
                        ProfileTabButton(
                            selected = selectedTab == 1,
                            contentDescription = "Reels",
                            testTag = "profile_tab_reels",
                            onClick = { selectedTab = 1 },
                            modifier = Modifier.weight(1f),
                        ) { selected ->
                            Icon(
                                imageVector = if (selected) Icons.Filled.PlayArrow else Icons.Outlined.PlayCircleOutline,
                                contentDescription = "Reels",
                                tint = if (selected) TextPrimary else TextMuted,
                            )
                        }
                        ProfileTabButton(
                            selected = selectedTab == 2,
                            contentDescription = "Saved posts",
                            testTag = "profile_tab_saved",
                            onClick = { selectedTab = 2 },
                            modifier = Modifier.weight(1f),
                        ) { selected ->
                            Icon(
                                imageVector = if (selected) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                contentDescription = "Saved",
                                tint = if (selected) TextPrimary else TextMuted,
                            )
                        }
                    }
                    HorizontalDivider(thickness = 0.5.dp, color = ObsidianOutline)
                }
            }

            if (displayedPosts.isEmpty()) {
                item(span = { GridItemSpan(3) }, key = "profile_empty") {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 56.dp, horizontal = 32.dp),
                    ) {
                        Text(
                            text = when (selectedTab) {
                                1 -> "No reels published yet"
                                2 -> "No saved posts yet"
                                else -> "Share your first photo"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = when (selectedTab) {
                                2 -> "Tap the bookmark icon on any post to keep it here."
                                else -> "Tap + to open the creator studio."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextMuted,
                        )
                    }
                }
            } else {
                items(items = displayedPosts, key = { it.post.id }) { item ->
                    val post = item.post
                    Box(
                        modifier = Modifier
                            .aspectRatio(1f)
                            .background(ObsidianSurfaceElevated)
                            .clickable { onPostClick(item) }
                            .testTag("profile_tile_${post.id}"),
                    ) {
                        SrAsyncImage(
                            imageResKey = post.imageResKey,
                            imageUri = post.imageUri,
                            filterPreset = post.filterPreset,
                            contentDescription = post.caption,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                        if (post.isReel) {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = "Reel",
                                tint = Color.White,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(6.dp)
                                    .size(20.dp),
                            )
                        }
                    }
                }
            }
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            containerColor = ObsidianSurface,
            titleContentColor = TextPrimary,
            textContentColor = TextSecondary,
            title = {
                Text(
                    text = "Log out of SR Social?",
                    style = MaterialTheme.typography.titleLarge,
                )
            },
            text = {
                Text(
                    text = "You'll need to sign in again with @${profile.handle} to access your feed.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        onLogout()
                    },
                    modifier = Modifier.testTag("confirm_logout_button"),
                ) {
                    Text(
                        text = "Log out",
                        color = SrRose,
                        fontWeight = FontWeight.Bold,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text(
                        text = "Cancel",
                        color = TextSecondary,
                    )
                }
            },
        )
    }
}

@Composable
private fun StatBlock(
    value: String,
    label: String,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = TextPrimary,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
        )
    }
}

@Composable
private fun ProfileTabButton(
    selected: Boolean,
    contentDescription: String,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: @Composable (Boolean) -> Unit,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .height(48.dp)
            .clickable(onClick = onClick)
            .testTag(testTag),
    ) {
        icon(selected)
        if (selected) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth(0.75f)
                    .height(2.5.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(BrandAccentGradient),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileSheet(
    visible: Boolean,
    profile: UserProfileEntity,
    onDismiss: () -> Unit,
    onSave: (displayName: String, handle: String, bio: String, website: String) -> Unit,
) {
    if (!visible) return

    var displayName by remember(profile) { mutableStateOf(profile.displayName) }
    var handle by remember(profile) { mutableStateOf(profile.handle) }
    var bio by remember(profile) { mutableStateOf(profile.bio) }
    var website by remember(profile) { mutableStateOf(profile.website) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = ObsidianSurface,
        contentColor = TextPrimary,
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp),
        ) {
            Text(
                text = "Edit profile",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary,
            )
            OutlinedTextField(
                value = displayName,
                onValueChange = { displayName = it },
                label = { Text("Name") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = srFieldColors(),
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = handle,
                onValueChange = { handle = it },
                label = { Text("Username") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = srFieldColors(),
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = bio,
                onValueChange = { bio = it },
                label = { Text("Bio") },
                minLines = 2,
                maxLines = 4,
                shape = RoundedCornerShape(14.dp),
                colors = srFieldColors(),
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = website,
                onValueChange = { website = it },
                label = { Text("Website") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = srFieldColors(),
                modifier = Modifier.fillMaxWidth(),
            )
            Button(
                onClick = { onSave(displayName, handle, bio, website) },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SrRose,
                    contentColor = Color.White,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("save_profile_button"),
            ) {
                Text(
                    text = "Save changes",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}
