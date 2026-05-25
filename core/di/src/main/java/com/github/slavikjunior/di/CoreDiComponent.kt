package com.github.slavikjunior.di

import dagger.Component
import dagger.Module
import dagger.Provides
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import javax.inject.Scope

@Scope
internal annotation class CoreDiScope

@Component(
    modules = [
        CoreDiDispatchersModule::class,
        CoreDiNetworkModule::class
    ]
)
@CoreDiScope
interface CoreDiComponent {

    @get:CallTimeout
    val callTimeoutSeconds: Long
    @get:ReadTimeout
    val readTimeoutSeconds: Long
    @get:WriteTimeout
    val writeTimeoutSeconds: Long

    @get:BaseUrl
    val baseUrl: String

    @get:DispatcherIO
    val dispatcherIO: CoroutineDispatcher
    @get:DispatcherDefault
    val dispatcherDefault: CoroutineDispatcher
    @get:DispatcherUnconfined
    val dispatcherUnconfined: CoroutineDispatcher
    @get:DispatcherMain
    val dispatcherMain: CoroutineDispatcher
}

@Module
internal object CoreDiDispatchersModule {

    @[Provides CoreDiScope DispatcherIO]
    fun provideDispatcherIO(): CoroutineDispatcher = Dispatchers.IO

    @[Provides CoreDiScope DispatcherDefault]
    fun provideDispatcherDefault(): CoroutineDispatcher = Dispatchers.Default

    @[Provides CoreDiScope DispatcherUnconfined]
    fun provideDispatcherUnconfined(): CoroutineDispatcher = Dispatchers.Unconfined

    @[Provides CoreDiScope DispatcherMain]
    fun provideDispatcherMain(): CoroutineDispatcher = Dispatchers.Main
}

@Module
internal object CoreDiNetworkModule {

    @[Provides CoreDiScope BaseUrl] fun provideBaseUrl() = "https://drive.usercontent.google.com"

    @[Provides CoreDiScope CallTimeout] fun provideCallTimeOutSeconds() =  10L
    @[Provides CoreDiScope ReadTimeout] fun provideRaedTimeOutSeconds() =  10L
    @[Provides CoreDiScope WriteTimeout] fun provideWriteTimeOutSeconds() =  10L
}