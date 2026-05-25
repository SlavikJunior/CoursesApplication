package com.github.slavikjunior.impl.navigationentry

import androidx.lifecycle.ViewModelProvider
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.github.slavikjunior.auth.api.route.AuthRoute
import com.github.slavikjunior.impl.authscreen.AuthScreen

fun EntryProviderScope<NavKey>.authScreenEntry(
    viewModelFactory: ViewModelProvider.Factory,
) {
    entry<AuthRoute> {
        AuthScreen(viewModelFactory = viewModelFactory)
    }
}
