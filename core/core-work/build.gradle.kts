plugins {
    id("eh.android.library")
    id("eh.android.hilt")
}
android { namespace = "com.ethicalhacking.core.work" }
dependencies {
    implementation(project(":core:core-gamification"))
    implementation(project(":core:core-datastore"))
    implementation(libs.androidx.core.ktx)
    implementation(libs.work.runtime)
    implementation(libs.coroutines.android)
}
