plugins {
    id("eh.android.library")
    id("eh.android.hilt")
}
android { namespace = "com.ethicalhacking.core.auth" }
dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.datastore)
    implementation(libs.coroutines.android)
    implementation(libs.okhttp)
    implementation(libs.gson)
}
