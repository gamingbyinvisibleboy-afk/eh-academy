plugins {
    id("eh.android.application")
    id("eh.android.compose")
    id("eh.android.hilt")
    id("com.google.gms.google-services")
    id("com.google.firebase.crashlytics")
    id("com.google.firebase.firebase-perf")
}

android {
    namespace = "com.ethicalhacking.app"

    defaultConfig {
        applicationId = "com.ethicalhacking.app"
        versionCode = 2
        versionName = "2.0.0"
        // Expose config values to Kotlin via BuildConfig
        buildConfigField("String",  "API_BASE_URL",    "\"https://api.ehacademy.app/v1/\"")
        buildConfigField("String",  "REMOTE_CONFIG_URL","\"https://config.ehacademy.app/\"")
        buildConfigField("Boolean", "ENABLE_LOGGING",  "false")
        buildConfigField("Boolean", "ENABLE_ANALYTICS","true")
    }

    buildFeatures {
        buildConfig = true
    }

    buildTypes {
        debug {
            isDebuggable = true
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
            buildConfigField("String",  "API_BASE_URL",    "\"http://10.0.2.2:3000/v1/\"")
            buildConfigField("String",  "REMOTE_CONFIG_URL","\"http://10.0.2.2:3001/\"")
            buildConfigField("Boolean", "ENABLE_LOGGING",  "true")
            buildConfigField("Boolean", "ENABLE_ANALYTICS","false")
            // Disable Firebase services in debug — placeholder google-services.json has no real API key
            manifestPlaceholders["firebasePerfDeactivated"] = "true"
            manifestPlaceholders["firebaseAnalyticsEnabled"] = "false"
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            manifestPlaceholders["firebasePerfDeactivated"] = "false"
            manifestPlaceholders["firebaseAnalyticsEnabled"] = "true"
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }

    // Bundle languages — only ship en; add more as translations land
    bundle {
        language { enableSplit = true }
        density  { enableSplit = true }
        abi      { enableSplit = true }
    }
}

dependencies {
    // ── Core infrastructure ──────────────────────────────────────────────
    implementation(project(":core:core-ui"))
    implementation(project(":core:core-navigation"))
    implementation(project(":core:core-common"))
    implementation(project(":core:core-database"))
    implementation(project(":core:core-gamification"))
    implementation(project(":core:core-billing"))
    implementation(project(":core:core-registry"))
    implementation(project(":core:core-analytics"))
    implementation(project(":core:core-datastore"))
    implementation(project(":core:core-work"))
    implementation(project(":core:core-network"))
    implementation(project(":core:core-remote-config"))
    implementation(project(":core:core-auth"))

    // ── Course features ──────────────────────────────────────────────────
    implementation(project(":feature:feature-home"))
    implementation(project(":feature:feature-pentest"))
    implementation(project(":feature:feature-recon"))
    implementation(project(":feature:feature-network"))
    implementation(project(":feature:feature-webapp"))
    implementation(project(":feature:feature-wireless"))
    implementation(project(":feature:feature-redteam"))
    implementation(project(":feature:feature-forensics"))
    implementation(project(":feature:feature-malware"))
    implementation(project(":feature:feature-crypto"))
    implementation(project(":feature:feature-social"))

    // ── Terminal & Lab infrastructure ────────────────────────────────────
    implementation(project(":core:core-terminal"))
    implementation(project(":core:core-lab"))
    implementation(project(":feature:feature-terminal"))
    implementation(project(":feature:feature-lesson"))
    implementation(project(":feature:feature-labs"))
    implementation(project(":feature:feature-debug-lab"))

    // ── Platform features ────────────────────────────────────────────────
    implementation(project(":feature:feature-quiz"))
    implementation(project(":feature:feature-profile"))
    implementation(project(":feature:feature-leaderboard"))
    implementation(project(":feature:feature-search"))
    implementation(project(":feature:feature-notes"))
    implementation(project(":feature:feature-bookmarks"))
    implementation(project(":feature:feature-certificates"))
    implementation(project(":feature:feature-settings"))

    // ── Duolingo-style engagement ─────────────────────────────────────────
    implementation(project(":feature:feature-path"))
    implementation(project(":feature:feature-drill"))
    implementation(project(":feature:feature-missions"))
    implementation(project(":feature:feature-onboarding"))
    implementation(project(":feature:feature-review"))
    implementation(project(":feature:feature-achievements"))
    implementation(project(":feature:feature-shop"))
    implementation(project(":feature:feature-stats"))
    implementation(project(":feature:feature-challenges"))
    implementation(project(":feature:feature-legal"))

    // ── AndroidX ─────────────────────────────────────────────────────────
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.splashscreen)
    implementation(libs.work.runtime)

    // ── Compose ──────────────────────────────────────────────────────────
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.ui.graphics)
    implementation(libs.compose.material3)
    implementation(libs.compose.icons.extended)
    implementation(libs.navigation.compose)
    implementation(libs.hilt.navigation.compose)

    // ── Firebase ─────────────────────────────────────────────────────────────
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.crashlytics)
    implementation(libs.firebase.analytics)
    implementation(libs.firebase.perf)
    implementation(libs.firebase.messaging)
}
