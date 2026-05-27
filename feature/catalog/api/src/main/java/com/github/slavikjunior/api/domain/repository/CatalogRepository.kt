package com.github.slavikjunior.api.domain.repository

import com.github.slavikjunior.common.Result
import com.github.slavikjunior.api.domain.model.Course
import com.github.slavikjunior.api.domain.model.ID
import kotlinx.coroutines.flow.Flow

interface CatalogRepository {

    fun loadCoursesFromServer(): Flow<Result<List<Course>>>

    fun loadFavoriteCourses(): Flow<Result<List<Course>>>

    suspend fun toggleFavoriteCourse(courseID: ID): Result<Boolean>
}
