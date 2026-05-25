package com.github.slavikjunior.network

import com.github.slavikjunior.di.BaseUrl
import com.github.slavikjunior.di.CallTimeout
import com.github.slavikjunior.di.CoreDiComponent
import com.github.slavikjunior.di.ReadTimeout
import com.github.slavikjunior.di.WriteTimeout
import com.github.slavikjunior.json.CoreJsonComponent
import dagger.Binds
import dagger.BindsInstance
import dagger.Component
import dagger.Module
import dagger.Provides
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Scope

@Scope
internal annotation class CoreNetworkScope

@Component(
    modules = [CoreNetworkModule::class],
    dependencies = [CoreDiComponent::class]
)
@CoreNetworkScope
interface CoreNetworkComponent {

    val retrofit: Retrofit

    @Component.Builder
    interface Builder {
        fun coreDiComponent(coreDiComponent: CoreDiComponent): Builder
        @BindsInstance fun json(json: Json): Builder
        fun build(): CoreNetworkComponent
    }
}

@Module
internal object CoreNetworkModule {

    @Provides
    @CoreNetworkScope
    fun provideOkHttpClient(
        @CallTimeout callTimeoutSeconds: Long,
        @ReadTimeout readTimeOutSeconds: Long,
        @WriteTimeout writeTimeoutSeconds: Long
    ): OkHttpClient {

        return OkHttpClient.Builder()
            .callTimeout(timeout = callTimeoutSeconds, TimeUnit.SECONDS)
            .readTimeout(timeout = readTimeOutSeconds, TimeUnit.SECONDS)
            .writeTimeout(timeout = writeTimeoutSeconds, TimeUnit.SECONDS)
            .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BODY })
            .build()
    }

    @Provides
    @CoreNetworkScope
    fun provideRetrofit(
        json: Json,
        client: OkHttpClient,
        @BaseUrl baseUrl: String
    ): Retrofit {
        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .client(client)
            .build()
    }
}