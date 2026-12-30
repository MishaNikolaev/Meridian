package com.nmichail.meridian.core.fakenetwork.models

data class ParsedRequest(
	val method: String,
	val path: String,
	val query: String?,
)