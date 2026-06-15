plugins {
    id("eh.android.library")
    id("eh.android.compose")
}

android {
    namespace = "com.ethicalhacking.core.ui"
}

dependencies {
    implementation(project(":core:core-gamification"))
    implementation(libs.androidx.core.ktx)
    // WebView for HTML lesson rendering
    implementation("androidx.webkit:webkit:1.12.1")
    api(platform(libs.compose.bom))
    api(libs.compose.ui)
    api(libs.compose.ui.graphics)
    api(libs.compose.material3)
    api(libs.compose.foundation)
    api(libs.compose.animation)
    api(libs.compose.icons.extended)
}
