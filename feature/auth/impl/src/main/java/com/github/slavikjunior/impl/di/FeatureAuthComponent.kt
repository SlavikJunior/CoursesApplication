package com.github.slavikjunior.impl.di

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.arttttt.nav3router.Router
import com.github.slavikjunior.di.MultiBindingFactory
import com.github.slavikjunior.di.ViewModelKey
import com.github.slavikjunior.impl.authscreen.AuthViewModel
import com.github.slavikjunior.navigation.Route
import dagger.Binds
import dagger.BindsInstance
import dagger.Component
import dagger.Module
import dagger.multibindings.IntoMap
import retrofit2.Retrofit
import javax.inject.Scope

@Scope
internal annotation class FeatureAuthScope

@Component(
    modules = [FeatureAuthModule::class]
)
@FeatureAuthScope
interface FeatureAuthComponent {

    val viewModelFactory: ViewModelProvider.Factory

    @Component.Builder
    interface Builder {
        @BindsInstance fun router(router: Router<Route>): Builder
        @BindsInstance fun retrofit(retrofit: Retrofit): Builder
        fun build(): FeatureAuthComponent
    }
}

@Module(
    includes = [FeatureAuthBindingModule::class]
)
internal object FeatureAuthModule {}

@Module
internal interface FeatureAuthBindingModule {

    @[Binds IntoMap ViewModelKey(AuthViewModel::class)]
    fun bindsAuthViewModel(vm: AuthViewModel): ViewModel

    @Binds
    fun bindAuthViewModelFactory(f: MultiBindingFactory): ViewModelProvider.Factory
}
