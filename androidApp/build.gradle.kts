import org.gradle.api.artifacts.ProjectDependency
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.kotlinAndroid)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.google.services)
    // Injects Crashlytics build ID; must be applied after android + google-services.
    alias(libs.plugins.firebase.crashlytics)
    alias(libs.plugins.firebase.performance)
}

kotlin {
    jvmToolchain(17)
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

android {
    namespace = "com.example.umbrellatemplate"
    compileSdk = libs.versions.android.compileSdk.get().toInt()

    defaultConfig {
        applicationId = "com.example.umbrellatemplate"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = 1
        versionName = "1.0"
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
    buildTypes {
        getByName("release") {
            isMinifyEnabled = false
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
        isCoreLibraryDesugaringEnabled = true
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(projects.sharedUI)
    implementation(projects.shared.di)

    implementation(libs.androidx.activity.compose)
    implementation(libs.compose.uiToolingPreview)
    debugImplementation(libs.compose.uiTooling)

    implementation(project.dependencies.platform(libs.firebase.bom))
    implementation(libs.firebase.analytics)
    implementation(libs.firebase.crashlytics)
    implementation(libs.firebase.config)
    implementation(libs.firebase.perf)

    coreLibraryDesugaring(libs.android.desugarJdkLibs)
}

configurations.all {
    withDependencies {
        val hasUmbrella = any { dependency ->
            dependency is ProjectDependency &&
                dependency.toString().contains(":shared:umbrella")
        }
        if (hasUmbrella) {
            throw GradleException(
                "\n\n[ARCHITECTURE ERROR] Direct dependency on ':shared:umbrella' is forbidden in :androidApp.\n" +
                    "Reason: Umbrella is the iOS binary/export layer and widens the Android compile graph.\n" +
                    "Solution: Use implementation(projects.shared.di) and projects.sharedUI.\n",
            )
        }
    }
}
