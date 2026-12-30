package com.nmichail.meridian.tool.application.scope

import android.content.Context
import android.content.Context.MODE_PRIVATE
import java.io.File

class PreferencesScope(private val context: Context) {

	companion object {
		const val PREFERENCES = "meridian"
		const val MOCK = "mock"

		private const val SHARED_PREFS_DIR = "shared_prefs"
	}

	fun setMockMode() {
		context.getSharedPreferences(PREFERENCES, MODE_PRIVATE)
			.edit()
			.putBoolean(MOCK, true)
			.commit()
	}

	fun clearAllPreferences() {
		val prefsDir = File(context.applicationInfo.dataDir, SHARED_PREFS_DIR)
		if (prefsDir.exists() && prefsDir.isDirectory) {
			prefsDir.deleteRecursively()
		}
	}
}
