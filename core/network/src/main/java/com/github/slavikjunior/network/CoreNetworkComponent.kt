package com.github.slavikjunior.network

import com.github.slavikjunior.di.BaseUrl
import com.github.slavikjunior.di.CallTimeout
import com.github.slavikjunior.di.CoreDiComponent
import com.github.slavikjunior.di.ReadTimeout
import com.github.slavikjunior.di.WriteTimeout
import dagger.BindsInstance
import dagger.Component
import dagger.Module
import dagger.Provides
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.json.Json
import kotlinx.serialization.serializerOrNull
import okhttp3.OkHttpClient
import okhttp3.ResponseBody
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Converter
import retrofit2.Retrofit
import java.lang.reflect.Type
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
            .addConverterFactory(json.converterFactory())
            .client(client)
            .build()
    }
}

@OptIn(ExperimentalSerializationApi::class)
private fun Json.converterFactory(): Converter.Factory {
    val json = this
    return object : Converter.Factory() {
        override fun responseBodyConverter(
            type: Type,
            annotations: Array<out Annotation>,
            retrofit: Retrofit,
        ): Converter<ResponseBody, *>? {
            @Suppress("UNCHECKED_CAST")
            val serializer = serializerOrNull(type) ?: return null
            return Converter<ResponseBody, Any> { body ->
                json.decodeFromString(serializer, body.string())
            }
        }
    }
}