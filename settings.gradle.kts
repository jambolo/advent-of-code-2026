rootProject.name = "advent-of-code-2026"

dependencyResolutionManagement {
    repositories { mavenCentral() }
}

include("common")
// Every dayNN directory is a subproject
rootDir.listFiles { f -> f.isDirectory && f.name.matches(Regex("day\\d{2}")) }
    ?.sorted()
    ?.forEach { include(it.name) }
