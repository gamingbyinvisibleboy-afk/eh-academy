plugins { id("eh.android.library") }
android { namespace = "com.ethicalhacking.core.registry" }
dependencies {
    implementation(project(":core:core-navigation"))
    implementation(libs.androidx.core.ktx)
}
