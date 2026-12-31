package com.nmichail.meridian.tool

import com.kaspersky.components.composesupport.config.withComposeSupport
import com.kaspersky.kaspresso.kaspresso.Kaspresso
import com.kaspersky.kaspresso.testcases.api.testcase.TestCase
import com.nmichail.meridian.MainActivity
import com.nmichail.meridian.core.fakenetwork.FakeServerResponses
import com.nmichail.meridian.tool.application.scope.ApplicationScope
import io.github.kakaocup.compose.rule.KakaoComposeTestRule
import org.junit.Before
import org.junit.Rule
import org.junit.rules.RuleChain

abstract class MeridianTestCase : TestCase(
	kaspressoBuilder = Kaspresso.Builder.withComposeSupport(),
) {

	protected val composeTestRule = provideComposeTestRule<MainActivity>()
	private val kakaoComposeTestRule = KakaoComposeTestRule(semanticsProvider = composeTestRule)
	protected val activityRule: MeridianActivityScenarioRule<MainActivity> = composeTestRule.activityRule

	// модификатор public, потому что JUnit не подхватывает @Rule с модификатором private и тесты не запускаются
	@get:Rule
	val rules: RuleChain =
		RuleChain
			.outerRule(composeTestRule)
			.around(kakaoComposeTestRule)

	@Before
	fun clearTestState() {
		ApplicationScope.clearTargetPreferences()
		FakeServerResponses.clear()
		ApplicationScope.setAuthorizedState()
	}
}