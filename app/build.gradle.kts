import java.io.StringReader
import java.util.Properties

plugins {
    id("acnh.android.application")
    id("acnh.android.hilt")
}

val localProps = Properties().apply {
    val content = providers.fileContents(rootProject.layout.projectDirectory.file("local.properties")).asText.orNull
    if (!content.isNullOrBlank()) {
        load(StringReader(content))
    }
}

fun signingProp(propKey: String, envKey: String): String? =
    providers.gradleProperty(propKey).orNull?.takeIf { it.isNotBlank() }
        ?: providers.environmentVariable(envKey).orNull?.takeIf { it.isNotBlank() }
        ?: localProps.getProperty(propKey)?.takeIf { it.isNotBlank() }

val releaseStoreFilePath = signingProp("acnh.release.storeFile", "ACNH_RELEASE_STORE_FILE")
val releaseStorePassword = signingProp("acnh.release.storePassword", "ACNH_RELEASE_STORE_PASSWORD")
val releaseKeyAlias = signingProp("acnh.release.keyAlias", "ACNH_RELEASE_KEY_ALIAS")
val releaseKeyPassword = signingProp("acnh.release.keyPassword", "ACNH_RELEASE_KEY_PASSWORD")
val hasReleaseSigning =
    releaseStoreFilePath != null &&
        releaseStorePassword != null &&
        releaseKeyAlias != null &&
        releaseKeyPassword != null

android {
    namespace = "com.devil.acnhandbook"

    defaultConfig {
        applicationId = "com.devil.acnhandbook"
        versionCode = 1
        versionName = "0.1.0"
    }

    val isolatedTests = gradle.startParameter.taskNames.any {
        it.substringAfterLast(':').startsWith("connected", ignoreCase = true)
    } || providers.gradleProperty("acnh.e2e").orNull == "true"

    bundle {
        language {
            enableSplit = false
        }
    }

    if (hasReleaseSigning) {
        signingConfigs {
            create("release") {
                storeFile = file(releaseStoreFilePath!!)
                storePassword = releaseStorePassword
                keyAlias = releaseKeyAlias
                keyPassword = releaseKeyPassword
            }
        }
    }

    buildTypes {
        debug {
            if (isolatedTests) applicationIdSuffix = ".e2e"
        }
        release {
            if (hasReleaseSigning) {
                signingConfig = signingConfigs.getByName("release")
            }
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }
}

dependencies {
    implementation(project(":core:model"))
    implementation(project(":core:domain"))
    implementation(project(":core:data"))
    implementation(project(":core:designsystem"))
    implementation(project(":feature:flowers"))
    implementation(project(":feature:museum"))
    implementation(project(":feature:islanders"))
    implementation(project(":feature:songs"))
    implementation(project(":feature:cooking"))

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.core)
    implementation(libs.androidx.compose.material3.adaptive.navigation.suite)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.glance.appwidget)
    implementation(libs.androidx.glance.material3)
    implementation(libs.hilt.navigation.compose)
    implementation(libs.coil.compose)

    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    testImplementation(libs.junit)
    testImplementation(libs.kotlin.test)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.androidx.datastore.preferences)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.datastore.preferences)
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.runner)
}
