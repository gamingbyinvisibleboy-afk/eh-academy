plugins {
    id("eh.android.library")
    id("eh.android.compose")
    alias(libs.plugins.roborazzi)
}
android {
    namespace = "com.ethicalhacking.feature.certificates"
    defaultConfig { consumerProguardFiles("consumer-rules.pro") }
    testOptions { unitTests { isIncludeAndroidResources = true } }
}
dependencies {
    implementation(libs.navigation.compose)
    implementation(project(":core:core-ui"))
    implementation(project(":core:core-common"))
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.viewmodel)
    implementation(libs.androidx.browser)
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.material3)
    implementation(libs.compose.foundation)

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
