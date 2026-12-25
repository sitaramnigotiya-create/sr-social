package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.model.CommentCountTuple
import com.example.data.model.CommentEntity
import com.example.data.model.PostEntity
import com.example.data.model.StoryEntity
import com.example.data.model.UserProfileEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SrSocialDao {

    @Query("SELECT * FROM posts ORDER BY timestampMillis DESC")
    fun observeAllPosts(): Flow<List<PostEntity>>

    @Query("SELECT * FROM posts WHERE isReel = 1 ORDER BY timestampMillis DESC")
    fun observeReels(): Flow<List<PostEntity>>

    @Query("SELECT postId, COUNT(*) as count FROM comments GROUP BY postId")
    fun observeCommentCounts(): Flow<List<CommentCountTuple>>

    @Query("SELECT * FROM comments WHERE postId = :postId ORDER BY timestampMillis ASC")
    fun observeCommentsForPost(postId: Long): Flow<List<CommentEntity>>

    @Query("SELECT * FROM stories ORDER BY sortOrder ASC")
    fun observeStories(): Flow<List<StoryEntity>>

    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    fun observeProfile(): Flow<UserProfileEntity?>

    @Query("SELECT COUNT(*) FROM posts")
    suspend fun countPosts(): Int

    @Query("SELECT COUNT(*) FROM user_profile")
    suspend fun countProfiles(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPosts(posts: List<PostEntity>): List<Long>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPost(post: PostEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComments(comments: List<CommentEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComment(comment: CommentEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStories(stories: List<StoryEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: UserProfileEntity)

    @Query(
        """
        UPDATE posts
        SET isLiked = CASE WHEN isLiked = 1 THEN 0 ELSE 1 END,
            likesCount = CASE WHEN isLiked = 1 THEN MAX(0, likesCount - 1) ELSE likesCount + 1 END
        WHERE id = :postId
        """
    )
    suspend fun togglePostLike(postId: Long)

    @Query(
        """
        UPDATE posts
        SET isLiked = 1,
            likesCount = CASE WHEN isLiked = 1 THEN likesCount ELSE likesCount + 1 END
        WHERE id = :postId
        """
    )
    suspend fun ensurePostLiked(postId: Long)

    @Query(
        """
        UPDATE posts
        SET isSaved = CASE WHEN isSaved = 1 THEN 0 ELSE 1 END
        WHERE id = :postId
        """
    )
    suspend fun togglePostSave(postId: Long)

    @Query(
        """
        UPDATE comments
        SET isLiked = CASE WHEN isLiked = 1 THEN 0 ELSE 1 END,
            likesCount = CASE WHEN isLiked = 1 THEN MAX(0, likesCount - 1) ELSE likesCount + 1 END
        WHERE id = :commentId
        """
    )
    suspend fun toggleCommentLike(commentId: Long)

    @Query("UPDATE stories SET isViewed = 1 WHERE id = :storyId")
    suspend fun markStoryViewed(storyId: Long)

    @Query("DELETE FROM posts WHERE id = :postId")
    suspend fun deletePostById(postId: Long)

    @Query(
        """
        UPDATE user_profile
        SET displayName = :displayName, handle = :handle, bio = :bio, website = :website
        WHERE id = 1
        """
    )
    suspend fun updateProfileText(
        displayName: String,
        handle: String,
        bio: String,
        website: String,
    )
}
