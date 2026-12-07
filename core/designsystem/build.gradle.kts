plugins {
    id("acnh.android.library.compose")
}

android {
    namespace = "com.devil.acnhandbook.designsystem"
}

dependencies {
    api(project(":core:model"))
    api(platform(libs.androidx.compose.bom))
    api(libs.androidx.compose.ui)
    api(libs.androidx.compose.ui.graphics)
    api(libs.androidx.compose.material3)
    api(libs.androidx.compose.material.icons.core)
    api(libs.androidx.compose.material3.adaptive.navigation.suite)
    api(libs.androidx.activity.compose)
    api(libs.miuix.android)
    api(libs.coil.compose)
    debugApi(libs.androidx.compose.ui.tooling)
}
