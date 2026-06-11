package com.example.umbrellatemplate

import com.android.build.api.dsl.LibraryExtension
import dev.zacsweers.metro.gradle.MetroPluginExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

class KotlinMultiplatformConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        with(pluginManager) {
            apply(libs.findPlugin("kotlinMultiplatform").get().get().pluginId)
            apply(libs.findPlugin("androidLibrary").get().get().pluginId)
            apply(libs.findPlugin("kotlin-serialization").get().get().pluginId)
            apply(libsExt.plugins.metro.get().pluginId)
        }

        // Metro — aggregation (@ContributesBinding / @ContributesTo) across modules
        extensions.configure<MetroPluginExtension> {
            enableTopLevelFunctionInjection.set(false)
            generateContributionHints.set(true)
            generateContributionHintsInFir.set(true)
        }

        extensions.configure<KotlinMultiplatformExtension> {
            configureKotlinMultiplatform(this)
        }

        extensions.configure<LibraryExtension>(::configureKotlinAndroid)

    }
}
