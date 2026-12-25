package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Tag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.MediaAssets
import com.example.ui.components.SrAsyncImage
import com.example.ui.theme.BrandAccentGradient
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.SrRose
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun CreatePostScreen(
    onPublish: (
        imageResKey: String,
        imageUri: String?,
        filterPreset: String,
        caption: String,
        location: String,
        tags: String,
        isReel: Boolean,
    ) -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedPresetKey by rememberSaveable { mutableStateOf(MediaAssets.KEY_TOKYO) }
    var pickedImageUri by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedFilter by rememberSaveable { mutableStateOf("none") }
    var caption by rememberSaveable { mutableStateOf("") }
    var location by rememberSaveable { mutableStateOf("") }
    var tags by rememberSaveable { mutableStateOf("") }
    var isReel by rememberSaveable { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            pickedImageUri = uri.toString()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .imePadding()
            .testTag("create_post_screen"),
    ) {
        // Header bar
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            Text(
                text = if (isReel) "New Reel" else "New Post",
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary,
            )

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .clip(RoundedCornerShape(22.dp))
                    .background(BrandAccentGradient)
                    .clickable {
                        onPublish(
                            selectedPresetKey,
                            pickedImageUri,
                            selectedFilter,
                            caption,
                            location,
                            tags,
                            isReel,
                        )
                        caption = ""
                        location = ""
                        tags = ""
                        pickedImageUri = null
                        selectedFilter = "none"
                    }
                    .padding(horizontal = 22.dp, vertical = 10.dp)
                    .testTag("create_share_button"),
            ) {
                Text(
                    text = "Share",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 28.dp),
        ) {
            // Post type toggle
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
            ) {
                ModeTogglePill(
                    label = "Photo Post",
                    selected = !isReel,
                    onClick = { isReel = false },
                    modifier = Modifier.weight(1f).testTag("create_mode_post"),
                )
                ModeTogglePill(
                    label = "Reel",
                    selected = isReel,
                    onClick = { isReel = true },
                    modifier = Modifier.weight(1f).testTag("create_mode_reel"),
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Live preview canvas
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .aspectRatio(if (isReel) 0.78f else 0.92f)
                    .clip(RoundedCornerShape(22.dp))
                    .background(ObsidianSurfaceElevated)
                    .border(1.dp, ObsidianOutline, RoundedCornerShape(22.dp)),
            ) {
                SrAsyncImage(
                    imageResKey = selectedPresetKey,
                    imageUri = pickedImageUri,
                    filterPreset = selectedFilter,
                    contentDescription = "Post preview",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.Black.copy(alpha = 0.58f),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp),
                ) {
                    Text(
                        text = MediaAssets.filterOptions.firstOrNull { it.id == selectedFilter }?.label ?: "Original",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Gallery picker button (zero-permission Android Photo Picker)
            OutlinedButton(
                onClick = {
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = ObsidianSurfaceElevated,
                    contentColor = TextPrimary,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(48.dp)
                    .testTag("create_pick_gallery_button"),
            ) {
                Icon(
                    imageVector = Icons.Outlined.PhotoLibrary,
                    contentDescription = null,
                    tint = SrRose,
                    modifier = Modifier.size(19.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (pickedImageUri != null) "Change Gallery Photo" else "Choose from Gallery",
                    style = MaterialTheme.typography.titleSmall,
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Studio preset photos
            Text(
                text = "Studio Frames",
                style = MaterialTheme.typography.labelLarge,
                color = TextSecondary,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(MediaAssets.presetGalleryKeys) { key ->
                    val isSelected = pickedImageUri == null && selectedPresetKey == key
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .border(
                                width = if (isSelected) 2.5.dp else 1.dp,
                                color = if (isSelected) SrRose else ObsidianOutline,
                                shape = RoundedCornerShape(14.dp),
                            )
                            .clickable {
                                pickedImageUri = null
                                selectedPresetKey = key
                            }
                            .testTag("create_preset_$key"),
                    ) {
                        SrAsyncImage(
                            imageResKey = key,
                            contentDescription = "Preset frame $key",
                            modifier = Modifier.fillMaxSize(),
                        )
                        if (isSelected) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(4.dp)
                                    .size(18.dp)
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(SrRose),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = "Selected",
                                    tint = Color.White,
                                    modifier = Modifier.size(12.dp),
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Live filters
            Text(
                text = "Color Grade",
                style = MaterialTheme.typography.labelLarge,
                color = TextSecondary,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(MediaAssets.filterOptions) { filter ->
                    val isSelected = selectedFilter == filter.id
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clickable { selectedFilter = filter.id }
                            .testTag("create_filter_${filter.id}"),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(62.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .border(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) SrRose else ObsidianOutline,
                                    shape = RoundedCornerShape(12.dp),
                                ),
                        ) {
                            SrAsyncImage(
                                imageResKey = selectedPresetKey,
                                imageUri = pickedImageUri,
                                filterPreset = filter.id,
                                contentDescription = filter.label,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = filter.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSelected) TextPrimary else TextMuted,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Form fields
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(horizontal = 16.dp),
            ) {
                OutlinedTextField(
                    value = caption,
                    onValueChange = { caption = it },
                    label = { Text("Caption") },
                    placeholder = { Text("Tell the story behind this frame…", color = TextMuted) },
                    minLines = 3,
                    maxLines = 5,
                    shape = RoundedCornerShape(16.dp),
                    colors = srFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("create_caption_field"),
                )

                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    label = { Text("Location") },
                    placeholder = { Text("e.g. Shibuya, Tokyo", color = TextMuted) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.LocationOn,
                            contentDescription = null,
                            tint = TextMuted,
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = srFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("create_location_field"),
                )

                OutlinedTextField(
                    value = tags,
                    onValueChange = { tags = it },
                    label = { Text("Tags (comma separated)") },
                    placeholder = { Text("night, street, editorial", color = TextMuted) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Tag,
                            contentDescription = null,
                            tint = TextMuted,
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = srFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("create_tags_field"),
                )
            }
        }
    }
}

@Composable
private fun ModeTogglePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (selected) SrRose.copy(alpha = 0.2f) else ObsidianSurfaceElevated,
            contentColor = if (selected) Color.White else TextSecondary,
        ),
        modifier = modifier
            .height(48.dp)
            .border(
                width = 1.dp,
                color = if (selected) SrRose else ObsidianOutline,
                shape = RoundedCornerShape(14.dp),
            ),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            ),
        )
    }
}

@Composable
internal fun srFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = SrRose,
    unfocusedBorderColor = ObsidianOutline,
    focusedContainerColor = ObsidianSurfaceElevated,
    unfocusedContainerColor = ObsidianSurfaceElevated,
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    focusedLabelColor = SrRose,
    unfocusedLabelColor = TextSecondary,
    cursorColor = SrRose,
)
