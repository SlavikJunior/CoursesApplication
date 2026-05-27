package com.github.slavikjunior.impl.usecase

import com.github.slavikjunior.api.domain.model.Course
import com.github.slavikjunior.api.domain.repository.CatalogRepository
import com.github.slavikjunior.api.domain.usecase.LoadFavoritesUseCase
import com.github.slavikjunior.common.Result
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

internal class LoadFavoritesUseCaseImpl
@Inject constructor(
    private val repository: CatalogRepository,
) : LoadFavoritesUseCase {

    override fun invoke(): Flow<Result<List<Course>>> = repository.loadFavoriteCourses()
}
