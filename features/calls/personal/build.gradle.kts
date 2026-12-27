plugins {
	alias(libs.plugins.meridian.android.library)
	id("org.jetbrains.kotlin.kapt")
}

dependencies {
	implementation(platform(libs.androidx.compose.bom))
	implementation(libs.bundles.compose)
	implementation(libs.bundles.coroutines)
	implementation(libs.dagger)
	kapt(libs.dagger.compiler)
	implementation(libs.androidx.lifecycle.runtime.compose)
	implementation(libs.androidx.core.ktx)
	implementation(libs.stream.webrtc)

	implementation(projects.component.ui)
	implementation(projects.component.photo)
	implementation(projects.component.playback)
	implementation(projects.component.photopicker)
	implementation(projects.core.di)
	implementation(projects.core.presentation)
	implementation(projects.core.navigation)
	implementation(projects.core.network)
	implementation(projects.shared.chat)
	implementation(projects.shared.calls)
	implementation(projects.features.calls.catalog)
	implementation(projects.features.calls.conference)
	implementation(projects.features.calls.ring)
	implementation(projects.features.calls.signal)

	testImplementation(projects.testutils)
	testImplementation(libs.bundles.test.junit5)
	testImplementation(libs.bundles.test.mockito)
	testImplementation(libs.test.coroutines)
}
