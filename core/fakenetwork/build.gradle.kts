plugins {
	alias(libs.plugins.meridian.android.library)
	id("org.jetbrains.kotlin.kapt")
}

dependencies {
	api(libs.okhttp.client)
	compileOnly(libs.androidx.annotation)
	implementation(projects.core.di)
	implementation(libs.dagger)
	kapt(libs.dagger.compiler)
	implementation(libs.kotlinx.serialization.json)
	testImplementation(libs.bundles.test.junit5)
}
