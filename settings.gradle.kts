pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        mavenLocal()
        mavenCentral()
        google()
        gradlePluginPortal()
    }
}

rootProject.name = "Arkanoid"
include(":app")
include(":core:domain")
include(":core:data")
include(":core:presentation")
include(":feature:auth")
include(":feature:game")
include(":feature:ranking")
