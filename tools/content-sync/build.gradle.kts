plugins {
    id("acnh.jvm.library")
    id("org.jetbrains.kotlin.plugin.serialization")
    application
}

application {
    mainClass = "com.devil.acnhandbook.contentsync.MainKt"
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions {
        jvmTarget = org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17
    }
}

dependencies {
    implementation(libs.kotlinx.serialization.json)
}
