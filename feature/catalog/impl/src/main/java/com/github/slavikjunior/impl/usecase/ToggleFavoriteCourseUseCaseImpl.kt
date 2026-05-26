package com.github.slavikjunior.impl.usecase

import com.github.slavikjunior.common.Result
import com.github.slavikjunior.api.domain.model.ID
import com.github.slavikjunior.api.domain.repository.CatalogRepository
import com.github.slavikjunior.api.domain.usecase.ToggleFavoriteCourseUseCase
import javax.inject.Inject

internal class ToggleFavoriteCourseUseCaseImpl
@Inject constructor(
    private val repository: CatalogRepository
) : ToggleFavoriteCourseUseCase {

    override suspend fun invoke(courseID: ID): Result<Boolean> = repository.toggleFavoriteCourse(courseID)
}
