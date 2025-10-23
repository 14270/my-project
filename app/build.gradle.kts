import org.gradle.kotlin.dsl.implementation

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.google.gms.google.services)
    id("org.jetbrains.kotlin.kapt") // ✅ Add this line
}

android {
    namespace = "com.example.myproject"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.myproject"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
}

dependencies {
    // 1. ADD THE FIREBASE BOM HERE (Replace LATEST_BOM_VERSION with the current version, e.g., 32.7.4)
    implementation (platform("com.google.firebase:firebase-bom:32.7.4"))

    // AndroidX and Material dependencies
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)

    // Firebase dependencies (VERSION REMOVED - BOM handles it)
    implementation(libs.firebase.auth)
    implementation ("com.google.firebase:firebase-messaging-ktx") // Version number removed!
    implementation(libs.firebase.database)
    implementation(libs.firebase.firestore)

    // Other dependencies
    implementation(libs.androidx.credentials)
    implementation(libs.androidx.credentials.play.services.auth)
    implementation("com.google.android.gms:play-services-auth:20.7.0")
    implementation(libs.googleid)
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3") // Keep version for non-Firebase lib

    implementation ("de.hdodenhof:circleimageview:3.1.0")
    implementation ("com.github.bumptech.glide:glide:4.16.0")
    kapt ("com.github.bumptech.glide:compiler:4.16.0")

    implementation("com.google.android.material:material:1.11.0")

    // Testing dependencies
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}