plugins {
    id("acnh.android.library.compose")
}

android {
    namespace = "com.devil.acnhandbook.feature.cooking"
}

dependencies {
    implementation(project(":core:designsystem"))
}
