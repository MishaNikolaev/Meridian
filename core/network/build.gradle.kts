import java.util.Properties

plugins {
	alias(libs.plugins.meridian.android.library)
	alias(libs.plugins.kotlin.serialization)
	id("org.jetbrains.kotlin.kapt")
}

val deviceHost = Properties().apply {
	val file = rootProject.file("device.properties")
	if (file.exists()) {
		file.inputStream().use(::load)
	}
}.getProperty("device.host").orEmpty().ifBlank { "meridian.mtc.ru" }

val releaseUrl = providers.gradleProperty("meridian.releaseUrl").orElse("https://meridian.mtc.ru/").get()
val releaseUrlLiteral = releaseUrl.replace("\\", "\\\\").replace("\"", "\\\"")
val fakeNetworkEnabled = providers.gradleProperty("meridian.fakeNetwork").map { it == "true" }.orElse(false)

android {
	buildFeatures {
		buildConfig = true
	}
	defaultConfig {
		buildConfigField("boolean", "FAKE_NETWORK", "false")
		buildConfigField("String", "RELEASE_URL", "\"$releaseUrlLiteral\"")
		buildConfigField("String", "DEVICE_HOST", "\"$deviceHost\"")
	}
	buildTypes {
		debug {
			buildConfigField("boolean", "FAKE_NETWORK", fakeNetworkEnabled.get().toString())
		}
	}
}

dependencies {
	debugApi(projects.core.fakenetwork)
	implementation(libs.bundles.coroutines)
	implementation(libs.dagger)
	kapt(libs.dagger.compiler)
	api(libs.ktorfit)
	api(libs.ktor.client.okhttp)
	implementation(libs.okhttp.logging.interceptor)
	api(libs.kotlinx.serialization.json)
	implementation(libs.ktor.client.content.negotiation)
	implementation(libs.ktor.serialization.kotlinx.json)
	implementation(libs.bouncycastle)
	api(projects.core.di)
}
