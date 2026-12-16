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
    implementation(project(":core:model"))
    implementation(libs.kotlinx.serialization.json)
}

/** Validates the bundled content snapshot; wired into CI and available locally. */
tasks.register<JavaExec>("verifyContent") {
    group = "verification"
    description = "Verifies manifest counts, IDs, images and cross references of the bundled content"
    val assetsDir = rootProject.layout.projectDirectory.dir("core/data/src/main/assets")
    inputs.dir(assetsDir)
    classpath = sourceSets["main"].runtimeClasspath
    mainClass.set("com.devil.acnhandbook.contentsync.MainKt")
    args = listOf(
        "--verify",
        "--assets",
        assetsDir.asFile.absolutePath,
    )
}
