package com.devil.acnhandbook.buildlogic

import com.android.build.api.dsl.CommonExtension
import org.gradle.api.Project

internal const val COMPILE_SDK = 37
internal const val COMPILE_SDK_MINOR = 2
internal const val MIN_SDK = 26
internal const val TARGET_SDK = 37

internal fun Project.configureCompileSdk(extension: CommonExtension) {
    extension.compileSdk = COMPILE_SDK
    extension.compileSdkMinor = COMPILE_SDK_MINOR
}
