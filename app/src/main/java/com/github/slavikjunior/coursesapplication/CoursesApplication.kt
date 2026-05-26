package com.github.slavikjunior.coursesapplication

import android.app.Application
import android.content.Context
import com.github.slavikjunior.database.CoreDatabaseComponent
import com.github.slavikjunior.database.DaggerCoreDatabaseComponent
import com.github.slavikjunior.di.CoreDiComponent
import com.github.slavikjunior.di.DaggerCoreDiComponent
import com.github.slavikjunior.impl.di.DaggerFeatureAuthComponent
import com.github.slavikjunior.impl.di.DaggerFeatureCatalogComponent
import com.github.slavikjunior.impl.di.FeatureAuthComponent
import com.github.slavikjunior.impl.di.FeatureCatalogComponent
import com.github.slavikjunior.json.CoreJsonComponent
import com.github.slavikjunior.json.DaggerCoreJsonComponent
import com.github.slavikjunior.navigation.CoreNavigationComponent
import com.github.slavikjunior.navigation.DaggerCoreNavigationComponent
import com.github.slavikjunior.network.CoreNetworkComponent
import com.github.slavikjunior.network.DaggerCoreNetworkComponent

class CoursesApplication : Application() {

    internal val coreDiComponent: CoreDiComponent by lazy {
        DaggerCoreDiComponent.create()
    }
    internal val coreJsonComponent: CoreJsonComponent by lazy {
        DaggerCoreJsonComponent.create()
    }
    internal val coreDatabaseComponent: CoreDatabaseComponent by lazy {
        DaggerCoreDatabaseComponent.builder()
            .coreDiComponent(coreDiComponent)
            .json(coreJsonComponent.json)
            .applicationContext(this)
            .build()
    }
    internal val coreNavigationComponent: CoreNavigationComponent by lazy {
        DaggerCoreNavigationComponent.create()
    }
    internal val coreNetworkComponent: CoreNetworkComponent by lazy {
        DaggerCoreNetworkComponent.builder()
            .coreDiComponent(coreDiComponent)
            .json(coreJsonComponent.json)
            .build()
    }
    internal val courseAppComponent: CourseAppComponent by lazy {
        DaggerCourseAppComponent.builder()
            .coreNavigationComponent(coreNavigationComponent)
            .build()
    }

    internal lateinit var featureAuthComponent: FeatureAuthComponent
    internal lateinit var featureCatalogComponent: FeatureCatalogComponent

    override fun onCreate() {
        super.onCreate()

        featureAuthComponent = DaggerFeatureAuthComponent.builder()
            .router(coreNavigationComponent.router)
            .retrofit(coreNetworkComponent.retrofit)
            .build()

        featureCatalogComponent = DaggerFeatureCatalogComponent.builder()
            .router(coreNavigationComponent.router)
            .retrofit(coreNetworkComponent.retrofit)
            .coreDatabaseComponent(coreDatabaseComponent)
            .build()
    }
}

fun Context.courseAppComponent(): CourseAppComponent {
    return when (this) {
        is CoursesApplication -> courseAppComponent
        else -> applicationContext.courseAppComponent()
    }
}

fun Context.featureCatalogComponent(): FeatureCatalogComponent {
    return when (this) {
        is CoursesApplication -> featureCatalogComponent
        else -> applicationContext.featureCatalogComponent()
    }
}

fun Context.featureAuthComponent(): FeatureAuthComponent {
    return when (this) {
        is CoursesApplication -> featureAuthComponent
        else -> applicationContext.featureAuthComponent()
    }
}
