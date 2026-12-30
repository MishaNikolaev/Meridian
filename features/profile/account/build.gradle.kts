plugins {
	alias(libs.plugins.meridian.android.library)
	alias(libs.plugins.kotlin.serialization)
	alias(libs.plugins.ksp)
	alias(libs.plugins.ktorfit)
	id("org.jetbrains.kotlin.kapt")
}

android {
	namespace = "com.nmichail.meridian.features.profile"
}

dependencies {
	implementation(libs.androidx.core.ktx)
	implementation(libs.bundles.coroutines)
	implementation(libs.mvikotlin)
	implementation(libs.mvikotlin.main)
	implementation(libs.mvikotlin.logging)
	implementation(libs.mvikotlin.extensions.coroutines)
	implementation(libs.dagger)
	kapt(libs.dagger.compiler)
	implementation(libs.ktorfit)
	implementation(libs.kotlinx.serialization.json)
	implementation(libs.androidx.lifecycle.runtime.compose)

	implementation(platform(libs.androidx.compose.bom))
	implementation(libs.bundles.compose)

	implementation(projects.component.ui)
	implementation(projects.component.photopicker)
	implementation(projects.component.photo)
	api(projects.core.di)
	implementation(projects.core.presentation)
	implementation(projects.core.navigation)
	implementation(projects.core.network)
	implementation(projects.shared.session)
	implementation(projects.shared.push)
	implementation(libs.androidx.activity.compose)

	testImplementation(projects.testutils)
	testImplementation(libs.bundles.test.junit5)
	testImplementation(libs.bundles.test.mockito)
	testImplementation(libs.test.coroutines)
}

afterEvaluate {
	tasks.matching { it.name.startsWith("kaptGenerateStubs") }.configureEach {
		val variant = name.removePrefix("kaptGenerateStubs").removeSuffix("Kotlin")
		val kspTaskName = "ksp${variant}Kotlin"
		if (tasks.names.contains(kspTaskName)) {
			dependsOn(kspTaskName)
		}
	}
}
