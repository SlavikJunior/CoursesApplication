package com.github.slavikjunior.api.domain.usecase

import com.github.slavikjunior.common.Result
import com.github.slavikjunior.api.domain.model.Course
import kotlinx.coroutines.flow.Flow

interface LoadCoursesFromServerUseCase {

    operator fun invoke(): Flow<Result<List<Course>>>
}
