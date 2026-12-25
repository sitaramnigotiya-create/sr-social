package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.AddBox
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PlayCircleOutline
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.MediaAssets
import com.example.ui.theme.BrandAccentGradient
import com.example.ui.theme.HeartBurstGradient
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.SrRose
import com.example.ui.theme.SrVerifiedBlue
import com.example.ui.theme.StoryRingGradient
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.viewmodel.SrTab
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SrAsyncImage(
    imageResKey: String,
    imageUri: String? = null,
    filterPreset: String = "none",
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
) {
    val isPreview = LocalInspectionMode.current
    val previewPainter = if (isPreview) {
        painterResource(MediaAssets.drawableForKey(imageResKey))
    } else {
        null
    }

    AsyncImage(
        model = MediaAssets.coilModel(imageResKey, imageUri),
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = previewPainter,
        colorFilter = MediaAssets.colorFilterForPreset(filterPreset),
        contentScale = contentScale,
        modifier = modifier,
    )
}

@Composable
fun AvatarWithRing(
    avatarResKey: String,
    avatarUri: String? = null,
    contentDescription: String,
    size: Dp = 64.dp,
    showRing: Boolean = false,
    isViewed: Boolean = false,
    isOwnStory: Boolean = false,
    isLive: Boolean = false,
    modifier: Modifier = Modifier,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(if (showRing) size + 8.dp else size),
    ) {
        if (showRing) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .then(
                        if (isViewed) {
                            Modifier.border(1.5.dp, ObsidianOutline, CircleShape)
                        } else {
                            Modifier.border(2.5.dp, StoryRingGradient, CircleShape)
                        }
                    )
                    .padding(3.5.dp)
                    .clip(CircleShape)
                    .background(ObsidianBlack)
                    .padding(2.dp),
            ) {
                SrAsyncImage(
                    imageResKey = avatarResKey,
                    imageUri = avatarUri,
                    contentDescription = contentDescription,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape),
                )
            }
        } else {
            SrAsyncImage(
                imageResKey = avatarResKey,
                imageUri = avatarUri,
                contentDescription = contentDescription,
                modifier = Modifier
                    .size(size)
                    .clip(CircleShape)
                    .border(1.dp, ObsidianOutline, CircleShape),
            )
        }

        if (isOwnStory) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = (-2).dp, y = (-2).dp)
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(ObsidianBlack)
                    .padding(2.dp)
                    .clip(CircleShape)
                    .background(BrandAccentGradient),
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = "Add to story",
                    tint = Color.White,
                    modifier = Modifier.size(14.dp),
                )
            }
        } else if (isLive) {
            Surface(
                shape = RoundedCornerShape(4.dp),
                color = SrRose,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .offset(y = 2.dp)
                    .border(1.5.dp, ObsidianBlack, RoundedCornerShape(4.dp)),
            ) {
                Text(
                    text = "LIVE",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp,
                    ),
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                )
            }
        }
    }
}

@Composable
fun VerifiedBadge(
    size: Dp = 14.dp,
    modifier: Modifier = Modifier,
) {
    Icon(
        imageVector = Icons.Filled.Verified,
        contentDescription = "Verified account",
        tint = SrVerifiedBlue,
        modifier = modifier.size(size),
    )
}

@Composable
fun DoubleTapHeartBurst(
    triggerKey: Int,
    modifier: Modifier = Modifier,
) {
    val scale = remember { Animatable(0f) }
    val alpha = remember { Animatable(0f) }
    val offsetY = remember { Animatable(0f) }

    LaunchedEffect(triggerKey) {
        if (triggerKey == 0) return@LaunchedEffect
        scale.snapTo(0.25f)
        alpha.snapTo(1f)
        offsetY.snapTo(0f)

        launch {
            scale.animateTo(
                targetValue = 1.25f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium,
                ),
            )
            scale.animateTo(
                targetValue = 1.0f,
                animationSpec = tween(110),
            )
        }
        delay(340)
        launch {
            offsetY.animateTo(-42f, animationSpec = tween(320))
        }
        alpha.animateTo(0f, animationSpec = tween(320))
    }

    if (alpha.value > 0.01f) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = modifier
                .graphicsLayer {
                    scaleX = scale.value
                    scaleY = scale.value
                    this.alpha = alpha.value
                    translationY = offsetY.value
                },
        ) {
            Icon(
                imageVector = Icons.Filled.Favorite,
                contentDescription = null,
                tint = Color.Black.copy(alpha = 0.25f),
                modifier = Modifier
                    .size(108.dp)
                    .offset(y = 4.dp),
            )
            Icon(
                imageVector = Icons.Filled.Favorite,
                contentDescription = null,
                tint = SrRose,
                modifier = Modifier.size(104.dp),
            )
        }
    }
}

@Composable
fun AnimatedLikeButton(
    isLiked: Boolean,
    onClick: () -> Unit,
    testTag: String,
    inactiveTint: Color = TextPrimary,
    modifier: Modifier = Modifier,
) {
    val scale by animateFloatAsState(
        targetValue = if (isLiked) 1.15f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "like_scale",
    )

    IconButton(
        onClick = onClick,
        modifier = modifier.testTag(testTag),
    ) {
        Icon(
            imageVector = if (isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
            contentDescription = if (isLiked) "Unlike post" else "Like post",
            tint = if (isLiked) SrRose else inactiveTint,
            modifier = Modifier
                .size(26.dp)
                .scale(if (isLiked) scale else 1f),
        )
    }
}

@Composable
fun SrBottomNavigationBar(
    currentTab: SrTab,
    profileAvatarKey: String,
    profileAvatarUri: String?,
    onSelectTab: (SrTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = ObsidianSurface.copy(alpha = 0.96f),
        tonalElevation = 8.dp,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)) {
            HorizontalDivider(thickness = 0.5.dp, color = ObsidianOutline.copy(alpha = 0.7f))
            Row(
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .padding(horizontal = 4.dp),
            ) {
                NavIconItem(
                    selected = currentTab == SrTab.HOME,
                    contentDescription = "Home",
                    testTag = "nav_home",
                    onClick = { onSelectTab(SrTab.HOME) },
                ) { selected ->
                    Icon(
                        imageVector = if (selected) Icons.Filled.Home else Icons.Outlined.Home,
                        contentDescription = "Home",
                        tint = if (selected) TextPrimary else TextMuted,
                        modifier = Modifier.size(27.dp),
                    )
                }

                NavIconItem(
                    selected = currentTab == SrTab.SEARCH,
                    contentDescription = "Search",
                    testTag = "nav_search",
                    onClick = { onSelectTab(SrTab.SEARCH) },
                ) { selected ->
                    Icon(
                        imageVector = if (selected) Icons.Filled.Search else Icons.Outlined.Search,
                        contentDescription = "Search",
                        tint = if (selected) TextPrimary else TextMuted,
                        modifier = Modifier.size(27.dp),
                    )
                }

                // Signature gradient Create button
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("nav_create")
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { onSelectTab(SrTab.CREATE) },
                        ),
                ) {
                    val isCreate = currentTab == SrTab.CREATE
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(width = 36.dp, height = 30.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (isCreate) BrandAccentGradient
                                else Brush.linearGradient(
                                    listOf(
                                        TextPrimary.copy(alpha = 0.14f),
                                        TextPrimary.copy(alpha = 0.08f),
                                    )
                                )
                            )
                            .border(
                                width = if (isCreate) 0.dp else 1.2.dp,
                                color = if (isCreate) Color.Transparent else TextPrimary.copy(alpha = 0.65f),
                                shape = RoundedCornerShape(10.dp),
                            ),
                    ) {
                        Icon(
                            imageVector = if (isCreate) Icons.Filled.Add else Icons.Outlined.AddBox,
                            contentDescription = "Create post",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }

                NavIconItem(
                    selected = currentTab == SrTab.REELS,
                    contentDescription = "Reels",
                    testTag = "nav_reels",
                    onClick = { onSelectTab(SrTab.REELS) },
                ) { selected ->
                    if (selected) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(25.dp)
                                .clip(RoundedCornerShape(7.dp))
                                .background(HeartBurstGradient),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = "Reels",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    } else {
                        Icon(
                            imageVector = Icons.Outlined.PlayCircleOutline,
                            contentDescription = "Reels",
                            tint = TextMuted,
                            modifier = Modifier.size(26.dp),
                        )
                    }
                }

                NavIconItem(
                    selected = currentTab == SrTab.PROFILE,
                    contentDescription = "Profile",
                    testTag = "nav_profile",
                    onClick = { onSelectTab(SrTab.PROFILE) },
                ) { selected ->
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .then(
                                if (selected) {
                                    Modifier.border(2.dp, BrandAccentGradient, CircleShape)
                                } else {
                                    Modifier.border(1.dp, ObsidianOutline, CircleShape)
                                }
                            )
                            .padding(2.dp),
                    ) {
                        SrAsyncImage(
                            imageResKey = profileAvatarKey,
                            imageUri = profileAvatarUri,
                            contentDescription = "Profile",
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NavIconItem(
    selected: Boolean,
    contentDescription: String,
    testTag: String,
    onClick: () -> Unit,
    iconContent: @Composable (Boolean) -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .size(48.dp)
            .testTag(testTag)
            .clickable(onClick = onClick),
    ) {
        iconContent(selected)
        Box(
            modifier = Modifier
                .padding(top = 3.dp)
                .size(4.dp)
                .alpha(if (selected) 1f else 0f)
                .clip(CircleShape)
                .background(BrandAccentGradient),
        )
    }
}
