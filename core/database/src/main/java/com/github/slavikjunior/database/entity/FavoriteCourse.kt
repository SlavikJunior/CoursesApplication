package com.github.slavikjunior.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.github.slavikjunior.database.entity.FavoriteCourse.Companion.TABLE_NAME
import kotlin.time.Clock

@Entity(
    tableName = TABLE_NAME
)
data class FavoriteCourse(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,

    @ColumnInfo("product_id") val courseId: Long = 0,

    @ColumnInfo("created_at") val createdAt: Long = Clock.System.now().epochSeconds,
    @ColumnInfo("deleted_at") val deletedAt: Long? = null,
) {

    companion object {
        const val TABLE_NAME = "favorite_products"
    }
}