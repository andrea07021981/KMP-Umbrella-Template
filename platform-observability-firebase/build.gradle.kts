import org.jetbrains.kotlin.gradle.plugin.mpp.KotlinNativeTarget
import org.jetbrains.kotlin.konan.target.HostManager
import org.jetbrains.kotlin.konan.target.KonanTarget

plugins {
    alias(libs.plugins.convention.kotlinMultiplatform)
}

// Kotlin/Native forwards `linkerOpts` to `ld`; `-ios_simulator_version_min` is not accepted there
// (only the clang driver knows it). Use `-platform_version ios-simulator …` with the active SDK.
val iphonesimulatorSdkVersion: String =
    runCatching {
        providers
            .exec {
                commandLine("xcrun", "--sdk", "iphonesimulator", "--show-sdk-version")
            }
            .standardOutput
            .asText
            .get()
            .trim()
    }.getOrElse { "26.0" }

kotlin {
    // SwiftPM + iOS linker flags require macOS/Xcode (Android/Linux CI only compiles androidMain).
    if (HostManager.hostIsMac) {
        swiftPMDependencies {
            iosMinimumDeploymentTarget.set("16.0")
            swiftPackage(
                url = url("https://github.com/firebase/firebase-ios-sdk.git"),
                version = from("12.13.0"),
                products = listOf(
                    product("FirebaseAnalytics"),
                    product("FirebaseCrashlytics"),
                    product("FirebaseRemoteConfig"),
                    product("FirebasePerformance"),
                    product("FirebaseCore"),
                    product("FirebaseInstallations"),
                ),
                importedClangModules = listOf("FirebaseRemoteConfigInternal"),
            )
        }

        targets.withType(KotlinNativeTarget::class.java).configureEach {
            binaries.all {
                linkerOpts("-ObjC")
                val toolchain =
                    System.getenv("TOOLCHAIN_DIR")
                        ?: "/Applications/Xcode.app/Contents/Developer/Toolchains/XcodeDefault.xctoolchain"
                when (compilation.target.konanTarget) {
                    KonanTarget.IOS_ARM64 -> {
                        linkerOpts("-ios_version_min", "16.0")
                        linkerOpts("-L$toolchain/usr/lib/swift/iphoneos")
                        linkerOpts("-lswiftCompatibility56", "-lswiftCompatibilityPacks")
                    }
                    KonanTarget.IOS_SIMULATOR_ARM64, KonanTarget.IOS_X64 -> {
                        linkerOpts(
                            "-platform_version",
                            "ios-simulator",
                            "16.0",
                            iphonesimulatorSdkVersion,
                        )
                        linkerOpts("-L$toolchain/usr/lib/swift/iphonesimulator")
                        linkerOpts("-lswiftCompatibility56", "-lswiftCompatibilityPacks")
                    }
                    else -> Unit
                }
            }
        }
    }

    sourceSets {
        commonMain.dependencies {
            api(projects.shared.observabilityApi)
            api(projects.shared.observabilitySpi)
            api(projects.shared.core.foundationApi)
            implementation(projects.shared.core.loggerApi) // KMPLogger type only; bindings live in shared:di via loggerImpl
        }
        androidMain.dependencies {
            implementation(project.dependencies.platform(libs.firebase.bom))
            implementation(libs.firebase.analytics)
            implementation(libs.firebase.crashlytics)
            implementation(libs.firebase.config)
            implementation(libs.firebase.perf)
        }
        iosMain.dependencies {
            implementation(libs.kotlinx.coroutinesCore)
        }
    }
}

android {
    namespace = "com.example.umbrellatemplate.platform.observability.firebase"
    compileSdk = libs.versions.android.compileSdk.get().toInt()
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    defaultConfig {
        minSdk = libs.versions.android.minSdk.get().toInt()
    }
}
