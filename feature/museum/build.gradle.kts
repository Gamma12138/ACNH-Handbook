plugins {
    id("acnh.android.library.compose")
}

android {
    namespace = "com.devil.acnhandbook.feature.museum"
}

dependencies {
    implementation(project(":core:designsystem"))
}
