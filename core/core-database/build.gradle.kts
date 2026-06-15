plugins {
    id("eh.android.library")
    id("eh.android.hilt")
    id("eh.android.room")
}
android { namespace = "com.ethicalhacking.core.database" }
dependencies {
    implementation(libs.androidx.core.ktx)
    api(libs.room.runtime)
    api(libs.room.ktx)
    ksp(libs.room.compiler)
    implementation(libs.coroutines.android)
}
