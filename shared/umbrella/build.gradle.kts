plugins {
    alias(libs.plugins.convention.kotlinMultiplatform)
    alias(libs.plugins.skie)
}

val kotlinVersion = libs.versions.kotlin.get()
val skieExplicitlyEnabled =
    findProperty("umbrella.skie.enabled")?.toString()?.toBoolean() == true
// SKIE 0.10.12 supports Kotlin up to 2.3.21 — not 2.4.0-RC (required for Firebase SwiftPM).
val skieCompatibleWithKotlin =
    !kotlinVersion.contains("RC", ignoreCase = true) &&
        !kotlinVersion.contains("Beta", ignoreCase = true) &&
        !kotlinVersion.contains("alpha", ignoreCase = true)

skie {
    isEnabled = skieExplicitlyEnabled && skieCompatibleWithKotlin
}

kotlin {

    listOf(iosArm64(), iosSimulatorArm64()).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "SharedUmbrella"
            isStatic = true
            binaryOption("bundleId", "com.example.umbrellatemplate.sharedumbrella")
            export(projects.shared.core.domainApi)
            export(projects.shared.core.loggerApi)
            export(projects.shared.observabilityApi)
            export(projects.shared.di)
        }
    }

    sourceSets {
        commonMain.dependencies {
            api(projects.shared.core.domainApi)
            api(projects.shared.core.foundationApi)
            api(projects.shared.core.loggerApi)
            api(projects.shared.observabilityApi)
            api(projects.shared.observabilitySpi)
            api(projects.shared.di)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }
}

android {
    namespace = "com.example.umbrellatemplate.shared.umbrella"
    compileSdk = libs.versions.android.compileSdk.get().toInt()
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    defaultConfig {
        minSdk = libs.versions.android.minSdk.get().toInt()
    }
}
