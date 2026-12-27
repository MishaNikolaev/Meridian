plugins {
	alias(libs.plugins.meridian.android.library)
	id("org.jetbrains.kotlin.kapt")
}

android {
	namespace = "com.nmichail.meridian.features.bots"
}

dependencies {
	implementation(libs.bundles.coroutines)
	implementation(libs.androidx.core.ktx)
	implementation(libs.dagger)
	kapt(libs.dagger.compiler)
	implementation(libs.androidx.lifecycle.runtime.compose)

	implementation(platform(libs.androidx.compose.bom))
	implementation(libs.bundles.compose)

	implementation(projects.component.ui)
	api(projects.core.di)
	implementation(projects.core.presentation)
	implementation(projects.core.navigation)
	implementation(projects.core.network)
	implementation(projects.shared.bots.botchat)
	implementation(projects.shared.bots.recordings)
	implementation(projects.shared.organization)
	implementation(projects.shared.session)
	implementation(projects.features.bots.github)
	implementation(projects.features.bots.atlassian)

	testImplementation(projects.testutils)
	testImplementation(libs.bundles.test.junit5)
	testImplementation(libs.bundles.test.mockito)
	testImplementation(libs.test.coroutines)
}
