package com.nmichail.meridian.core.fakenetwork.extentions

import androidx.annotation.RawRes
import com.nmichail.meridian.core.fakenetwork.MEDIA_TYPE_JSON
import java.net.HttpURLConnection.HTTP_CREATED
import java.net.HttpURLConnection.HTTP_NOT_FOUND
import java.net.HttpURLConnection.HTTP_NO_CONTENT
import java.net.HttpURLConnection.HTTP_OK
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody

internal fun Response.Builder.create(code: Int = HTTP_OK, description: String, body: String = "") =
	code(code)
		.message(description)
		.body(body.toResponseBody(MEDIA_TYPE_JSON.toMediaTypeOrNull()))

internal fun Response.Builder.create(
	response: FakeResponse,
	readFixture: (Int) -> String,
): Response.Builder = create(
	code = response.code,
	description = response.description,
	body = response.res?.let(readFixture) ?: response.body.orEmpty(),
)

internal fun Response.Builder.error404(): Response.Builder {
	val response = notFound()

	return create(
		code = response.code,
		description = response.description,
		body = response.body.orEmpty(),
	)
}

internal fun ok(@RawRes resource: Int) = FakeResponse(
	description = "OK",
	res = resource,
)

internal fun created(@RawRes resource: Int) = FakeResponse(
	code = HTTP_CREATED,
	description = "Created",
	res = resource,
)

internal fun noContent() = FakeResponse(
	code = HTTP_NO_CONTENT,
	description = "No Content",
)

internal fun notFound(code: String = "NOT_FOUND") = FakeResponse(
	code = HTTP_NOT_FOUND,
	description = "Not Found",
	body = errorBody(
		code = code,
		message = "Запись не найдена в тестовых данных",
	),
)
