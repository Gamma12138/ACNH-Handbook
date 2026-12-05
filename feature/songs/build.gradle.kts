plugins {
    id("acnh.android.library.compose")
}

android {
    namespace = "com.devil.acnhandbook.feature.songs"
}

dependencies {
    implementation(project(":core:designsystem"))
}
