package com.github.slavikjunior.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.github.slavikjunior.database.entity.FavoriteCourse
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteCourseDao {

    @Query("SELECT * FROM favorite_products WHERE product_id = :courseId AND deleted_at IS NULL LIMIT 1")
    suspend fun findActiveByCourseId(courseId: Long): FavoriteCourse?

    @Insert
    suspend fun insert(favoriteCourse: FavoriteCourse)

    @Query("UPDATE favorite_products SET deleted_at = :deletedAt WHERE product_id = :courseId AND deleted_at IS NULL")
    suspend fun softDelete(courseId: Long, deletedAt: Long)

    @Query("SELECT product_id FROM favorite_products WHERE deleted_at IS NULL")
    fun observeActiveFavoriteCourseIds(): Flow<List<Long>>
}
