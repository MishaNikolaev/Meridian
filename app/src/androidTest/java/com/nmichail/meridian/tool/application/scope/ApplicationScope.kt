package com.nmichail.meridian.tool.application.scope

import android.content.Context
import androidx.test.platform.app.InstrumentationRegistry
import com.nmichail.meridian.MeridianApplication
import com.nmichail.meridian.core.fakenetwork.dsl.ApiScope
import com.nmichail.meridian.core.fakenetwork.extentions.getJson
import com.nmichail.meridian.core.network.session.AuthSession
import org.json.JSONObject

object ApplicationScope {

	private val context: Context
		get() = InstrumentationRegistry.getInstrumentation().targetContext

	fun preferences(block: PreferencesScope.() -> Unit) {
		PreferencesScope(context).block()
	}

	fun api(block: ApiScope.() -> Unit) {
		ApiScope(context).block()
	}

	fun setAuthorizedState() {
		preferences {
			setMockMode()
		}
		application().component.sessionRepository().save(session())
		application().component.sessionRepository().saveHost("meridian.mtc.ru")
	}

	fun setUnauthorizedState() {
		preferences {
			clearAllPreferences()
			setMockMode()
		}
	}

	fun clearTargetPreferences() {
		PreferencesScope(context).clearAllPreferences()
	}

	private fun session(): AuthSession {
		val body = JSONObject(context.getJson("mocks/authentication/session.json"))
		return AuthSession(
			userId = body.getString("userId"),
			deviceId = body.getString("deviceId"),
			accessToken = body.getString("accessToken"),
			refreshToken = body.getString("refreshToken"),
			expiresIn = body.getLong("expiresIn"),
		)
	}

	private fun application(): MeridianApplication =
		context.applicationContext as MeridianApplication
}