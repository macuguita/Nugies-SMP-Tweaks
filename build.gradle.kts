import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
	id("net.fabricmc.fabric-loom-remap")
	`maven-publish`
	id("org.jetbrains.kotlin.jvm") version "2.5.0"
}

repositories {
	mavenCentral()
	// Add repositories to retrieve artifacts from in here.
	// You should only use this when depending on other mods because
	// Loom adds the essential maven repositories to download Minecraft and libraries from automatically.
	// See https://docs.gradle.org/current/userguide/declaring_repositories.html
	// for more information about repositories.
	exclusiveContent {
		forRepository {
			maven("https://maven.gegy.dev/releases/")
		}
		filter {
			includeGroup("dev.lambdaurora.lambdynamiclights")
			includeGroup("dev.lambdaurora")
			includeGroup("io.github.queerbric")
		}
	}
	exclusiveContent {
		forRepositories (
			maven("https://maven.macuguita.com/releases/"),
			maven("https://maven.macuguita.com/snapshots/"),
		)
		filter {
			includeGroup("com.macuguita")
			includeGroup("folk.sisby")
			includeGroupAndSubgroups("org.quiltmc")
		}
	}
	exclusiveContent {
		forRepository {
			maven("https://api.modrinth.com/maven/")
		}
		filter {
			includeGroup("maven.modrinth")
		}
	}
	exclusiveContent {
		forRepository {
			maven("https://maven.ladysnake.org/releases/")
		}
		filter {
			includeGroup("io.github.apace100")
			includeGroup("org.ladysnake.cardinal-components-api")
			includeGroup("io.github.ladysnake")
		}
	}
	exclusiveContent {
		forRepository {
			maven("https://maven.terraformersmc.com/")
		}
		filter {
			includeGroup("com.terraformersmc")
		}
	}
	exclusiveContent {
		forRepository {
			maven("https://maven.shedaniel.me/")
		}
		filter {
			includeGroup("me.shedaniel.cloth")
		}
	}
}

loom {
	splitEnvironmentSourceSets()

	mods {
		register("poppy_smp_tweaks") {
			sourceSet(sourceSets.main.get())
			sourceSet(sourceSets.getByName("client"))
		}
	}
}

dependencies {
	// To change the versions see the gradle.properties file
	minecraft("com.mojang:minecraft:${providers.gradleProperty("minecraft_version").get()}")
    mappings(loom.officialMojangMappings())
	modImplementation("net.fabricmc:fabric-loader:${providers.gradleProperty("loader_version").get()}")

	// Fabric API. This is technically optional, but you probably want it anyway.
	modImplementation("net.fabricmc.fabric-api:fabric-api:${providers.gradleProperty("fabric_api_version").get()}")
    modImplementation("net.fabricmc:fabric-language-kotlin:${providers.gradleProperty("fabric_kotlin_version").get()}")

    modApi("com.macuguita:assembler_core-fabric:${providers.gradleProperty("assembler_core_version").get()}")
	// Optional at runtime: players without it just don't see the light.
	"modClientCompileOnly"("dev.lambdaurora.lambdynamiclights:lambdynamiclights-api:${providers.gradleProperty("lambdynamiclights_version").get()}")
	// So the light actually shows in runClient.
	modLocalRuntime("dev.lambdaurora.lambdynamiclights:lambdynamiclights-runtime:${providers.gradleProperty("lambdynamiclights_version").get()}")
	modImplementation("io.github.apace100:origins-fabric:1.13.0-pre.4+mc.1.21.1") {
		exclude(group = "carpet")
		exclude(group = "net.fabricmc")
	}
	// Optional at runtime: only needed for the pearl necklace fix.
	modImplementation("maven.modrinth:critters-and-companions:${providers.gradleProperty("critters_and_companions_version").get()}")
	// Modrinth's maven has no transitive dependencies, so these are what Critters and Companions needs to run in dev.
	modLocalRuntime("maven.modrinth:geckolib:${providers.gradleProperty("geckolib_version").get()}")
	modLocalRuntime("maven.modrinth:architectury-api:${providers.gradleProperty("architectury_version").get()}")
	modLocalRuntime("maven.modrinth:yacl:${providers.gradleProperty("yacl_version").get()}")
	modLocalRuntime("maven.modrinth:trinkets:${providers.gradleProperty("trinkets_version").get()}")
	include(modApi("com.macuguita:assembler-config:1.0.1")!!)
}

tasks.processResources {
	val version = version
	inputs.property("version", version)

	filesMatching("fabric.mod.json") {
		expand("version" to version)
	}
}

tasks.withType<JavaCompile>().configureEach {
	options.release = 21
}

kotlin {
	compilerOptions {
		jvmTarget = JvmTarget.JVM_21
	}
}

java {
	// Loom will automatically attach sourcesJar to a RemapSourcesJar task and to the "build" task
	// if it is present.
	// If you remove this line, sources will not be generated.
	withSourcesJar()

	sourceCompatibility = JavaVersion.VERSION_21
	targetCompatibility = JavaVersion.VERSION_21
}

tasks.jar {
	val projectName = project.name
	inputs.property("projectName", projectName)

	from("LICENSE") {
		rename { "${it}_$projectName" }
	}
}

// configure the maven publication
publishing {
	publications {
		register<MavenPublication>("mavenJava") {
			from(components["java"])
		}
	}

	// See https://docs.gradle.org/current/userguide/publishing_maven.html for information on how to set up publishing.
	repositories {
		// Add repositories to publish to here.
		// Notice: This block does NOT have the same function as the block in the top level.
		// The repositories here will be used for publishing your artifact, not for
		// retrieving dependencies.
	}
}
