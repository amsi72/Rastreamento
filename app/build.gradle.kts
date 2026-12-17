import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.devtools.ksp")
}

val localProps = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.exists()) {
        file.inputStream().use { load(it) }
    }
}

fun getSecret(key: String): String {
    val fromEnv = System.getenv(key)
    if (!fromEnv.isNullOrBlank()) return fromEnv
    return localProps.getProperty(key) ?: ""
}

val resolvedVersionCode = getSecret("APP_VERSION_CODE").toIntOrNull()
    ?: ((System.getenv("GITHUB_RUN_NUMBER")?.toIntOrNull() ?: 0) + 2)
val resolvedVersionName = getSecret("APP_VERSION_NAME").ifBlank { "1.$resolvedVersionCode" }

android {
    namespace = "com.rastreamento"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.rastreamento"
        minSdk = 28
        targetSdk = 36
        versionCode = resolvedVersionCode
        versionName = resolvedVersionName

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        buildConfigField("String", "ML_ACCESS_TOKEN", "\"${getSecret("ML_ACCESS_TOKEN")}\"")
        buildConfigField("String", "ML_CLIENT_ID", "\"${getSecret("ML_CLIENT_ID")}\"")
    }

    signingConfigs {
        getByName("debug") {
            val customStorePath = getSecret("SIGNING_STORE_FILE")
            val resolvedStoreFile = if (customStorePath.isNotBlank()) {
                file(customStorePath)
            } else {
                file("signing/rastreamento-debug.jks")
            }
            if (resolvedStoreFile.exists()) {
                storeFile = resolvedStoreFile
                storePassword = getSecret("SIGNING_STORE_PASSWORD").ifBlank { "rastreamento_debug" }
                keyAlias = getSecret("SIGNING_KEY_ALIAS").ifBlank { "rastreamento" }
                keyPassword = getSecret("SIGNING_KEY_PASSWORD").ifBlank { "rastreamento_debug" }
            }
        }
    }

    buildTypes {
        getByName("debug") {
            signingConfig = signingConfigs.getByName("debug")
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.10.01")
    implementation(composeBom)
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.navigation:navigation-compose:2.8.3")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.6")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.6")

    // Room 2.6.1
    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    ksp("androidx.room:room-compiler:2.6.1")

    // Coroutines 1.9.0
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")

    // Networking & Parsing
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("org.jsoup:jsoup:1.18.1")
    implementation("com.google.code.gson:gson:2.11.0")

    // Tests
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.9.0")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.test:core-ktx:1.6.1")
    androidTestImplementation("androidx.test:runner:1.6.2")
    androidTestImplementation("androidx.room:room-testing:2.6.1")
    androidTestImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.9.0")
}
