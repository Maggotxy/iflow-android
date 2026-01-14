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
        // iFlow SDK Maven 仓库
        maven { url = uri("https://repo.iflow.cn/repository/maven-public/") }
    }
}

rootProject.name = "iFlowMobile"
include(":app")