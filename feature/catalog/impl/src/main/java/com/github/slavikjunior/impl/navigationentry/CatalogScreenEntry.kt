package com.github.slavikjunior.impl.navigationentry

import androidx.lifecycle.ViewModelProvider
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.github.slavikjunior.api.route.CatalogRoute
import com.github.slavikjunior.impl.catalogscreen.CatalogScreen

fun EntryProviderScope<NavKey>.catalogScreenEntry(
    viewmodelFactory: ViewModelProvider.Factory
) {
    entry<CatalogRoute> {
        CatalogScreen(
            viewModelFactory = viewmodelFactory
        )
    }
}