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
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        // BẮT BUỘC: Thêm JitPack repository (Sử dụng cú pháp Kotlin DSL)
        maven { url = uri("https://jitpack.io") }
    }
}

rootProject.name = "appwther"
include(":app")