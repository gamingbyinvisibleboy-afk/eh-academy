plugins { id("eh.android.library") }
android { namespace = "com.ethicalhacking.core.testing" }
dependencies {
    implementation(project(":core:core-gamification"))
    implementation(project(":core:core-database"))
    implementation(project(":core:core-common"))
    implementation(libs.coroutines.test)
    implementation(libs.junit)
    implementation(libs.mockk)
    implementation(libs.truth)
}
