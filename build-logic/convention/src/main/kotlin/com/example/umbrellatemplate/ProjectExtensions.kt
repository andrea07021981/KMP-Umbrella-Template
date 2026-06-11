package com.example.umbrellatemplate

import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalog
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.accessors.dm.LibrariesForLibs

import org.gradle.kotlin.dsl.getByType


@Deprecated("Use libsExt instead, which is the generated accessor for the version catalog. " +
        "This is more type safe and doesn't require a lookup by name.")
val Project.libs
    get(): VersionCatalog = extensions.getByType<VersionCatalogsExtension>().named("libs")

val Project.libsExt
    get(): LibrariesForLibs = extensions.getByType<LibrariesForLibs>()