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
}.getProperty("device.host").orEmpty().ifBlank { "meridian.ftc.ru" }

android {
	buildFeatures {
		buildConfig = true
	}
	defaultConfig {
		buildConfigField("String", "DEVICE_HOST", "\"$deviceHost\"")
	}
}

dependencies {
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
