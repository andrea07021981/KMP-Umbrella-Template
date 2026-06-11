plugins {
    alias(libs.plugins.convention.kotlinMultiplatform)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.shared.observabilityApi)
        }
    }
}

android {
    namespace = "com.example.umbrellatemplate.core.observability.test"
}
