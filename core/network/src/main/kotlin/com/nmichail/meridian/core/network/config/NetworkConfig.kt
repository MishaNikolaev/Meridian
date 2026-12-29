package com.nmichail.meridian.core.network.config

import android.content.Context
import android.os.Build
import com.nmichail.meridian.core.network.BuildConfig
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NetworkConfig @Inject constructor() {
	constructor(context: Context) : this() {
		require(context.packageName.isNotEmpty())
	}

	private companion object {

		const val PORT = 8080
		const val EMULATOR_HOST = "10.0.2.2"
		const val PUBLIC_HOST = "meridian.mtc.ru"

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

	val host: String = if (isEmulator()) EMULATOR_HOST else BuildConfig.DEVICE_HOST

	val port: Int = PORT

	val baseUrl: String = "http://$host:$port/"

	val fakeNetwork: Boolean = false

	val realtimeUrl: String = "ws://$host:$port/api/gateway/realtime"

	fun conferenceLink(code: String): String = "https://$PUBLIC_HOST/c/$code"
}
