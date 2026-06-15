plugins {
    id("eh.android.library")
    id("eh.android.hilt")
}
android { namespace = "com.ethicalhacking.core.network" }
dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.coroutines.android)
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging)
    implementation(libs.retrofit)
    implementation(libs.retrofit.gson)
    implementation(libs.gson)
}
