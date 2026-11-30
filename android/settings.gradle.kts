// 專案設定：從哪裡下載套件、包含哪些模組
// Project settings: where to download libraries and which modules to include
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

rootProject.name = "OutdoorAchievementMap"
include(":app")
