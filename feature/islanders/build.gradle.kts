plugins {
    id("acnh.android.library.compose")
}

android {
    namespace = "com.devil.acnhandbook.feature.islanders"
}

dependencies {
    implementation(project(":core:designsystem"))
}
