package com.github.slavikjunior.coursesapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.arttttt.nav3router.Nav3Host
import com.arttttt.nav3router.Router
import com.github.slavikjunior.auth.api.route.AuthRoute
import com.github.slavikjunior.designsystem.CoursesApplicationTheme
import com.github.slavikjunior.api.route.CatalogRoute
import com.github.slavikjunior.api.route.FavoritesRoute
import com.github.slavikjunior.impl.navigationentry.accountScreenEntry
import com.github.slavikjunior.impl.navigationentry.authScreenEntry
import com.github.slavikjunior.impl.navigationentry.catalogScreenEntry
import com.github.slavikjunior.impl.navigationentry.favoritesScreenEntry
import com.github.slavikjunior.navigation.Route
import javax.inject.Inject

class MainActivity : ComponentActivity() {

    @Inject
    internal lateinit var router: Router<Route>

    override fun onCreate(savedInstanceState: Bundle?) {
        courseAppComponent().inject(this)

        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val authViewModelFactory = featureAuthComponent().viewModelFactory
        val catalogViewModelFactory = featureCatalogComponent().viewmodelFactory

        setContent {
            CoursesApplicationTheme {
                val backStack = rememberNavBackStack(AuthRoute)
                Nav3Host(
                    backStack = backStack,
                    router = router,
                ) { backStack: NavBackStack<NavKey>, onBack: () -> Unit, _ ->
                    NavDisplay(
                        backStack = backStack,
                        onBack = onBack,
                        entryProvider = entryProvider {
                            authScreenEntry(authViewModelFactory)
                            catalogScreenEntry(catalogViewModelFactory)
                            favoritesScreenEntry(catalogViewModelFactory)
                            accountScreenEntry(
                                onNavigateToHome = { router.replaceCurrent(CatalogRoute) },
                                onNavigateToFavorites = { router.replaceCurrent(FavoritesRoute) },
                            )
                        }
                    )
                }
            }
        }
    }
}
