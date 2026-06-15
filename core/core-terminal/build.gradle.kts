plugins {
    id("eh.android.library")
    id("eh.android.hilt")
}

android { namespace = "com.ethicalhacking.core.terminal" }

dependencies {
    api(libs.jsch)
    implementation(libs.androidx.datastore)
    implementation(libs.gson)
    implementation(libs.coroutines.android)
    implementation(libs.androidx.core.ktx)
}
