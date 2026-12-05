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

includeBuild("../libs") {
    dependencySubstitution {
        substitute(module("com.decent:usb-audio-driver"))
            .using(project(":decent-usb-audio-driver"))
        substitute(module("com.decent:usb-audio-wrapper-media3"))
            .using(project(":decent-usb-audio-wrapper-media3"))
    }
}

rootProject.name = "DecentVideo"
include(":app")
