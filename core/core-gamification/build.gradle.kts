plugins {
    id("eh.android.library")
    id("eh.android.hilt")
}
android { namespace = "com.ethicalhacking.core.gamification" }
dependencies {
    implementation(project(":core:core-database"))
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.datastore)
    implementation(libs.coroutines.android)
}
