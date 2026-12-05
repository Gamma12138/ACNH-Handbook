plugins {
    `kotlin-dsl`
}

group = "com.devil.acnhandbook.buildlogic"

dependencies {
    compileOnly(libs.android.gradle.plugin)
    compileOnly(libs.kotlin.gradle.plugin)
    compileOnly(libs.compose.gradle.plugin)
    compileOnly(libs.ksp.gradle.plugin)
    compileOnly(libs.hilt.gradle.plugin)
}

gradlePlugin {
    plugins {
        register("androidApplication") {
            id = "acnh.android.application"
            implementationClass = "com.devil.acnhandbook.buildlogic.AndroidApplicationConventionPlugin"
        }
        register("androidLibrary") {
            id = "acnh.android.library"
            implementationClass = "com.devil.acnhandbook.buildlogic.AndroidLibraryConventionPlugin"
        }
        register("androidLibraryCompose") {
            id = "acnh.android.library.compose"
            implementationClass = "com.devil.acnhandbook.buildlogic.AndroidLibraryComposeConventionPlugin"
        }
        register("androidHilt") {
            id = "acnh.android.hilt"
            implementationClass = "com.devil.acnhandbook.buildlogic.AndroidHiltConventionPlugin"
        }
        register("jvmLibrary") {
            id = "acnh.jvm.library"
            implementationClass = "com.devil.acnhandbook.buildlogic.JvmLibraryConventionPlugin"
        }
    }
}
