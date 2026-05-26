package com.github.slavikjunior.impl.data.mapper

import com.github.slavikjunior.api.domain.model.Course
import com.github.slavikjunior.api.domain.model.Price
import com.github.slavikjunior.impl.data.response.CourseFromServer

internal fun CourseFromServer.toCourse(): Course =
    Course(
        id = id.toString(),
        title = title,
        text = text,
        price = Price(firstPart = price.substringBefore(" ").toInt(), secondPart = price.substringAfter(" ").toInt()),
        rate = rate.toFloat(),
        startDate = startDate,
        hasLike = hasLike,
        publishDate = publishDate
    )