plugins {
    id("com.android.application")
}

android {
    namespace = "com.updaterkit.sample"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.updaterkit.sample"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }

    lint {
        abortOnError = false
    }
}

dependencies {
    implementation(project(":updater"))
}
