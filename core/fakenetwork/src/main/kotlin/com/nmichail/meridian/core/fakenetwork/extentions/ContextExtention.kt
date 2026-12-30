package com.nmichail.meridian.core.fakenetwork.extentions

import android.content.Context
import android.util.Log
import androidx.annotation.RawRes
import com.nmichail.meridian.core.fakenetwork.LOG_TAG

internal fun Context.getJson(@RawRes res: Int): String =
	resources.openRawResource(res).bufferedReader().use { it.readText() }
		.also { Log.d(LOG_TAG, "JSON\n $it") }

fun Context.getJson(assetPath: String): String =
	assets
		.open(assetPath)
		.bufferedReader()
		.use { it.readText() }