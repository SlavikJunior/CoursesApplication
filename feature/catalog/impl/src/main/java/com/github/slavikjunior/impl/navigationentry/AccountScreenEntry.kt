package com.github.slavikjunior.impl.navigationentry

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.github.slavikjunior.api.route.AccountRoute
import com.github.slavikjunior.impl.accountscreen.AccountScreen

fun EntryProviderScope<NavKey>.accountScreenEntry(
    onNavigateToHome: () -> Unit,
    onNavigateToFavorites: () -> Unit,
) {
    entry<AccountRoute> {
        AccountScreen(
            onNavigateToHome = onNavigateToHome,
            onNavigateToFavorites = onNavigateToFavorites,
        )
    }
}
