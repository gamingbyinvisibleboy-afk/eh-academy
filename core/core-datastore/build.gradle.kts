plugins {
    id("eh.android.library")
    id("eh.android.hilt")
}
android { namespace = "com.ethicalhacking.core.datastore" }
dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.datastore)
    implementation(libs.coroutines.android)
}
