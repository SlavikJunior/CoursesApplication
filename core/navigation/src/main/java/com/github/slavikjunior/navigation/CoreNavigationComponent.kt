package com.github.slavikjunior.navigation

import com.arttttt.nav3router.Router
import dagger.Component
import dagger.Module
import dagger.Provides
import javax.inject.Scope

@Scope
internal annotation class CoreNavigationScope

@Component(
    modules = [CoreNavigationModule::class]
)
@CoreNavigationScope
interface CoreNavigationComponent {

    val router: Router<Route>
}

@Module
internal object CoreNavigationModule {

    @[Provides CoreNavigationScope]
    fun provideRouter() = Router<Route>()
}