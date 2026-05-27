package com.github.slavikjunior.impl.catalogscreen

import com.github.slavikjunior.api.domain.model.Course
import com.github.slavikjunior.api.domain.model.Price

data class CatalogUiStateCourseItem(
    val id: String,
    val title: String,
    val text: String,
    val price: Price,
    val rate: Float,
    val startDate: String,
    val hasLike: Boolean,
    val publishDate: String,
    val imageUrl: String? = null
)

interface CatalogUiState {

    data object Loading : CatalogUiState
    data class Error(val message: String) : CatalogUiState
    data class Success(val items: List<CatalogUiStateCourseItem> = emptyList()) : CatalogUiState
}

internal fun Course.toCatalogUiStateCourseItem(): CatalogUiStateCourseItem = CatalogUiStateCourseItem(
    id = id,
    title = title,
    text = text,
    price = price,
    rate = rate,
    startDate = startDate,
    hasLike = hasLike,
    publishDate = publishDate,
)