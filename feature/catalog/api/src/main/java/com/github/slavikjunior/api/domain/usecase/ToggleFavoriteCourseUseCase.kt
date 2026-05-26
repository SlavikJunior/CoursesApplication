package com.github.slavikjunior.api.domain.usecase

import com.github.slavikjunior.common.Result
import com.github.slavikjunior.api.domain.model.ID

interface ToggleFavoriteCourseUseCase {

    suspend operator fun invoke(courseID: ID): Result<Boolean>
}
