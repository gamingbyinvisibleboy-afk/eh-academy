plugins {
    id("eh.android.library")
    id("eh.android.compose")
    id("eh.android.hilt")
    alias(libs.plugins.roborazzi)
}

android {
    namespace = "com.ethicalhacking.feature.lesson"

    testOptions {
        unitTests {
            isIncludeAndroidResources = true
        }
    }
}

dependencies {
    implementation(project(":core:core-common"))
    implementation(project(":core:core-terminal"))
    implementation(project(":core:core-lab"))
    implementation(project(":core:core-ui"))
    implementation(project(":core:core-navigation"))
    implementation(project(":core:core-gamification")) // award XP/streak on lesson finish
    implementation(project(":feature:feature-terminal"))

    implementation(libs.gson) // declarative lesson JSON → engine model (lessons-as-data)
    implementation(libs.androidx.lifecycle.viewmodel)
    implementation(libs.navigation.compose)
    implementation(libs.hilt.navigation.compose)

    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.material3)
    implementation(libs.compose.foundation)
    implementation(libs.compose.icons.extended)

    debugImplementation(libs.compose.ui.tooling)

    testImplementation(project(":core:core-capture"))
    testImplementation(libs.junit)
    testImplementation(libs.roborazzi)
    testImplementation(libs.roborazzi.compose)
    testImplementation(libs.robolectric)
    testImplementation(platform(libs.compose.bom))
    testImplementation(libs.compose.ui.test)
    testImplementation(libs.compose.ui.tooling)
    debugImplementation(libs.compose.ui.test.manifest)
}

// Portal layout capture → real Compose PNGs + bounds under build/portal-capture.
tasks.withType<Test>().configureEach {
    systemProperty(
        "portal.capture.dir",
        layout.buildDirectory.dir("portal-capture").get().asFile.absolutePath,
    )
}
