package com.github.slavikjunior.impl.catalogscreen

import com.github.slavikjunior.api.domain.model.ID

interface CatalogUIStateEvent {

    data class GetCourseDetail(val courseID: ID) : CatalogUIStateEvent
    data class SearchCourses(val query: String) : CatalogUIStateEvent
    data class ToggleFavoriteCourse(val courseID: ID) : CatalogUIStateEvent
    data object SortCourses : CatalogUIStateEvent
    data object NavigateToFavorites : CatalogUIStateEvent
    data object NavigateToAccount : CatalogUIStateEvent
}