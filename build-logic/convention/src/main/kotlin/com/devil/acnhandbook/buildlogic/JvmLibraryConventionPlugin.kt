package com.devil.acnhandbook.buildlogic

import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.kotlin.dsl.getByType

class JvmLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("org.jetbrains.kotlin.jvm")

            val libs = extensions.getByType<VersionCatalogsExtension>().named("libs")
            dependencies.add("testImplementation", libs.findLibrary("junit").get())
            dependencies.add("testImplementation", libs.findLibrary("kotlin-test").get())
            dependencies.add("testImplementation", libs.findLibrary("kotlinx-coroutines-test").get())
        }
    }
}
