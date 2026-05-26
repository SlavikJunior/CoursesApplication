package com.github.slavikjunior.impl.data.repository

import com.github.slavikjunior.common.Result
import com.github.slavikjunior.common.asErrorResult
import com.github.slavikjunior.api.domain.model.Course
import com.github.slavikjunior.api.domain.model.ID
import com.github.slavikjunior.api.domain.repository.CatalogRepository
import com.github.slavikjunior.database.dao.FavoriteCourseDao
import com.github.slavikjunior.database.entity.FavoriteCourse
import com.github.slavikjunior.impl.data.mapper.toCourse
import com.github.slavikjunior.impl.data.service.CatalogService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlin.time.Clock
import javax.inject.Inject

internal class CatalogRepositoryImpl
@Inject constructor(
    private val catalogService: CatalogService,
    private val favoriteCourseDao: FavoriteCourseDao,
) : CatalogRepository {

    override fun loadCoursesFromServer(): Flow<Result<List<Course>>> {
        return flow<Result<List<Course>>> {
            val courses = catalogService.loadCourses().courses.map { it.toCourse() }
            emit(Result.Success(courses))
        }.catch { cause ->
            emit(cause.asErrorResult())
        }
    }

    override suspend fun toggleFavoriteCourse(courseID: ID): Result<Boolean> {
        return try {
            val longId = courseID.value.toLong()
            val existing = favoriteCourseDao.findActiveByCourseId(longId)
            if (existing != null) {
                favoriteCourseDao.softDelete(longId, Clock.System.now().epochSeconds)
                Result.Success(false)
            } else {
                favoriteCourseDao.insert(FavoriteCourse(courseId = longId))
                Result.Success(true)
            }
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
}
