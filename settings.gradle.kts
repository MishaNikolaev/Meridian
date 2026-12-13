pluginManagement {
	repositories {
		google()
		mavenCentral()
		gradlePluginPortal()
	}
}

dependencyResolutionManagement {
	repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
	repositories {
		google()
		if (providers.environmentVariable("GITHUB_ACTIONS").orNull == "true") {
			maven("https://maven-central.storage-download.googleapis.com/maven2/")
		}
		mavenCentral()
		maven("https://jitpack.io") {
			content { includeModule("com.github.davidliu", "audioswitch") }
		}
	}
	versionCatalogs {
		create("libs") {
			from(files(File(settingsDir, "buildsystem/libs.versions.toml")))
		}
	}
}

rootProject.name = "Meridian"

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

apply(from = "buildsystem/modules.gradle.kts")
