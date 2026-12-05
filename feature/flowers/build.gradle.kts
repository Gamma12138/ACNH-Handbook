plugins {
    id("acnh.android.library.compose")
}

android {
    namespace = "com.devil.acnhandbook.feature.flowers"
}

dependencies {
    implementation(project(":core:designsystem"))
}
