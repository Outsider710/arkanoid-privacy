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
include(":feature:settings")
include(":feature:achievements")
include(":core:game-engine")
include(":core:audio")
include(":core:input")
