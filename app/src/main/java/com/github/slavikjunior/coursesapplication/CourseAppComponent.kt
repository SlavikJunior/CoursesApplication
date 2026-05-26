package com.github.slavikjunior.coursesapplication

import com.github.slavikjunior.navigation.CoreNavigationComponent
import dagger.Component
import javax.inject.Scope

@Scope
internal annotation class CourseAppScope

@Component(
    dependencies = [CoreNavigationComponent::class]
)
@CourseAppScope
interface CourseAppComponent {

    fun inject(mainActivity: MainActivity)

    @Component.Builder
    interface Builder {
        fun coreNavigationComponent(component: CoreNavigationComponent): Builder
        fun build(): CourseAppComponent
    }
}
