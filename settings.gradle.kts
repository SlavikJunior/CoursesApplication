pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "CoursesApplication"

// app
include(":app")


// core modules
include(":core:common")
include(":core:utils")
include(":core:design-system")
include(":core:database")
include(":core:network")
include(":core:json")
include(":core:navigation")
include(":core:di")


// feature modules
include(":feature:auth:api")
include(":feature:auth:impl")

include(":feature:catalog:api")
include(":feature:catalog:impl")