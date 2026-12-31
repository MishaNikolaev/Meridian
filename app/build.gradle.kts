import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
	id("com.android.application")
	id("org.jetbrains.kotlin.android")
	id("org.jetbrains.kotlin.plugin.compose")
	id("org.jetbrains.kotlin.kapt")
	id("meridian-detekt")
	alias(libs.plugins.google.services)
}

android {
	namespace = Config.NAMESPACE
	compileSdk = Config.COMPILE_SDK

	defaultConfig {
		applicationId = Config.APPLICATION_ID
		minSdk = Config.MIN_SDK
		targetSdk = Config.TARGET_SDK
		versionCode = Config.CODE
		versionName = Config.APP_VERSION
		testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
		testInstrumentationRunnerArguments["clearPackageData"] = "true"
	}

	compileOptions {
		val jvmVersion = libs.versions.jvmTarget.get()
		sourceCompatibility = JavaVersion.toVersion(jvmVersion)
		targetCompatibility = JavaVersion.toVersion(jvmVersion)
	}

	buildFeatures {
		compose = true
	}

	testOptions {
		execution = "ANDROIDX_TEST_ORCHESTRATOR"
		animationsDisabled = true
	}
}

kotlin {
	compilerOptions {
		jvmTarget.set(JvmTarget.fromTarget(libs.versions.jvmTarget.get()))
		optIn.add("androidx.compose.ui.test.ExperimentalTestApi")
	}
}

val kotlinVersion = libs.versions.kotlin.get()
configurations.configureEach {
	resolutionStrategy.force("org.jetbrains.kotlin:kotlin-stdlib:$kotlinVersion")
}

kapt {
	correctErrorTypes = true
}

tasks.named("preBuild") {
	dependsOn("detekt")
}

dependencies {
	implementation(libs.kotlin.stdlib)
	implementation(libs.bundles.coroutines)
	implementation(libs.cicerone)
	implementation(libs.dagger)
	kapt(libs.dagger.compiler)

	implementation(libs.androidx.core.ktx)
	implementation(libs.androidx.appcompat)
	implementation(libs.androidx.drawerlayout)
	implementation(libs.androidx.startup)
	implementation(libs.androidx.lifecycle.runtime.ktx)
	implementation(libs.androidx.lifecycle.runtime.compose)
	implementation(libs.androidx.activity.compose)
	implementation(platform(libs.androidx.compose.bom))
	implementation(libs.bundles.compose)

	implementation(projects.component.ui)
	implementation(projects.component.photo)
	implementation(projects.component.photopicker)
	implementation(projects.core.navigation)
	implementation(projects.core.network)
	implementation(projects.core.di)
	implementation(projects.core.validation)
	implementation(projects.shared.session)
	implementation(projects.shared.chat)
	implementation(projects.shared.bots.botchat)
	implementation(projects.shared.groups)
	implementation(projects.shared.calls)
	implementation(projects.shared.signal)
	implementation(projects.shared.push)
	implementation(projects.features.push)
	implementation(platform(libs.firebase.bom))
	implementation(libs.firebase.messaging)
	implementation(libs.firebase.installations)
	implementation(libs.work.runtime.ktx)
	implementation(projects.features.calls.signal)
	implementation(projects.features.calls.ring)
	implementation(projects.features.mainhost)
	implementation(projects.features.chat)
	implementation(projects.features.bots.botchat)
	implementation(projects.features.bots.botcard)
	implementation(projects.features.groups.groupedit)
	implementation(projects.features.groups.info)
	implementation(projects.features.groups.plan)
	implementation(projects.features.search)
	implementation(projects.features.notifications)
	implementation(projects.features.conversation)
	implementation(projects.features.contacts.list)
	implementation(projects.features.contacts.unregistered)
	implementation(projects.features.calls.catalog)
	implementation(projects.features.calls.conference)
	implementation(projects.features.calls.personal)
	implementation(projects.features.profile.account)
	implementation(projects.features.profile.about)
	implementation(projects.features.profile.busy)
	implementation(projects.features.profile.person)
	implementation(projects.features.registration)
	implementation(projects.features.authorization.workspace)
	implementation(projects.features.authorization.signin)
	implementation(projects.features.authorization.splash)
	implementation(projects.features.dev.networkselection)

	testImplementation(libs.junit)
	androidTestUtil(libs.androidx.test.orchestrator)
	androidTestImplementation(projects.core.fakenetwork)
	androidTestImplementation(libs.androidx.junit)
	androidTestImplementation(libs.androidx.espresso.core)
	androidTestImplementation(libs.bundles.android.test.core)
	androidTestImplementation(platform(libs.androidx.compose.bom))
	androidTestImplementation(libs.bundles.compose.test.bundle)
	androidTestImplementation(libs.bundles.kaspresso.bundle)
	androidTestImplementation(libs.google.material)
	debugImplementation(libs.androidx.ui.tooling)
	debugImplementation(libs.androidx.ui.test.manifest)
}