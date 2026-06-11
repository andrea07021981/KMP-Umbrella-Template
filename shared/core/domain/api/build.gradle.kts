plugins {
    alias(libs.plugins.convention.kotlinMultiplatform)
}

android {
    namespace = "com.example.umbrellatemplate.core.domain.api"
}

tasks.register("runDomainApiTests") {
    group = "verification"
    description = "Runs all configured API domain test tasks in one command."

    listOf("allTests", "jvmTest", "jsTest", "nativeTest").forEach { taskName ->
        dependsOn(tasks.matching { it.name == taskName })
    }
}
