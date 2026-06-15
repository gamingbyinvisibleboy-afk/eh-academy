plugins {
    id("eh.android.library")
    id("eh.android.compose")
}
android { namespace = "com.ethicalhacking.core.billing" }
dependencies {
    implementation(project(":core:core-ui"))
    implementation(libs.billing)
    implementation(libs.androidx.datastore)
    implementation(libs.androidx.core.ktx)
    implementation(libs.coroutines.android)
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.material3)
}
