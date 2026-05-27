package com.github.slavikjunior.impl.navigationentry

import androidx.lifecycle.ViewModelProvider
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.github.slavikjunior.api.route.FavoritesRoute
import com.github.slavikjunior.impl.favoritesscreen.FavoritesScreen

fun EntryProviderScope<NavKey>.favoritesScreenEntry(
    viewmodelFactory: ViewModelProvider.Factory,
) {
    entry<FavoritesRoute> {
        FavoritesScreen(viewModelFactory = viewmodelFactory)
    }
}
