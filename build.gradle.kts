plugins {
    java
}

group = "dev.armorhide"
version = providers.gradleProperty("pluginVersion").get()

val paperVersion = providers.gradleProperty("paperVersion").get()
val packetEventsVersion = providers.gradleProperty("packetEventsVersion").get()

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
    maven("https://repo.codemc.io/repository/maven-releases/")
}

dependencies {
    compileOnly("io.papermc.paper:paper-api:$paperVersion")
    compileOnly("com.github.retrooper:packetevents-spigot:$packetEventsVersion")
}

tasks {
    withType<JavaCompile> {
        options.encoding = "UTF-8"
        options.release.set(25)
    }
    processResources {
        val props = mapOf("version" to project.version)
        inputs.properties(props)
        filesMatching("plugin.yml") { expand(props) }
    }
    jar {
        archiveBaseName.set("ArmorHide")
    }
}
