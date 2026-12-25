package com.example.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "posts")
data class PostEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val authorHandle: String,
    val authorName: String,
    val authorAvatarKey: String,
    val authorVerified: Boolean = false,
    val location: String = "",
    val imageResKey: String,
    val imageUri: String? = null,
    val filterPreset: String = "none",
    val caption: String,
    val tags: String = "",
    val likesCount: Int,
    val isLiked: Boolean = false,
    val isSaved: Boolean = false,
    val isReel: Boolean = false,
    val isOwnPost: Boolean = false,
    val audioTitle: String = "",
    val reelViewsLabel: String = "",
    val aspectRatio: Float = 0.8f, // 4:5 portrait by default like Instagram
    val timestampMillis: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "comments",
    foreignKeys = [
        ForeignKey(
            entity = PostEntity::class,
            parentColumns = ["id"],
            childColumns = ["postId"],
            onDelete = ForeignKey.CASCADE,
        )
    ],
    indices = [Index(value = ["postId"])],
)
data class CommentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val postId: Long,
    val authorHandle: String,
    val authorAvatarKey: String,
    val authorVerified: Boolean = false,
    val text: String,
    val likesCount: Int = 0,
    val isLiked: Boolean = false,
    val timestampMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "stories")
data class StoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val handle: String,
    val displayName: String,
    val avatarResKey: String,
    val mediaResKey: String,
    val caption: String,
    val isViewed: Boolean = false,
    val isOwnStory: Boolean = false,
    val isLive: Boolean = false,
    val sortOrder: Int = 0,
)

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val handle: String,
    val displayName: String,
    val bio: String,
    val website: String,
    val avatarResKey: String,
    val avatarUri: String? = null,
    val followersCount: Int,
    val followingCount: Int,
)

data class PostWithMeta(
    val post: PostEntity,
    val commentCount: Int,
)

data class CommentCountTuple(
    val postId: Long,
    val count: Int,
)
