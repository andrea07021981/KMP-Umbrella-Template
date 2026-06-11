rootProject.name = "UmbrellaTemplate"
enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

includeBuild("build-logic")

pluginManagement {
    repositories {
        google {
            mavenContent {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode = RepositoriesMode.PREFER_SETTINGS
    repositories {
        google {
            mavenContent {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        // Required by Kotlin Wasm for Binaryen (GitHub uses version_XXX in paths)
        ivy {
            name = "Binaryen"
            url = uri("https://github.com/WebAssembly/binaryen/releases/download")
            content {
                includeGroup("com.github.webassembly")
            }
            patternLayout {
                artifact("version_[revision]/[artifact]-version_[revision]-[classifier].[ext]")
            }
            metadataSources {
                artifact()
            }
        }
        // Required by Kotlin JS for Node.js
        ivy {
            name = "Node.js"
            url = uri("https://nodejs.org/dist")
            content {
                includeGroup("org.nodejs")
            }
            patternLayout {
                artifact("v[revision]/[artifact]-v[revision]-[classifier].[ext]")
            }
            metadataSources {
                artifact()
            }
        }
        // Required by Kotlin JS for Yarn
        ivy {
            name = "Yarn"
            url = uri("https://github.com/yarnpkg/yarn/releases/download")
            content {
                includeGroup("com.yarnpkg")
            }
            patternLayout {
                artifact("v[revision]/[artifact]-v[revision].[ext]")
            }
            metadataSources {
                artifact()
            }
        }
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

/**
 * You should not put a build.gradle.kts in the root of the shared/ directory.
 * If you do, Gradle will try to compile shared/ as its own module,
 * which conflicts with your submodules. It should remain just a regular, empty folder that holds your modules.
 *
 * To tell Gradle that the modules live inside this folder,
 * you handle it in your Root settings.gradle.kts (at the very top of your project):
 */
include(":sharedUI")
include(":androidApp")
include(":desktopApp")
include(":webApp")
include(":shared:di")
include(":shared:umbrella")
include(":platform-observability-firebase")
include(":platform-observability-noop")

includeModules(
    baseName = "shared:core:domain",
    basePath = "shared/core/domain",
)

includeModules(
    baseName = "shared:core:foundation",
    basePath = "shared/core/foundation",
)

includeModules(
    baseName = "shared:core:logger",
    basePath = "shared/core/logger",
    impl = true
)

includeModules(
    baseName = "shared:observability",
    basePath = "shared/observability",
    impl = true,
    spi = true,
    tests = true
)

fun createSubmoduleIfNotExist(
    modulePath: File
) {
    val file = File(modulePath, "build.gradle.kts")
    if (!file.exists() || !modulePath.exists()) {
        modulePath.mkdirs()
        file.writeText(
            """
            plugins {
                alias(libs.plugins.convention.kotlinMultiplatform)
            }
        """.trimIndent()
        )
        listOf("commonMain", "androidMain", "iosMain").forEach { sourceSet ->
            File(modulePath, "src/$sourceSet/kotlin").mkdirs()
        }
    }
}

fun includeSubModules(
    baseName: String,
    basePath: String,
    name: String,
    enabled: Boolean
) {
    if (enabled) {
        val modulePath = File("$basePath/$name")
        createSubmoduleIfNotExist(modulePath)
        include("$baseName-$name")
        project(":$baseName-$name").projectDir = modulePath
    }
}

fun includeModules(
    baseName: String,
    basePath: String,
    impl: Boolean = false,
    spi: Boolean = false,
    ui: Boolean = false,
    tests: Boolean = false
) {
    includeSubModules(baseName, basePath, "api", enabled = true)
    includeSubModules(baseName, basePath, "impl", enabled = impl)
    includeSubModules(baseName, basePath, "spi", enabled = spi)
    includeSubModules(baseName, basePath, "ui", enabled = ui)
    includeSubModules(baseName, basePath, "tests", enabled = tests)
}

/**
 * Using include("$baseName:api") we can use projects.shared.core.logger.api
 * Using include("$baseName-api") we can use projects.shared.core.loggerApi
 */
@Deprecated("Use includeModules instead")
fun includeModuleOld(
    baseName: String,
    basePath: String,
    api: Boolean = true,
    spi: Boolean = true,
    impl: Boolean = false,
    ui: Boolean = false,
    tests: Boolean = false
) {
    if (api) {
        include("$baseName:api")
        project(":$baseName:api").projectDir = file("$basePath/api")
    }
    if (spi) {
        include("$baseName:spi")
        project(":$baseName:spi").projectDir = file("$basePath/spi")
    }
    if (impl) {
        include("$baseName:impl")
        project(":$baseName:impl").projectDir = file("$basePath/impl")
    }
    if (ui) {
        include("$baseName:ui")
        project(":$baseName:ui").projectDir = file("$basePath/ui")
    }
    if (tests) {
        include("$baseName:tests")
        project(":$baseName:tests").projectDir = file("$basePath/tests")
    }
}