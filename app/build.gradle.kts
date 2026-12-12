plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.saad.driverid"

    // Gives our Java code access to the car API (Car, CarPropertyManager).
    // The library is already on the car, so it is not packed into our app.
    useLibrary("android.car")

    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.saad.driverid"
        minSdk = 29
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.appcompat)
    implementation(libs.material)
    testImplementation(libs.junit)
    // InstantTaskExecutorRule: lets LiveData work in plain JUnit tests (no Android main thread)
    testImplementation(libs.core.testing)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)
}