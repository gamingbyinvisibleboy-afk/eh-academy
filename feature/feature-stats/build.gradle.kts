plugins {
    id("eh.android.library")
    id("eh.android.compose")
    alias(libs.plugins.roborazzi)
}
android {
    namespace = "com.ethicalhacking.feature.stats"
    testOptions { unitTests { isIncludeAndroidResources = true } }
}
dependencies {
    implementation(project(":core:core-ui"))
    implementation(project(":core:core-navigation"))
    implementation(project(":core:core-database"))
    implementation(project(":core:core-gamification"))
    implementation(project(":core:core-analytics"))
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.viewmodel)
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.material3)
    implementation(libs.compose.foundation)
    implementation(libs.compose.animation)
    implementation(libs.compose.icons.extended)

    // Portal layout capture (real Compose render → PNG + bounds)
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

tasks.withType<Test>().configureEach {
    systemProperty(
        "portal.capture.dir",
        layout.buildDirectory.dir("portal-capture").get().asFile.absolutePath,
    )
}
