plugins {
    alias(libs.plugins.convention.kotlinMultiplatform)
}

kotlin {
    sourceSets {
        val nonMobileMain by creating {
            dependsOn(commonMain.get())
        }

        commonMain.dependencies {
            api(projects.shared.observabilityApi)
            implementation(projects.shared.core.loggerApi)
            // LoggerBindings + DefaultKMPLogger (@Contributes*) — required on graph classpath (noop does not bring this)
            implementation(projects.shared.core.loggerImpl)
        }

        androidMain.dependencies {
            implementation(projects.platformObservabilityFirebase)
            // Default* @ContributesBinding types — required for Metro hint aggregation on the graph
            implementation(projects.shared.observabilityImpl)
        }

        appleMain.dependencies {
            implementation(projects.platformObservabilityFirebase)
            implementation(projects.shared.observabilityImpl)
            implementation(libs.metro.runtime)
        }

        nonMobileMain.dependencies {
            implementation(projects.platformObservabilityNoop)
        }

        jvmMain {
            dependsOn(nonMobileMain)
        }

        jsMain {
            dependsOn(nonMobileMain)
        }

        wasmJsMain {
            dependsOn(nonMobileMain)
        }

        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }

        val nonMobileTest by creating {
            dependsOn(commonTest.get())
        }

        jvmTest {
            dependsOn(nonMobileTest)
        }

        jsTest {
            dependsOn(nonMobileTest)
        }

        wasmJsTest {
            dependsOn(nonMobileTest)
        }
    }
}

android {
    namespace = "com.example.umbrellatemplate.shared.di"
    compileSdk = libs.versions.android.compileSdk.get().toInt()
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    defaultConfig {
        minSdk = libs.versions.android.minSdk.get().toInt()
    }
}
