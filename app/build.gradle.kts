plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "fr.meteocomparateur"
    compileSdk = 35

    signingConfigs {
        create("ci") {
            // Explicit path: both variants must use the exact keystore restored by Actions.
            storeFile = file("${System.getProperty("user.home")}/.android/debug.keystore")
            storePassword = "android"
            keyAlias = "androiddebugkey"
            keyPassword = "android"
        }
    }

    defaultConfig {
        applicationId = "fr.meteocomparateur"
        minSdk = 26
        targetSdk = 35
        versionCode = 21
        versionName = "0.14.4"
    }

    buildTypes {
        debug {
            signingConfig = signingConfigs.getByName("ci")
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
        }
        release {
            isMinifyEnabled = false
            // Personal distribution: use the same persistent CI debug certificate as test APKs.
            // This project is not intended for Google Play.
            signingConfig = signingConfigs.getByName("ci")
            applicationIdSuffix = ".debug"
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}
