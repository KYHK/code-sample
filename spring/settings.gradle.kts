pluginManagement {
    val kotlinVersion = "1.9.0"
    val springBootVersion = "3.2.1"
    val springDependencyManagementVersion = "1.1.0"

    resolutionStrategy {
        eachPlugin {
            when (requested.id.id) {
                "org.jetbrains.kotlin.jvm" -> useVersion(kotlinVersion)
                "org.jetbrains.kotlin.plugin.spring" -> useVersion(kotlinVersion)
                "org.jetbrains.kotlin.plugin.jpa" -> useVersion(kotlinVersion)
                "org.springframework.boot" -> useVersion(springBootVersion)
                "io.spring.dependency-management" -> useVersion(springDependencyManagementVersion)
            }
        }
    }
}

rootProject.name = "documents-sample"

include(
    "core:api",
    "application",
    "domain",
    "storage:db-core",
)
