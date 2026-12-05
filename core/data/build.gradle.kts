plugins {
    id("acnh.android.library")
    id("org.jetbrains.kotlin.plugin.serialization")
}

android {
    namespace = "com.devil.acnhandbook.data"
}

dependencies {
    api(project(":core:model"))
    implementation(project(":core:domain"))
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.androidx.datastore.preferences)
}
