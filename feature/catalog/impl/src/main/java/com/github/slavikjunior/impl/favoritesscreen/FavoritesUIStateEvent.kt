package com.github.slavikjunior.impl.favoritesscreen

import com.github.slavikjunior.api.domain.model.ID

interface FavoritesUIStateEvent {

    data class ToggleFavoriteCourse(val courseID: ID) : FavoritesUIStateEvent
    data object NavigateToHome : FavoritesUIStateEvent
    data object NavigateToAccount : FavoritesUIStateEvent
}
