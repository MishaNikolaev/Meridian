package com.nmichail.meridian.core.fakenetwork

import okhttp3.Request

internal class FakeRequest(
	private val request: Request,
) {

	private companion object {
		const val GATEWAY_SEGMENTS = 2
	}

	val path = request.url.encodedPath.removePrefix("/api/gateway")

	fun segment(index: Int): String = request.url.pathSegments.getOrNull(index + GATEWAY_SEGMENTS).orEmpty()

	fun query(name: String): String = request.url.queryParameter(name).orEmpty()
}
