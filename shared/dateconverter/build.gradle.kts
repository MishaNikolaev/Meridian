plugins {
	alias(libs.plugins.meridian.kotlin.library)
}

dependencies {
	implementation(libs.dagger)

	testImplementation(libs.bundles.test.junit5)
}
