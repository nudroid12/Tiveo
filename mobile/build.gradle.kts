plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

val tiveoCiVersionCode =
    (System.getenv("TIVEO_VERSION_CODE") ?: System.getenv("VUEO_VERSION_CODE"))
        ?.toIntOrNull()
val tiveoCiVersionName =
    (System.getenv("TIVEO_VERSION_NAME") ?: System.getenv("VUEO_VERSION_NAME"))
        ?.takeIf { it.isNotBlank() }
val tiveoKeystorePath =
    (System.getenv("TIVEO_KEYSTORE_PATH") ?: System.getenv("VUEO_KEYSTORE_PATH"))
        ?.takeIf { it.isNotBlank() }
val tiveoKeystorePassword =
    (System.getenv("TIVEO_KEYSTORE_PASSWORD") ?: System.getenv("VUEO_KEYSTORE_PASSWORD"))
        ?.takeIf { it.isNotBlank() }

val virioUpdateManifestUrl = providers.environmentVariable("GITHUB_REPOSITORY")
    .map { repository ->
        if (repository.matches(Regex("[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+"))) {
            "https://github.com/$repository/releases/download/tiveo-dev/update.json"
        } else {
            ""
        }
    }
    .getOrElse("")

android {
    namespace = "com.tiveo.mobile"
    compileSdk = 36

    defaultConfig {
        buildConfigField("String", "UPDATE_MANIFEST_URL", "\"$virioUpdateManifestUrl\"")
        applicationId = "com.tiveo.mobile"
        minSdk = 23
        targetSdk = 36
        versionCode = tiveoCiVersionCode ?: 23
        versionName = tiveoCiVersionName ?: "0.9.6"
    }

    signingConfigs {
        create("tiveoRelease") {
            if (
                tiveoKeystorePath != null &&
                tiveoKeystorePassword != null
            ) {
                storeFile = file(tiveoKeystorePath)
                storePassword = tiveoKeystorePassword
                keyAlias = "virio"
                keyPassword = tiveoKeystorePassword
            }
        }
    }

    buildTypes {
        getByName("release") {
            if (
                tiveoKeystorePath != null &&
                tiveoKeystorePassword != null
            ) {
                signingConfig =
                    signingConfigs.getByName("tiveoRelease")
            }

            // Release APKs are distributed directly, so keep the package lean.
            // R8 removes unused Compose/icon/dependency code and resource shrinking
            // removes resources that become unreachable after minification.
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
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
}

dependencies {
    implementation(project(":shared:core"))
    implementation(project(":shared:collections-ui"))

    // Compose 1.11.x line, compatible with compileSdk 36.
    val composeBom = platform("androidx.compose:compose-bom:2026.06.01")
    implementation(composeBom)
    androidTestImplementation(composeBom)

    implementation("androidx.core:core-ktx:1.18.0")
    implementation("androidx.activity:activity-compose:1.13.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.10.0")

    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")

    implementation("androidx.media3:media3-exoplayer:1.11.0")
    implementation("androidx.media3:media3-exoplayer-hls:1.11.0")
    implementation("androidx.media3:media3-exoplayer-dash:1.11.0")
    implementation("androidx.media3:media3-ui:1.11.0")

    // Mobile still directly references OkHttp request/client types in its
    // update/compatibility facade. QuickJS, DNS-over-HTTPS and Jsoup are owned
    // by :shared:core and must not be declared a second time here.
    implementation("com.squareup.okhttp3:okhttp:5.4.0")
}
