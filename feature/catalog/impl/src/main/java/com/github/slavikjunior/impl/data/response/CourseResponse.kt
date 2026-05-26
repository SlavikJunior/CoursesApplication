package com.github.slavikjunior.impl.data.response

import kotlinx.serialization.Serializable

@Serializable
internal data class CourseResponse(
    val courses: List<CourseFromServer>
)

@Serializable
internal data class CourseFromServer(
    val id: Int,
    val title: String,
    val text: String,
    val price: String,
    val rate: String,
    val startDate: String,
    val hasLike: Boolean,
    val publishDate: String
)