import org.jetbrains.kotlin.gradle.dsl.KotlinJvmProjectExtension

plugins {
    kotlin("jvm") version "2.4.21" apply false
}

subprojects {
    apply(plugin = "org.jetbrains.kotlin.jvm")
    configure<KotlinJvmProjectExtension> { jvmToolchain(25) }

    dependencies {
        "testImplementation"(kotlin("test"))
        "testRuntimeOnly"("org.junit.platform:junit-platform-launcher")
    }
    tasks.withType<Test> { useJUnitPlatform() }

    if (name.startsWith("day")) {
        apply(plugin = "application")
        dependencies { "implementation"(project(":common")) }
        configure<JavaApplication> { mainClass.set("MainKt") }
        // Run in the day directory so input files resolve
        tasks.named<JavaExec>("run") { workingDir = projectDir }
    }
}
