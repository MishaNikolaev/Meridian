package com.nmichail.meridian.tool

import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.AndroidComposeTestRule
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import com.nmichail.meridian.core.navigation.screen.Screen
import com.nmichail.meridian.core.navigation.screen.putScreenInIntent
import org.junit.rules.ExternalResource

class MeridianActivityScenarioRule<A : ComponentActivity>(
	private val activityClass: Class<A>,
) : ExternalResource() {

	private var scenario: ActivityScenario<A>? = null

	private val targetContext by lazy { InstrumentationRegistry.getInstrumentation().targetContext }

	val activityProvider: (MeridianActivityScenarioRule<A>) -> A = {
		var activity: A? = null
		scenario!!.onActivity { activity = it }
		checkNotNull(activity) {
			"Activity was not set in the ActivityScenarioRule!"
		}
	}

	fun launchMain() {
		if (scenario != null) return
		scenario = ActivityScenario.launch(activityClass)
	}

	fun launchProfile() {
		launchWithScreen(Screen.SCREEN_PROFILE)
	}

	private fun launchWithScreen(screen: Screen) {
		if (scenario != null) return
		val intent = Intent(targetContext, activityClass).apply {
			putScreenInIntent(screen)
		}
		scenario = ActivityScenario.launch(intent)
	}

	override fun after() {
		try {
			scenario?.close()
		} finally {
			scenario = null
		}
	}
}

inline fun <reified A : ComponentActivity> provideComposeTestRule(): AndroidComposeTestRule<MeridianActivityScenarioRule<A>, A> {
	val rule = MeridianActivityScenarioRule(A::class.java)
	return AndroidComposeTestRule(
		activityRule = rule,
		activityProvider = rule.activityProvider,
	)
}