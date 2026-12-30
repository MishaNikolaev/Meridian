package com.nmichail.meridian.core.fakenetwork.models

data class MockResponse(
	val code: Int = 200,
	val body: String,
)

fun mockResponse(code: Int, body: String = ""): MockResponse {
	return MockResponse(code, body)
}