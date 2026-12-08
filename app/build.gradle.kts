plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

val firebaseDbUrl: String = (
    project.findProperty("MAYAK_FIREBASE_URL")?.toString()
        ?: System.getenv("MAYAK_FIREBASE_URL")
        ?: ""
    ).trim().trimEnd('/')

val webQrChatUrl: String = (
    project.findProperty("MAYAK_WEB_QR_URL")?.toString()
        ?: System.getenv("MAYAK_WEB_QR_URL")
        ?: ""
    ).trim()

fun escapeForBuildConfig(value: String): String =
    value.replace("\\", "\\\\").replace("\"", "\\\"")

android {
    namespace = "com.mayak.radar"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.mayak.radar"
        minSdk = 26
        targetSdk = 34
        versionCode = 4
        versionName = "1.3.0"

        buildConfigField("String", "FIREBASE_DB_URL", "\"${escapeForBuildConfig(firebaseDbUrl)}\"")
        buildConfigField("String", "WEB_QR_BASE_URL", "\"${escapeForBuildConfig(webQrChatUrl)}\"")

        vectorDrawables {
            useSupportLibrary = true
        }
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
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.14"
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.06.00")
    implementation(composeBom)

    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.4")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.4")
    implementation("androidx.activity:activity-compose:1.9.1")

    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")

    // Android Auto (Car App Library — POI & Messaging Notifications)
    implementation("androidx.car.app:app:1.4.0")

    // Offline Bluetooth + Wi-Fi Direct Mesh (Google Nearby Connections)
    implementation("com.google.android.gms:play-services-nearby:19.3.0")
    // GPS Location for Online Hybrid Mode
    implementation("com.google.android.gms:play-services-location:21.3.0")

    // Real Scannable QR Code Generation (ZXing)
    implementation("com.google.zxing:core:3.5.3")

    // Lightweight HTTP client for Online GPS & Anonymous Web QR Chat (Firebase RTDB REST)
    implementation("com.squareup.okhttp3:okhttp:4.12.0")

    // Coroutines
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")

    debugImplementation("androidx.compose.ui:ui-tooling")
}
