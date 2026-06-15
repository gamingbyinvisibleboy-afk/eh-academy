plugins {
    id("eh.android.library")
    id("eh.android.compose")
}
android { namespace = "com.ethicalhacking.feature.quiz" }
dependencies {
    implementation(libs.navigation.compose)
    implementation(project(":core:core-ui"))
    implementation(project(":core:core-navigation"))
    implementation(project(":core:core-database"))
    implementation(project(":core:core-gamification"))
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.viewmodel)
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.material3)
    implementation(libs.compose.foundation)
    implementation(libs.compose.animation)
    implementation(libs.gson)
}
