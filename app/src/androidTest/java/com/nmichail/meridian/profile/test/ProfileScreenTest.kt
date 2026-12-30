package com.nmichail.meridian.profile.test

import com.nmichail.meridian.authorization.screen.WorkspaceScreen
import com.nmichail.meridian.dialog.screen.DialogScreen
import com.nmichail.meridian.profile.screen.AboutScreen
import com.nmichail.meridian.profile.screen.BusyScreen
import com.nmichail.meridian.profile.screen.PersonScreen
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

	@Test
	@TestCase(id = "MER-47", title = "Заголовок «Профиль» отображается")
	fun profile_open_EXPECT_title() = run {
		before {
			application {
				api {
					"GET /api/gateway/profile" reply "mocks/profile/details.json"
				}
			}
			activityRule.launchProfile()
		}.after {
		}.run {
			step("Заголовок «Профиль» отображается") {
				ProfileScreen {
					title {
						assertIsDisplayed()
						assertTextEquals("Профиль")
					}
				}
			}
		}
	}

	@Test
	@TestCase(id = "MER-47", title = "Корпоративный сервер отображается")
	fun profile_open_EXPECT_host() = run {
		before {
			application {
				api {
					"GET /api/gateway/profile" reply "mocks/profile/details.json"
				}
			}
			activityRule.launchProfile()
		}.after {
		}.run {
			step("Корпоративный сервер отображается") {
				ProfileScreen {
					host {
						performScrollTo()
						assertIsDisplayed()
						assertTextEquals("meridian.mtc.ru")
					}
				}
			}
		}
	}

	@Test
	@TestCase(id = "MER-47", title = "Департамент отображается")
	fun profile_open_EXPECT_division() = run {
		before {
			application {
				api {
					"GET /api/gateway/profile" reply "mocks/profile/details.json"
				}
			}
			activityRule.launchProfile()
		}.after {
		}.run {
			step("Департамент отображается") {
				ProfileScreen {
					division {
						performScrollTo()
						assertIsDisplayed()
						assertTextEquals("Мобильный клиент")
					}
				}
			}
		}
	}

	@Test
	@TestCase(id = "MER-47", title = "Отдел отображается")
	fun profile_open_EXPECT_department() = run {
		before {
			application {
				api {
					"GET /api/gateway/profile" reply "mocks/profile/details.json"
				}
			}
			activityRule.launchProfile()
		}.after {
		}.run {
			step("Отдел отображается") {
				ProfileScreen {
					department {
						performScrollTo()
						assertIsDisplayed()
						assertTextEquals("Разработка")
					}
				}
			}
		}
	}

	@Test
	@TestCase(id = "MER-47", title = "Руководитель отображается")
	fun profile_open_EXPECT_manager() = run {
		before {
			application {
				api {
					"GET /api/gateway/profile" reply "mocks/profile/details.json"
				}
			}
			activityRule.launchProfile()
		}.after {
		}.run {
			step("Руководитель отображается") {
				ProfileScreen {
					manager {
						performScrollTo()
						assertIsDisplayed()
						assertTextEquals("Сергей Новиков")
					}
				}
			}
		}
	}

	@Test
	@TestCase(id = "MER-47", title = "Пустой статус показывает «Установить статус»")
	fun profile_empty_status_EXPECT_placeholder() = run {
		before {
			application {
				api {
					"GET /api/gateway/profile" reply "mocks/profile/empty_status.json"
				}
			}
			activityRule.launchProfile()
		}.after {
		}.run {
			step("Пустой статус показывает «Установить статус»") {
				ProfileScreen {
					status {
						assertIsDisplayed()
						assertTextEquals("Установить статус")
					}
				}
			}
		}
	}

	@Test
	@TestCase(id = "MER-47", title = "Пустые корпоративные поля не рисуются")
	fun profile_empty_corporate_EXPECT_hidden_fields() = run {
		before {
			application {
				api {
					"GET /api/gateway/profile" reply "mocks/profile/empty_corporate.json"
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

			step("Пустые корпоративные поля не рисуются") {
				ProfileScreen {
					division {
						assertDoesNotExist()
					}
					department {
						assertDoesNotExist()
					}
					position {
						assertDoesNotExist()
					}
					manager {
						assertDoesNotExist()
					}
					email {
						assertDoesNotExist()
					}
				}
			}
		}
	}

	@Test
	@TestCase(id = "MER-47", title = "В отпуске показывается баннер")
	fun profile_vacation_EXPECT_banner() = run {
		before {
			application {
				api {
					"GET /api/gateway/profile" reply "mocks/profile/vacation.json"
				}
			}
			activityRule.launchProfile()
		}.after {
		}.run {
			step("Баннер отпуска отображается") {
				ProfileScreen {
					vacation {
						assertIsDisplayed()
						assertTextEquals("В отпуске до 31.12.2026")
					}
				}
			}
		}
	}

	@Test
	@TestCase(id = "MER-47", title = "Клик по статусу открывает поле ввода")
	fun profile_status_click_EXPECT_input() = run {
		before {
			application {
				api {
					"GET /api/gateway/profile" reply "mocks/profile/details.json"
				}
			}
			activityRule.launchProfile()
		}.after {
		}.run {
			step("Статус пользователя отображается") {
				ProfileScreen {
					status {
						assertIsDisplayed()
					}
				}
			}

			step("Кликнуть по статусу") {
				ProfileScreen {
					status {
						performClick()
					}
				}
			}

			step("Поле ввода статуса отображается") {
				ProfileScreen {
					statusField {
						assertIsDisplayed()
						input {
							assertIsDisplayed()
							assertTextEquals("Работаю над Meridian")
						}
					}
				}
			}
		}
	}

	@Test
	@TestCase(id = "MER-47", title = "Сохранённый статус появляется на карточке")
	fun profile_status_save_EXPECT_updated_status() = run {
		before {
			application {
				api {
					"GET /api/gateway/profile" reply "mocks/profile/details.json"
					"PATCH /api/gateway/profile" reply "mocks/profile/saved_status.json"
				}
			}
			activityRule.launchProfile()
		}.after {
		}.run {
			step("Открыть редактирование статуса") {
				ProfileScreen {
					status {
						assertIsDisplayed()
						performClick()
					}
				}
			}

			step("Ввести новый статус") {
				ProfileScreen {
					statusField {
						input {
							performTextReplacement("На созвоне")
						}
					}
				}
			}

			step("Сохранить статус") {
				ProfileScreen {
					statusSave {
						performClick()
					}
				}
			}

			step("Сохранённый статус отображается на карточке") {
				ProfileScreen {
					status {
						assertIsDisplayed()
						assertTextEquals("На созвоне")
					}
				}
			}
		}
	}

	@Test
	@TestCase(id = "MER-47", title = "Статус длиннее 140 символов обрезается")
	fun profile_status_too_long_EXPECT_trimmed() = run {
		before {
			application {
				api {
					"GET /api/gateway/profile" reply "mocks/profile/details.json"
				}
			}
			activityRule.launchProfile()
		}.after {
		}.run {
			step("Открыть редактирование статуса") {
				ProfileScreen {
					status {
						assertIsDisplayed()
						performClick()
					}
				}
			}

			step("Ввести статус длиннее 140 символов") {
				ProfileScreen {
					statusField {
						input {
							performTextReplacement("а".repeat(141))
						}
					}
				}
			}

			step("В поле остаётся 140 символов") {
				ProfileScreen {
					statusField {
						input {
							assertTextEquals("а".repeat(140))
						}
					}
				}
			}
		}
	}

	@Test
	@TestCase(id = "MER-47", title = "Клик по руководителю открывает его карточку")
	fun profile_manager_click_EXPECT_person_card() = run {
		before {
			application {
				api {
					"GET /api/gateway/profile" reply "mocks/profile/details.json"
				}
			}
			activityRule.launchProfile()
		}.after {
		}.run {
			step("Руководитель отображается") {
				ProfileScreen {
					manager {
						performScrollTo()
						assertIsDisplayed()
						assertTextEquals("Сергей Новиков")
					}
				}
			}

			step("Кликнуть по руководителю") {
				ProfileScreen {
					manager {
						performClick()
					}
				}
			}

			step("Карточка руководителя отображается") {
				PersonScreen {
					name {
						assertIsDisplayed()
						assertTextEquals("Сергей Новиков")
					}
				}
			}
		}
	}

	@Test
	@TestCase(id = "MER-47", title = "«О приложении» открывает экран About")
	fun profile_about_click_EXPECT_about_screen() = run {
		before {
			application {
				api {
					"GET /api/gateway/profile" reply "mocks/profile/details.json"
				}
			}
			activityRule.launchProfile()
		}.after {
		}.run {
			step("Строка «О приложении» отображается") {
				ProfileScreen {
					about {
						performScrollTo()
						assertIsDisplayed()
					}
				}
			}

			step("Кликнуть «О приложении»") {
				ProfileScreen {
					about {
						performClick()
					}
				}
			}

			step("Экран About отображается") {
				AboutScreen {
					name {
						assertIsDisplayed()
						assertTextEquals("Meridian")
					}
				}
			}
		}
	}

	@Test
	@TestCase(id = "MER-47", title = "«Планирование встреч» открывает экран занятости")
	fun profile_plan_click_EXPECT_busy_screen() = run {
		before {
			application {
				api {
					"GET /api/gateway/profile" reply "mocks/profile/details.json"
				}
			}
			activityRule.launchProfile()
		}.after {
		}.run {
			step("Строка «Планирование встреч» отображается") {
				ProfileScreen {
					plan {
						performScrollTo()
						assertIsDisplayed()
					}
				}
			}

			step("Кликнуть «Планирование встреч»") {
				ProfileScreen {
					plan {
						performClick()
					}
				}
			}

			step("Экран занятости отображается") {
				BusyScreen {
					title {
						assertIsDisplayed()
						assertTextEquals("Планирование встреч")
					}
				}
			}
		}
	}

	@Test
	@TestCase(id = "MER-47", title = "«Оформление» открывает диалог темы")
	fun profile_appearance_click_EXPECT_theme_dialog() = run {
		before {
			application {
				api {
					"GET /api/gateway/profile" reply "mocks/profile/details.json"
				}
			}
			activityRule.launchProfile()
		}.after {
		}.run {
			step("Строка «Оформление» отображается") {
				ProfileScreen {
					appearance {
						performScrollTo()
						assertIsDisplayed()
					}
				}
			}

			step("Кликнуть «Оформление»") {
				ProfileScreen {
					appearance {
						performClick()
					}
				}
			}

			step("Диалог темы отображается") {
				DialogScreen {
					title {
						assertIsDisplayed()
						assertTextEquals("Оформление")
					}
				}
			}
		}
	}

	@Test
	@TestCase(id = "MER-47", title = "Клик по «Выйти» открывает диалог подтверждения")
	fun profile_logout_click_EXPECT_confirm_dialog() = run {
		before {
			application {
				api {
					"GET /api/gateway/profile" reply "mocks/profile/details.json"
				}
			}
			activityRule.launchProfile()
		}.after {
		}.run {
			step("Кнопка выхода отображается") {
				ProfileScreen {
					logout {
						performScrollTo()
						assertIsDisplayed()
					}
				}
			}

			step("Кликнуть «Выйти»") {
				ProfileScreen {
					logout {
						performClick()
					}
				}
			}

			step("Диалог подтверждения отображается") {
				DialogScreen {
					title {
						assertIsDisplayed()
						assertTextEquals("Выйти из аккаунта")
					}
				}
			}
		}
	}

	@Test
	@TestCase(id = "MER-47", title = "«Отмена» закрывает диалог и оставляет профиль")
	fun profile_logout_cancel_EXPECT_profile() = run {
		before {
			application {
				api {
					"GET /api/gateway/profile" reply "mocks/profile/details.json"
				}
			}
			activityRule.launchProfile()
		}.after {
		}.run {
			step("Открыть диалог выхода") {
				ProfileScreen {
					logout {
						performScrollTo()
						performClick()
					}
				}
			}

			step("Диалог подтверждения отображается") {
				DialogScreen {
					title {
						assertIsDisplayed()
					}
				}
			}

			step("Кликнуть «Отмена»") {
				DialogScreen {
					cancel {
						performClick()
					}
				}
			}

			step("Профиль остаётся на экране") {
				ProfileScreen {
					title {
						performScrollTo()
						assertIsDisplayed()
						assertTextEquals("Профиль")
					}
				}
			}
		}
	}

	@Test
	@TestCase(id = "MER-47", title = "Подтверждение выхода открывает воркспейс")
	fun profile_logout_confirm_EXPECT_workspace() = run {
		before {
			application {
				api {
					"GET /api/gateway/profile" reply "mocks/profile/details.json"
				}
			}
			activityRule.launchProfile()
		}.after {
		}.run {
			step("Открыть диалог выхода") {
				ProfileScreen {
					logout {
						performScrollTo()
						performClick()
					}
				}
			}

			step("Подтвердить выход") {
				DialogScreen {
					confirm {
						assertIsDisplayed()
						performClick()
					}
				}
			}

			step("Экран воркспейса отображается") {
				WorkspaceScreen {
					title {
						assertIsDisplayed()
						assertTextEquals("Вход в рабочее пространство")
					}
				}
			}
		}
	}
}