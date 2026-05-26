package com.github.slavikjunior.api.domain.model

data class Course(
    val id: String,
    val title: String,
    val text: String,
    val price: Price,
    val rate: Float,
    val startDate: String,
    val hasLike: Boolean,
    val publishDate: String
)
