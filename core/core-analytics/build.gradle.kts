plugins {
    id("eh.android.library")
    id("eh.android.hilt")
}
android { namespace = "com.ethicalhacking.core.analytics" }
dependencies {
    implementation(project(":core:core-database"))
    implementation(libs.androidx.core.ktx)
    implementation(libs.coroutines.android)
}
