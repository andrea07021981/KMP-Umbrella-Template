import org.gradle.api.artifacts.ProjectDependency
import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinJvm)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.composeHotReload)
}

kotlin {
    jvmToolchain(17)
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

dependencies {
    implementation(projects.sharedUI)
    implementation(projects.shared.di)

    implementation(compose.desktop.currentOs)
    implementation(libs.kotlinx.coroutinesSwing)
    implementation(libs.compose.uiToolingPreview)
}

compose.desktop {
    application {
        mainClass = "com.example.umbrellatemplate.MainKt"

        nativeDistributions {
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb)
            packageName = "com.example.umbrellatemplate"
            packageVersion = "1.0.0"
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
                "\n\n[ARCHITECTURE ERROR] Direct dependency on ':shared:umbrella' is forbidden in :desktopApp.\n" +
                    "Reason: Umbrella is the iOS binary/export layer.\n" +
                    "Solution: Use implementation(projects.shared.di) and projects.sharedUI.\n",
            )
        }
    }
}
