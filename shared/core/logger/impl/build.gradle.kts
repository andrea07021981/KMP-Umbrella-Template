plugins {
    alias(libs.plugins.convention.kotlinMultiplatform)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.shared.core.loggerApi)
            implementation(projects.shared.core.foundationApi)
            implementation(libs.log.kermit)
        }
    }
}

android {
    namespace = "com.example.umbrellatemplate.core.logger.impl"
}
