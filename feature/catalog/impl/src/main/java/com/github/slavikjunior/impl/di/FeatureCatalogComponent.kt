package com.github.slavikjunior.impl.di

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.arttttt.nav3router.Router
import com.github.slavikjunior.api.domain.repository.CatalogRepository
import com.github.slavikjunior.api.domain.usecase.LoadCoursesFromServerUseCase
import com.github.slavikjunior.api.domain.usecase.LoadFavoritesUseCase
import com.github.slavikjunior.api.domain.usecase.ToggleFavoriteCourseUseCase
import com.github.slavikjunior.database.CoreDatabaseComponent
import com.github.slavikjunior.di.MultiBindingFactory
import com.github.slavikjunior.di.ViewModelKey
import com.github.slavikjunior.impl.catalogscreen.CatalogViewModel
import com.github.slavikjunior.impl.data.repository.CatalogRepositoryImpl
import com.github.slavikjunior.impl.data.service.CatalogService
import com.github.slavikjunior.impl.favoritesscreen.FavoritesViewModel
import com.github.slavikjunior.impl.usecase.LoadCoursesFromServerUseCaseImpl
import com.github.slavikjunior.impl.usecase.LoadFavoritesUseCaseImpl
import com.github.slavikjunior.impl.usecase.ToggleFavoriteCourseUseCaseImpl
import com.github.slavikjunior.navigation.Route
import dagger.Binds
import dagger.BindsInstance
import dagger.Component
import dagger.Module
import dagger.Provides
import dagger.multibindings.IntoMap
import retrofit2.Retrofit
import javax.inject.Scope

@Scope
internal annotation class FeatureCatalogScope

@Component(
    modules = [FeatureCatalogModule::class],
    dependencies = [CoreDatabaseComponent::class]
)
@FeatureCatalogScope
interface FeatureCatalogComponent {

    val viewmodelFactory: ViewModelProvider.Factory

    @Component.Builder
    interface Builder {
        @BindsInstance fun router(router: Router<Route>): Builder
        @BindsInstance fun retrofit(retrofit: Retrofit): Builder
        fun coreDatabaseComponent(component: CoreDatabaseComponent): Builder
        fun build(): FeatureCatalogComponent
    }
}

@Module(
    includes = [FeatureCatalogBindingModule::class]
)
internal object FeatureCatalogModule {

    @Provides
    @FeatureCatalogScope
    fun provideCatalogService(retrofit: Retrofit): CatalogService =
        retrofit.create(CatalogService::class.java)
}

@Module
internal interface FeatureCatalogBindingModule {

    @Binds
    fun bindLoadCoursesFromServerUseCaseToImpl(impl: LoadCoursesFromServerUseCaseImpl): LoadCoursesFromServerUseCase

    @Binds
    fun bindLoadFavoritesUseCaseToImpl(impl: LoadFavoritesUseCaseImpl): LoadFavoritesUseCase

    @Binds
    fun bindToggleFavoriteCourseUseCaseToImpl(impl: ToggleFavoriteCourseUseCaseImpl): ToggleFavoriteCourseUseCase

    @Binds
    fun bindCatalogRepositoryToImpl(impl: CatalogRepositoryImpl): CatalogRepository

    @[Binds IntoMap ViewModelKey(CatalogViewModel::class)]
    fun bindsCatalogViewModel(vm: CatalogViewModel): ViewModel

    @[Binds IntoMap ViewModelKey(FavoritesViewModel::class)]
    fun bindsFavoritesViewModel(vm: FavoritesViewModel): ViewModel

    @Binds
    fun bindCatalogViewModelFactory(f: MultiBindingFactory): ViewModelProvider.Factory
}
