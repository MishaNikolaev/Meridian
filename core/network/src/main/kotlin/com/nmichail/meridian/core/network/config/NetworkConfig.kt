package com.nmichail.meridian.core.network.config

import android.content.Context
import android.content.pm.ApplicationInfo
import android.os.Build
import com.nmichail.meridian.core.di.ApplicationContext
import com.nmichail.meridian.core.network.BuildConfig
import java.net.URI
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NetworkConfig @Inject constructor(@ApplicationContext context: Context) {
	private companion object {

		const val PORT = 8080
		const val PREFERENCES = "meridian"
		const val ENDPOINT = "endpoint"
		const val MOCK = "mock"
		const val NETWORK_MODE = "network_mode"
		const val EMULATOR_HOST = "10.0.2.2"
		const val PUBLIC_HOST = "meridian.mtc.ru"
		const val MOCK_URL = "http://meridian.invalid/"

		fun isEmulator(): Boolean {
			val fingerprint = Build.FINGERPRINT
			return fingerprint.startsWith("generic")
				|| fingerprint.startsWith("unknown")
				|| fingerprint.contains("emulator")
				|| Build.MODEL.contains("google_sdk")
				|| Build.MODEL.contains("Emulator")
				|| Build.MODEL.contains("Android SDK built for")
				|| Build.HARDWARE.contains("goldfish")
				|| Build.HARDWARE.contains("ranchu")
		}
	}

	private val preferences = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)

	val canSelectMode: Boolean =
		(context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
	val endpoint: Endpoint = readEndpoint()
	val mock: Boolean = readMock()
	val fakeNetwork: Boolean = mock
	val baseUrl: String = when {
		mock -> MOCK_URL
		endpoint == Endpoint.Debug -> {
			val host = if (isEmulator()) EMULATOR_HOST else BuildConfig.DEVICE_HOST
			"http://$host:$PORT/"
		}

		else -> BuildConfig.RELEASE_URL.trimEnd('/') + "/"
	}
	val host: String = URI.create(baseUrl).host
	val realtimeUrl: String = baseUrl.replaceFirst("http", "ws") + "api/gateway/realtime"

	fun getEndpoints(): List<Endpoint> = Endpoint.entries

	fun setEndpoint(endpoint: Endpoint) {
		if (!canSelectMode) {
			return
		}

		preferences.edit().putString(ENDPOINT, endpoint.name).commit()
	}

	fun setMock(state: Boolean) {
		if (!canSelectMode) {
			return
		}

		preferences.edit().putBoolean(MOCK, state).commit()
	}

	private fun readEndpoint(): Endpoint {
		if (!canSelectMode) {
			return Endpoint.Release
		}

		val saved = preferences.getString(ENDPOINT, null)
			?: preferences.getString(NETWORK_MODE, null)
		return Endpoint.entries.firstOrNull { endpoint -> endpoint.name == saved }
			?: Endpoint.Debug
	}

	private fun readMock(): Boolean {
		if (!canSelectMode) {
			return false
		}

		if (preferences.contains(MOCK)) {
			return preferences.getBoolean(MOCK, false)
		}

		return preferences.getString(NETWORK_MODE, null) == "Mock" || BuildConfig.FAKE_NETWORK
	}

	fun conferenceLink(code: String): String = "https://$PUBLIC_HOST/c/$code"
}
