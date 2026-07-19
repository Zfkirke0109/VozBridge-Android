plugins {
    id("com.android.application")
}

android {
    namespace = "com.zfkirke0109.vozbridge"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.zfkirke0109.vozbridge"
        minSdk = 29
        targetSdk = 36
        versionCode = 1
        versionName = "0.1.0-research"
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

    packaging {
        resources {
            excludes += setOf("META-INF/DEPENDENCIES", "META-INF/NOTICE*", "META-INF/LICENSE*")
        }
    }
}

dependencies {
    implementation("org.pytorch:pytorch_android_lite:2.1.0")
    testImplementation("junit:junit:4.13.2")
}
