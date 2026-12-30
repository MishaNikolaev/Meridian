package com.nmichail.meridian.profile.test

import com.nmichail.meridian.profile.screen.ProfileScreen
import com.nmichail.meridian.tool.MeridianTestCase
import com.nmichail.meridian.tool.application.TestCase
import com.nmichail.meridian.tool.application.application
import org.junit.Test

class ProfileScreenTest : MeridianTestCase() {

	@Test
	@TestCase(id = "MER-46", title = "Экран профиля отображается")
	fun profile_open_EXPECT_account_info() = run {
		before {
			application {
				api {
					"GET /api/gateway/profile" reply "mocks/profile/details.json"
				}
			}
			activityRule.launchProfile()
		}.after {
		}.run {
			step("Имя пользователя отображается") {
				ProfileScreen {
					name {
						assertIsDisplayed()
						assertTextEquals("Алексей Смирнов")
					}
				}
			}

			step("Статус пользователя отображается") {
				ProfileScreen {
					status {
						assertIsDisplayed()
						assertTextEquals("Работаю над Meridian")
					}
				}
			}

			step("Должность отображается") {
				ProfileScreen {
					position {
						performScrollTo()
						assertIsDisplayed()
						assertTextEquals("Разработчик")
					}
				}
			}

			step("Email отображается") {
				ProfileScreen {
					email {
						performScrollTo()
						assertIsDisplayed()
						assertTextEquals("alex@example.invalid")
					}
				}
			}

			step("Кнопка выхода отображается") {
				ProfileScreen {
					logout {
						performScrollTo()
						assertIsDisplayed()
					}
				}
			}
		}
	}
}