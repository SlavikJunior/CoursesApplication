package com.github.slavikjunior.impl.catalogscreen

import com.github.slavikjunior.api.domain.model.Course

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
