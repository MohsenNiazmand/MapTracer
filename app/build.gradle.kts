import java.io.FileInputStream
import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("com.google.android.libraries.mapsplatform.secrets-gradle-plugin")
    id("com.google.dagger.hilt.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.devtools.ksp")
    id("com.google.gms.google-services")

}

// Load key.properties file
val keyPropertiesFile = rootProject.file("key.properties")
val keyProperties = Properties()
if (keyPropertiesFile.exists()) {
    keyProperties.load(FileInputStream(keyPropertiesFile))
}

android {
    signingConfigs {
        create("release") {
            storeFile = file(keyProperties["storeFile"] as String)
            storePassword = keyProperties["storePassword"] as String
            keyPassword = keyProperties["keyPassword"] as String
            keyAlias = keyProperties["keyAlias"] as String
        }
    }
    namespace = "com.mohsenniazmand.maptracer"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.mohsenniazmand.maptracer"
        minSdk = 23
        targetSdk = 35
        versionCode = 5
        versionName = "1.3"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
        signingConfig = signingConfigs.getByName("debug")
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_19
        targetCompatibility = JavaVersion.VERSION_19
    }
    kotlinOptions {
        jvmTarget = "19"
    }
    buildFeatures {
        buildConfig = true
        compose = true
    }
    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.15"
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.16.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.9.0")
    implementation("androidx.activity:activity-compose:1.10.1")
    implementation(platform("androidx.compose:compose-bom:2025.05.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")

    //MAP
    implementation("com.google.maps.android:maps-compose:2.14.0")
    implementation("com.google.android.gms:play-services-maps:19.2.0")
    implementation("com.google.android.gms:play-services-location:21.3.0")
    implementation("com.google.maps.android:android-maps-utils:3.14.0")


    //Hilt
    implementation("com.google.dagger:hilt-android:2.56.2")
    implementation("androidx.lifecycle:lifecycle-process:2.9.0")
    implementation("androidx.appcompat:appcompat:1.7.1")
    ksp("com.google.dagger:hilt-android-compiler:2.56.2")
    ksp("com.google.dagger:hilt-compiler:2.56.2")
    implementation("androidx.hilt:hilt-navigation-compose:1.2.0")


    implementation("androidx.compose.ui:ui-test-junit4-android:1.8.1")
    implementation("androidx.work:work-runtime-ktx:2.10.1")
    implementation("com.google.accompanist:accompanist-permissions:0.33.2-alpha")
    implementation("androidx.compose.runtime:runtime-livedata:1.8.1")
    implementation("androidx.navigation:navigation-compose:2.9.0")
    implementation("androidx.compose.material3:material3:1.3.2")
    // Retrofit
    implementation ("com.squareup.retrofit2:retrofit:2.9.0")
    implementation ("com.squareup.retrofit2:converter-gson:2.9.0")

    // OkHttp for network logging
    implementation ("com.squareup.okhttp3:logging-interceptor:4.9.1")

    // Jetpack Compose
    implementation ("androidx.compose.ui:ui:1.8.1")
    implementation ("androidx.compose.material:material:1.8.1")
    implementation ("androidx.compose.ui:ui-tooling:1.8.1")


    implementation ("androidx.lifecycle:lifecycle-viewmodel-compose:2.9.0")
    implementation ("androidx.lifecycle:lifecycle-runtime-ktx:2.9.0")


    // Room dependencies
    implementation ("androidx.room:room-runtime:2.7.1" )// Replace with the latest version


    // Optional: If you are using Kotlin Flow
    implementation ("androidx.room:room-ktx:2.7.1") // Replace with the latest version
    ksp("androidx.room:room-compiler:2.7.1")



    //firebase
    implementation("com.google.firebase:firebase-messaging:25.0.0")
    implementation("com.google.firebase:firebase-analytics:23.0.0")
    // Add the Firebase BOM (Bill of Materials) to manage your Firebase versions
    implementation (platform("com.google.firebase:firebase-bom:34.1.0"))



    // Coroutines
    implementation ("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.7.3")
    implementation ("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")

    //EncryptedSharedPreferences
    implementation ("androidx.security:security-crypto:1.1.0-alpha07")

    //image loading
    implementation ("io.coil-kt:coil-compose:2.7.0")


    //cropper
    implementation ("com.github.yalantis:ucrop:2.2.9")


    //socket io
    implementation ("io.socket:socket.io-client:2.0.1")


    //lottie
    implementation ("com.airbnb.android:lottie-compose:6.0.0")


    //Icon
//    implementation ("androidx.compose.material:material-icons-extended")

    //Shimmer
    implementation("com.google.accompanist:accompanist-placeholder-material:0.31.5-beta")

    testImplementation ("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.7.3")
    testImplementation ("io.mockk:mockk:1.12.0")
    testImplementation ("androidx.arch.core:core-testing:2.2.0")
    testImplementation ("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.7.3")



    testImplementation("junit:junit:4.13.2")

    androidTestImplementation(platform("androidx.compose:compose-bom:2025.05.00"))
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")

    androidTestImplementation("androidx.navigation:navigation-testing:2.9.0")
    androidTestImplementation("androidx.compose.ui:ui-test-junit4:1.8.1")


}