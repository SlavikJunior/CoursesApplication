package com.github.slavikjunior.json

import dagger.Component
import dagger.Module
import dagger.Provides
import kotlinx.serialization.json.Json
import javax.inject.Scope

@Scope
internal annotation class CoreJsonScope

@Component(
    modules = [CoreJsonModule::class]
)
@CoreJsonScope
interface CoreJsonComponent {

    val json: Json
}

@Module
internal object CoreJsonModule {

    @[Provides CoreJsonScope]
    fun provideJson() = Json {
        ignoreUnknownKeys = true
        explicitNulls = true
        encodeDefaults = true
        decodeEnumsCaseInsensitive = true
    }
}