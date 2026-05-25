package com.github.slavikjunior.database.common

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.github.slavikjunior.database.dao.FavoriteCourseDao
import com.github.slavikjunior.database.entity.FavoriteCourse

@Database(
    version = CoursesDatabase.COURSES_DATABASE_VERSION,
    exportSchema = false,
    entities = [FavoriteCourse::class]
)
@TypeConverters(TypeConverter::class)
abstract class CoursesDatabase : RoomDatabase() {

    abstract fun favoriteCourseDao(): FavoriteCourseDao

    companion object {
        const val COURSES_DATABASE_NAME = "CoursesDatabase"
        private const val COURSES_DATABASE_VERSION = 1
    }
}