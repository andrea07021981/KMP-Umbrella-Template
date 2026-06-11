package com.example.umbrellatemplate

import org.gradle.api.Project
import org.gradle.kotlin.dsl.configureEach
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import org.jetbrains.kotlin.gradle.tasks.KotlinNativeCompile

private val explicitModules = setOf(
    "-api",
    "-spi",
    "-ui"
)

@OptIn(org.jetbrains.kotlin.gradle.ExperimentalWasmDsl::class)
internal fun Project.configureKotlinMultiplatform(
    extension: KotlinMultiplatformExtension,
) {
    extension.apply {
        if (explicitModules.any { path.endsWith(it) }) {
            explicitApi()
        }

        jvmToolchain(17)

        androidTarget {
            compilerOptions {
                jvmTarget.set(JvmTarget.JVM_17)
            }
        }

        jvm()

        js {
            browser()
        }

        wasmJs {
            browser()
            compilerOptions {
                freeCompilerArgs.add("-Xwasm-kclass-fqn")
            }
        }

        listOf(iosArm64(), iosSimulatorArm64())

        applyDefaultHierarchyTemplate()

        sourceSets.apply {
            commonMain {
                dependencies {
                    implementation(libs.findLibrary("kotlinx.coroutinesCore").get())
                    implementation(libsExt.metro.runtime.get())
                }
            }
            commonTest {
                dependencies {
                    implementation(libs.findLibrary("kotlin-test").get())
                    implementation(libs.findLibrary("kotlinx-coroutines-test").get())
                }
            }
            androidMain {
                dependencies {
                    implementation(libs.findLibrary("kotlinx.coroutinesAndroid").get())
                }
            }
            jvmMain {
                dependencies {
                    implementation(libs.findLibrary("kotlinx.coroutinesSwing").get())
                }
            }
        }
    }

    // Align Kotlin/Native compile + link with CocoaPods / Firebase (default min is ~14; Firebase
    // static pods target 15+ and the linker must use a matching -ios_version_min).
    val konanOverride =
        "-Xoverride-konan-properties=" +
            "osVersionMin.ios_arm64=16.0;" +
            "osVersionMin.ios_simulator_arm64=16.0"
    tasks.withType(KotlinNativeCompile::class.java).configureEach {
        compilerOptions {
            freeCompilerArgs.add(konanOverride)
        }
    }
}
