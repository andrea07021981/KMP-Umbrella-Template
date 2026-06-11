import org.gradle.api.artifacts.ProjectDependency
import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

kotlin {
    jvmToolchain(17)

    js {
        browser()
        binaries.executable()
    }

    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        browser()
        binaries.executable()
        compilerOptions {
            freeCompilerArgs.add("-Xwasm-kclass-fqn")
        }
    }

    sourceSets {
        val webMain by creating {
            dependsOn(commonMain.get())
            dependencies {
                implementation(projects.sharedUI)
                implementation(projects.shared.di)

                implementation(libs.compose.runtime)
                implementation(libs.compose.ui)
            }
        }

        jsMain {
            dependsOn(webMain)
        }

        wasmJsMain {
            dependsOn(webMain)
        }
    }
}

configurations.all {
    withDependencies {
        val hasUmbrella = any { dependency ->
            dependency is ProjectDependency &&
                dependency.toString().contains(":shared:umbrella")
        }
        if (hasUmbrella) {
            throw GradleException(
                "\n\n[ARCHITECTURE ERROR] Direct dependency on ':shared:umbrella' is forbidden in :webApp.\n" +
                    "Reason: Umbrella is the iOS binary/export layer.\n" +
                    "Solution: Use implementation(projects.shared.di) and projects.sharedUI.\n",
            )
        }
    }
}
