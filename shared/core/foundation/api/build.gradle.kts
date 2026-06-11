plugins {
    alias(libs.plugins.convention.kotlinMultiplatform)
}

android {
    namespace = "com.example.umbrellatemplate.core.foundation.api"
    buildFeatures {
        buildConfig = true
    }
}
