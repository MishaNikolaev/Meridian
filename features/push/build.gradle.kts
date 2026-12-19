plugins {
	alias(libs.plugins.meridian.android.library)
	id("org.jetbrains.kotlin.kapt")
}

android {
	namespace = "com.nmichail.meridian.features.push"
}

dependencies {
	implementation(libs.bundles.coroutines)
	implementation(libs.androidx.core.ktx)
	implementation(libs.dagger)
	kapt(libs.dagger.compiler)
	implementation(platform(libs.firebase.bom))
	implementation(libs.firebase.messaging)

	implementation(projects.component.ui)
	implementation(projects.component.photopicker)
	implementation(projects.core.di)
	implementation(projects.core.network)
	implementation(projects.shared.push)

	testImplementation(projects.testutils)
	testImplementation(libs.bundles.test.junit5)
	testImplementation(libs.bundles.test.mockito)
	testImplementation(libs.test.coroutines)
}
