package com.github.slavikjunior.impl.usecase

import com.github.slavikjunior.common.Result
import com.github.slavikjunior.api.domain.model.Course
import com.github.slavikjunior.api.domain.repository.CatalogRepository
import com.github.slavikjunior.api.domain.usecase.LoadCoursesFromServerUseCase
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

internal class LoadCoursesFromServerUseCaseImpl
@Inject constructor(
    private val repository: CatalogRepository
) : LoadCoursesFromServerUseCase {

    override fun invoke(): Flow<Result<List<Course>>> = repository.loadCoursesFromServer()
}
