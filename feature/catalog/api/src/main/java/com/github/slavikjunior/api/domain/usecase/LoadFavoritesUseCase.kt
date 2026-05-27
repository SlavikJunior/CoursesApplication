package com.github.slavikjunior.api.domain.usecase

import com.github.slavikjunior.api.domain.model.Course
import com.github.slavikjunior.common.Result
import kotlinx.coroutines.flow.Flow

interface LoadFavoritesUseCase {
    operator fun invoke(): Flow<Result<List<Course>>>
}
