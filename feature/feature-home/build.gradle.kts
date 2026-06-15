plugins {
    id("eh.android.library")
    id("eh.android.compose")
    id("eh.android.hilt")
    alias(libs.plugins.roborazzi)
}

android {
    namespace = "com.ethicalhacking.feature.home"

    testOptions {
        unitTests {
            isIncludeAndroidResources = true
        }
    }
}

// Portal layout capture writes real Compose PNGs + bounds here (under build/,
// collected by scripts/build_portal.sh). Absolute path so Roborazzi's relative
// resolution doesn't scatter files into the source tree.
tasks.withType<Test>().configureEach {
    systemProperty(
        "portal.capture.dir",
        layout.buildDirectory.dir("portal-capture").get().asFile.absolutePath,
    )
}

dependencies {
    implementation(project(":core:core-ui"))
    implementation(project(":core:core-navigation"))
    implementation(project(":core:core-common"))
    implementation(project(":core:core-datastore"))
    implementation(project(":core:core-registry"))
    implementation(project(":core:core-gamification"))
    implementation(project(":core:core-billing"))

    implementation(project(":core:core-terminal"))
    implementation(project(":feature:feature-terminal"))

    implementation(libs.hilt.navigation.compose)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.viewmodel)
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.material3)
    implementation(libs.compose.foundation)
    implementation(libs.compose.icons.extended)

    // Compose layout-capture (real Compose render → PNG + bounds for the portal)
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
