plugins {
    id("eh.android.library")
}

android { namespace = "com.ethicalhacking.core.lab" }

dependencies {
    implementation(project(":core:core-terminal"))
    implementation(libs.coroutines.android)
}
