plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

val tiveoCiVersionCode =
    (System.getenv("TIVEO_VERSION_CODE") ?: System.getenv("VUEO_VERSION_CODE"))
        ?.toIntOrNull()
val tiveoTvCiVersionName =
    (System.getenv("TIVEO_TV_VERSION_NAME") ?: System.getenv("VUEO_TV_VERSION_NAME"))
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
            "https://github.com/$repository/releases/download/tiveo-dev/tv-update.json"
        } else {
            ""
        }
    }
    .getOrElse("")

android {
    namespace = "com.tiveo.tv"
    compileSdk = 36

    defaultConfig {
        buildConfigField("String", "UPDATE_MANIFEST_URL", "\"$virioUpdateManifestUrl\"")
        applicationId = "com.tiveo.tv"
        minSdk = 23
        targetSdk = 36
        versionCode = tiveoCiVersionCode ?: 1
        versionName = tiveoTvCiVersionName ?: "0.1.0"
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
            // TV release APKs are distributed directly, so keep them lean.
            // R8 removes unreachable code while resource shrinking removes
            // resources made unused by minification.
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
    val composeBom = platform("androidx.compose:compose-bom:2026.06.01")

    implementation(project(":shared:core"))
    implementation(project(":shared:collections-ui"))
    implementation(composeBom)
    implementation("androidx.core:core-ktx:1.18.0")
    implementation("androidx.activity:activity-compose:1.13.0")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.tv:tv-material:1.1.0-rc01")
    implementation("androidx.tvprovider:tvprovider:1.1.0")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.media3:media3-datasource:1.11.0")
    implementation("androidx.media3:media3-database:1.11.0")
    implementation("androidx.media3:media3-exoplayer:1.11.0")
    implementation("androidx.media3:media3-exoplayer-hls:1.11.0")
    implementation("androidx.media3:media3-exoplayer-dash:1.11.0")
    implementation("androidx.media3:media3-ui:1.11.0")

}
