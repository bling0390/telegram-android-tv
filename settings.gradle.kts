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
        google()
        mavenCentral()
    }
}

rootProject.name = "TelegramAndroidTv"

include(":app")

include(":core:common")
include(":core:model")
include(":core:domain")
include(":core:designsystem")
include(":core:tdlib")

include(":data:fake")
include(":data:telegram")

include(":feature:bootstrap")
include(":feature:auth")
include(":feature:home")
include(":feature:mediafeed")
include(":feature:imageviewer")
include(":feature:videoplayer")
include(":feature:settings")
