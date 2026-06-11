plugins {
    alias(libs.plugins.convention.kotlinMultiplatform)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.shared.core.loggerApi)
            api(projects.shared.observabilityApi)
            api(projects.shared.observabilitySpi)
        }
    }
}

android {
    namespace = "com.example.umbrellatemplate.core.observability.impl"
}
