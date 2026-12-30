package com.nmichail.meridian.profile.test

import com.nmichail.meridian.profile.screen.ProfileScreen
import com.nmichail.meridian.tool.MeridianTestCase
import com.nmichail.meridian.tool.application.TestCase
import com.nmichail.meridian.tool.application.application
import org.junit.Test

class ProfileErrorTest : MeridianTestCase() {

	@Test
	@TestCase(id = "MER-47", title = "Если GET /profile падает, на экране текст ошибки загрузки")
	fun profile_load_failure_EXPECT_error() = run {
		before {
			application {
				api {
					"GET /api/gateway/profile" reply errorResponseAsset("mocks/profile/details.json", 500)
				}
			}
			activityRule.launchProfile()
		}.after {
		}.run {
			step("Текст ошибки загрузки отображается") {
				ProfileScreen {
					error {
						assertIsDisplayed()
						assertTextEquals("Сервер не отвечает. Попробуйте позже")
					}
				}
			}
		}
	}
}