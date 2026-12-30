@file:Suppress("Filename")

package com.nmichail.meridian.core.fakenetwork

import android.content.Context
import com.nmichail.meridian.core.fakenetwork.extentions.create
import com.nmichail.meridian.core.fakenetwork.extentions.getJson
import com.nmichail.meridian.core.fakenetwork.extentions.notFound
import com.nmichail.meridian.core.fakenetwork.methods.deleteRoutes
import com.nmichail.meridian.core.fakenetwork.methods.getRoutes
import com.nmichail.meridian.core.fakenetwork.methods.patchRoutes
import com.nmichail.meridian.core.fakenetwork.methods.postRoutes
import com.nmichail.meridian.core.fakenetwork.methods.putRoutes
import okhttp3.Interceptor
import okhttp3.Protocol
import okhttp3.Response

internal const val LOG_TAG = "FakeServerLog"

private const val GET = "GET"
private const val POST = "POST"
private const val PATCH = "PATCH"
private const val PUT = "PUT"
private const val DELETE = "DELETE"

internal const val CONTENT_TYPE = "content-type"
internal const val MEDIA_TYPE_JSON = "application/json"

class FakeServerInterceptor internal constructor(
	private val readFixture: (Int) -> String,
) : Interceptor {
	constructor(context: Context) : this(context::getJson)

	private val routes = mapOf(
		GET to getRoutes(),
		POST to postRoutes(),
		PATCH to patchRoutes(),
		PUT to putRoutes(),
		DELETE to deleteRoutes(),
	)

	override fun intercept(chain: Interceptor.Chain): Response {
		val request = chain.request()
		val override = FakeServerResponses.takeNextResponse(
			method = request.method,
			path = request.url.encodedPath,
			query = request.url.encodedQuery,
		)
		if (override != null) {
			return Response.Builder()
				.request(request)
				.protocol(Protocol.HTTP_2)
				.header(CONTENT_TYPE, MEDIA_TYPE_JSON)
				.create(code = override.code, description = "Мок ${request.method} ${request.url.encodedPath}", body = override.body)
				.build()
		}

		val fakeRequest = FakeRequest(request)
		val result = routes[request.method]
			?.firstOrNull { route -> route.matches(fakeRequest.path) }
			?.respond?.invoke(fakeRequest)
			?: notFound()

		return Response.Builder()
			.request(request)
			.protocol(Protocol.HTTP_2)
			.header(CONTENT_TYPE, MEDIA_TYPE_JSON)
			.create(result, readFixture)
			.build()
	}
}
