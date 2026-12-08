group = "com.farevoya"
version = "0.0.1-SNAPSHOT"

repositories {
    mavenCentral()
}

val serviceProjects = subprojects.filter { it.buildFile.exists() }

tasks.register("buildAll") {
    group = "build"
    description = "Builds every backend service in the monorepo."
    dependsOn(serviceProjects.map { "${it.path}:build" })
}

tasks.register("testAll") {
    group = "verification"
    description = "Runs tests for every backend service in the monorepo."
    dependsOn(serviceProjects.map { "${it.path}:test" })
}

tasks.register("cleanAll") {
    group = "build"
    description = "Cleans every backend service in the monorepo."
    dependsOn(serviceProjects.map { "${it.path}:clean" })
}

tasks.register("build") {
    group = "build"
    description = "Builds all backend services."
    dependsOn("buildAll")
}

tasks.register("test") {
    group = "verification"
    description = "Tests all backend services."
    dependsOn("testAll")
}

tasks.register("clean") {
    group = "build"
    description = "Cleans all backend services."
    dependsOn("cleanAll")
}
