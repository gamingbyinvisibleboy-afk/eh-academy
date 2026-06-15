plugins {
    id("eh.android.library")
    id("eh.android.compose")
    id("eh.android.hilt")
    alias(libs.plugins.roborazzi)
}

android {
    namespace = "com.ethicalhacking.feature.debuglab"
    testOptions { unitTests { isIncludeAndroidResources = true } }
}

dependencies {
    implementation(libs.navigation.compose)
    implementation(project(":core:core-ui"))
    implementation(project(":core:core-navigation"))
    implementation(project(":core:core-common"))
    implementation(project(":core:core-terminal"))
    implementation(project(":core:core-registry"))
    implementation(project(":feature:feature-lesson"))
    implementation(libs.hilt.navigation.compose)

    // Portal layout capture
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
    systemProperty("portal.capture.dir",
        layout.buildDirectory.dir("portal-capture").get().asFile.absolutePath)
}
