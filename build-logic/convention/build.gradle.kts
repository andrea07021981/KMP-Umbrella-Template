import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    `kotlin-dsl`
    `java-library`
    `java-gradle-plugin`
}
group = "com.example.umbrellatemplate.buildlogic"

java {
    // Metro Gradle API (compileOnly) 0.13.x requires JVM 21+.
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_21
    }
}

dependencies {
    implementation(files(libs.javaClass.superclass.protectionDomain.codeSource.location))
    compileOnly(libs.plugin.kotlin.gradle)
    compileOnly(libs.plugin.android.gradle)
    compileOnly(libs.plugin.compose.gradle)
    compileOnly(libs.plugin.compose.hotreload)
    compileOnly(libs.plugin.metro.gradle)
}

tasks {
    validatePlugins {
        enableStricterValidation = true
        failOnWarning = true
    }
}

gradlePlugin {
    plugins {
        register("kotlinMultiplatform") {
            id = libs.plugins.convention.kotlinMultiplatform.get().pluginId
            implementationClass = "com.example.umbrellatemplate.KotlinMultiplatformConventionPlugin"
        }
    }
}