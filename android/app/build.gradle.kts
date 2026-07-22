@file:Suppress("GradleDependency", "OldTargetApi", "SpellCheckingInspection", "UnusedSymbol", "KspContextDeclarationNotNull")

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("com.google.devtools.ksp")
    id("org.jetbrains.kotlin.plugin.compose")
    kotlin("plugin.serialization")
}

android {
    namespace = "com.smartlibrary"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.smartlibrary"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        vectorDrawables {
            useSupportLibrary = true
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
    kotlinOptions {
        jvmTarget = "1.8"
    }
    buildFeatures {
        compose = true
    }

    lint {
        baseline = file("lint-baseline.xml")
        checkReleaseBuilds = false
        abortOnError = false
        disable += listOf("GradleDependency", "NewerVersionAvailable")
    }
}

val coreKtxDep = "androidx.core:core-ktx:1.12.0"
val appcompatDep = "androidx.appcompat:appcompat:1.6.1"
val materialDep = "com.google.android.material:material:1.10.0"
val constraintLayoutDep = "androidx.constraintlayout:constraintlayout:2.1.4"
val lifecycleDep = "androidx.lifecycle:lifecycle-runtime-ktx:2.6.2"
val activityComposeDep = "androidx.activity:activity-compose:1.7.2"
val composeBomDep = "androidx.compose:compose-bom:2023.08.00"
val roomRuntimeDep = "androidx.room:room-runtime:2.6.1"
val roomKtxDep = "androidx.room:room-ktx:2.6.1"
val roomCompilerDep = "androidx.room:room-compiler:2.6.1"
val coilDep = "io.coil-kt:coil:2.7.0"
val workDep = "androidx.work:work-runtime-ktx:2.9.0"
val supabaseBomDep = "io.github.jan-tennert.supabase:bom:3.0.3"
val ktorDep = "io.ktor:ktor-client-android:3.0.3"

dependencies {
    implementation(coreKtxDep)
    implementation(appcompatDep)
    implementation(materialDep)
    implementation(constraintLayoutDep)
    implementation("androidx.cardview:cardview:1.0.0")
    implementation(lifecycleDep)
    implementation(activityComposeDep)
    implementation(platform(composeBomDep))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")

    // Room
    implementation(roomRuntimeDep)
    implementation(roomKtxDep)
    ksp(roomCompilerDep)

    // Image Loading
    implementation(coilDep)

    // WorkManager
    implementation(workDep)

    // Supabase
    implementation(platform(supabaseBomDep))
    implementation("io.github.jan-tennert.supabase:postgrest-kt")
    implementation("io.github.jan-tennert.supabase:auth-kt")
    implementation("io.github.jan-tennert.supabase:storage-kt")
    implementation(ktorDep)

    debugImplementation("androidx.compose.ui:ui-tooling")
}
