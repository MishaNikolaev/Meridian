package com.nmichail.meridian.core.fakenetwork.extentions

import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.put

internal fun JsonObject.text(name: String): String = (get(name) as? JsonPrimitive)?.contentOrNull.orEmpty()

internal fun errorBody(code: String, message: String): String = buildJsonObject {
	put("code", code)
	put("message", message)
}.toString()
