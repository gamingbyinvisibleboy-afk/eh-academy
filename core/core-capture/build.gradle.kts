plugins {
    id("eh.android.library")
    id("eh.android.compose")
}

android {
    namespace = "com.ethicalhacking.core.capture"
}

// This module is test-support only: it holds the shared LayoutCapture util used
// by every feature module's Compose layout-capture test. Feature modules pull it
// in via testImplementation. It deliberately exposes compose-ui-test + Roborazzi
// as api so consumers don't re-declare them.
dependencies {
    implementation(project(":core:core-ui")) // StableIdKey
    api(platform(libs.compose.bom))
    api(libs.compose.ui.test)
    api(libs.roborazzi)
    api(libs.roborazzi.compose)
}
