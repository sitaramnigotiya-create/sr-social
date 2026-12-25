package com.example.data

import android.net.Uri
import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import com.example.R
import java.text.NumberFormat
import java.util.Locale

object MediaAssets {

    const val KEY_TOKYO = "tokyo"
    const val KEY_ESPRESSO = "espresso"
    const val KEY_ALPINE = "alpine"
    const val KEY_ARCHITECTURE = "architecture"
    const val KEY_BRAND_ICON = "brand"

    val presetGalleryKeys = listOf(
        KEY_TOKYO,
        KEY_ESPRESSO,
        KEY_ALPINE,
        KEY_ARCHITECTURE,
    )

    @DrawableRes
    fun drawableForKey(key: String): Int = when (key) {
        KEY_TOKYO -> R.drawable.img_post_tokyo
        KEY_ESPRESSO -> R.drawable.img_post_espresso
        KEY_ALPINE -> R.drawable.img_post_alpine
        KEY_ARCHITECTURE -> R.drawable.img_post_architecture
        KEY_BRAND_ICON -> R.drawable.img_launcher_sr
        else -> R.drawable.img_post_tokyo
    }

    fun coilModel(imageResKey: String, imageUri: String?): Any {
        if (!imageUri.isNullOrBlank()) {
            return Uri.parse(imageUri)
        }
        return drawableForKey(imageResKey)
    }

    data class FilterOption(
        val id: String,
        val label: String,
    )

    val filterOptions = listOf(
        FilterOption("none", "Original"),
        FilterOption("noir", "Noir"),
        FilterOption("warm", "Warm"),
        FilterOption("vivid", "Vivid"),
        FilterOption("cool", "Slate"),
    )

    fun colorFilterForPreset(preset: String): ColorFilter? = when (preset) {
        "noir" -> {
            val matrix = ColorMatrix().apply { setToSaturation(0f) }
            ColorFilter.colorMatrix(matrix)
        }
        "warm" -> {
            val matrix = ColorMatrix(
                floatArrayOf(
                    1.12f, 0f, 0f, 0f, 10f,
                    0f, 1.02f, 0f, 0f, 4f,
                    0f, 0f, 0.88f, 0f, -6f,
                    0f, 0f, 0f, 1f, 0f,
                )
            )
            ColorFilter.colorMatrix(matrix)
        }
        "vivid" -> {
            val matrix = ColorMatrix().apply { setToSaturation(1.38f) }
            ColorFilter.colorMatrix(matrix)
        }
        "cool" -> {
            val matrix = ColorMatrix(
                floatArrayOf(
                    0.90f, 0f, 0f, 0f, -6f,
                    0f, 0.98f, 0f, 0f, 2f,
                    0f, 0f, 1.15f, 0f, 12f,
                    0f, 0f, 0f, 1f, 0f,
                )
            )
            ColorFilter.colorMatrix(matrix)
        }
        else -> null
    }

    fun formatExactCount(count: Int): String =
        NumberFormat.getNumberInstance(Locale.US).format(count)

    fun formatCompactCount(count: Int): String = when {
        count >= 1_000_000 -> String.format(Locale.US, "%.1fM", count / 1_000_000.0).replace(".0M", "M")
        count >= 10_000 -> String.format(Locale.US, "%.1fK", count / 1_000.0).replace(".0K", "K")
        count >= 1_000 -> formatExactCount(count)
        else -> count.toString()
    }

    fun formatRelativeTime(timestampMillis: Long): String {
        val diffSeconds = ((System.currentTimeMillis() - timestampMillis) / 1000L).coerceAtLeast(0L)
        return when {
            diffSeconds < 60L -> "Just now"
            diffSeconds < 3_600L -> "${diffSeconds / 60L}m"
            diffSeconds < 86_400L -> "${diffSeconds / 3_600L}h"
            diffSeconds < 604_800L -> "${diffSeconds / 86_400L}d"
            else -> "${diffSeconds / 604_800L}w"
        }
    }
}
