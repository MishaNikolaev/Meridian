package com.nmichail.meridian.core.fakenetwork

import com.nmichail.meridian.core.fakenetwork.extentions.text
import com.nmichail.meridian.core.fakenetwork.models.MockResponse
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import com.nmichail.meridian.core.fakenetwork.providers.fakeProvideOkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.io.File
import java.net.HttpURLConnection.HTTP_NOT_FOUND
import java.net.HttpURLConnection.HTTP_OK

class FakeServerInterceptorTest {
	private val raw = File("src/main/res/raw")
	private val fakeServer = FakeServerInterceptor { resourceId ->
		rawFile(resourceId).readText()
	}
	private val client = fakeProvideOkHttpClient(listOf(fakeServer))

	@AfterEach
	fun tearDown() {
		FakeServerResponses.clear()
	}

	@Test
	fun `load calls with query EXPECT empty next page`() {
		val request = Request.Builder().url("http://meridian.invalid/api/gateway/calls?cursor=2").build()

		val calls = client.newCall(request).execute().use { response ->
			Json.parseToJsonElement(response.body!!.string()).jsonObject.getValue("items").jsonArray
		}

		assertEquals(0, calls.size)
	}

	@Test
	fun `load calls EXPECT missed call list`() {
		val request = Request.Builder().url("http://meridian.invalid/api/gateway/calls").build()

		val calls = client.newCall(request).execute().use { response ->
			Json.parseToJsonElement(response.body!!.string()).jsonObject.getValue("items").jsonArray
		}

		assertEquals("MISSED", calls.first().jsonObject.text("participation"))
	}

	@Test
	fun `join catalog channel EXPECT success for fixture chat`() {
		val request = Request.Builder()
			.url("http://meridian.invalid/api/gateway/catalog/c1000001-0001-4000-8000-000000000001/join")
			.post("".toRequestBody())
			.build()

		val status = client.newCall(request).execute().use { response -> response.code }

		assertEquals(HTTP_OK, status)
	}

	@Test
	fun `join catalog channel EXPECT catalog fixture unchanged`() {
		val chatId = "c1000003-0001-4000-8000-000000000003"
		val join = Request.Builder()
			.url("http://meridian.invalid/api/gateway/catalog/$chatId/join")
			.post("".toRequestBody())
			.build()
		client.newCall(join).execute().close()
		val request = Request.Builder().url("http://meridian.invalid/api/gateway/catalog").build()

		val channel = client.newCall(request).execute().use { response ->
			Json.parseToJsonElement(response.body!!.string()).jsonArray
				.map { item -> item.jsonObject }
				.first { item -> item.text("chatId") == chatId }
		}

		assertEquals("false", channel.text("joined"))
	}

	@Test
	fun `request unknown endpoint EXPECT fake not found`() {
		val request = Request.Builder().url("http://meridian.invalid/api/gateway/unknown").build()

		val status = client.newCall(request).execute().use { response -> response.code }

		assertEquals(HTTP_NOT_FOUND, status)
	}

	@Test
	fun `load chats EXPECT external chat`() {
		val request = Request.Builder().url("http://meridian.invalid/api/gateway/chats").build()

		val chats = client.newCall(request).execute().use { response ->
			Json.parseToJsonElement(response.body!!.string()).jsonObject.getValue("items").jsonArray
		}

		assertEquals("false", chats.map { item -> item.jsonObject }.first { item ->
			item.text("chatId") == "20000000-0000-4000-8000-000000000007"
		}.text("corporate"))
	}

	@Test
	fun `load chat messages EXPECT seeded preview`() {
		val request = Request.Builder()
			.url("http://meridian.invalid/api/gateway/chats/20000000-0000-4000-8000-000000000001/messages")
			.build()

		val messages = client.newCall(request).execute().use { response ->
			Json.parseToJsonElement(response.body!!.string()).jsonObject.getValue("items").jsonArray
		}

		assertEquals("50000000-0000-4000-8000-000000000001", messages.first().jsonObject.text("messageId"))
	}

	@Test
	fun `load organization members EXPECT employees only`() {
		val request = Request.Builder().url("http://meridian.invalid/api/gateway/organization/members").build()

		val members = client.newCall(request).execute().use { response ->
			Json.parseToJsonElement(response.body!!.string()).jsonArray
		}

		assertEquals(7, members.size)
	}

	@Test
	fun `match jira epic EXPECT payments epic for group title`() {
		val request = Request.Builder()
			.url("http://meridian.invalid/api/gateway/jira/epics/match?title=JAS-0007%20Главный%20экран%20со%20списком%20платежей")
			.build()

		val epic = client.newCall(request).execute().use { response ->
			Json.parseToJsonElement(response.body!!.string()).jsonArray.first().jsonObject
		}

		assertEquals("JAS-7", epic.text("key"))
	}

	@Test
	fun `load jira plan EXPECT registration tasks`() {
		val request = Request.Builder()
			.url("http://meridian.invalid/api/gateway/jira/epics/JAS-1/plan")
			.build()

		val plan = client.newCall(request).execute().use { response ->
			Json.parseToJsonElement(response.body!!.string()).jsonArray
		}

		assertEquals("JAS-2", plan[1].jsonObject.text("key"))
	}

	@Test
	fun `search users EXPECT matching fixture`() {
		val request = Request.Builder()
			.url("http://meridian.invalid/api/gateway/users?query=анна")
			.build()

		val users = client.newCall(request).execute().use { response ->
			Json.parseToJsonElement(response.body!!.string()).jsonArray
		}

		assertEquals("Анна Волкова", users.first().jsonObject.text("displayName"))
	}

	@Test
	fun `override profile EXPECT registered body`() {
		FakeServerResponses.replyExact(
			method = "GET",
			path = "/api/gateway/profile",
			responses = listOf(MockResponse(body = """{"displayName":"Тест"}""")),
		)
		val request = Request.Builder().url("http://meridian.invalid/api/gateway/profile").build()

		val name = client.newCall(request).execute().use { response ->
			Json.parseToJsonElement(response.body!!.string()).jsonObject.text("displayName")
		}

		assertEquals("Тест", name)
	}

	@Test
	fun `load recording EXPECT fake not found`() {
		val request = Request.Builder()
			.url("http://meridian.invalid/api/gateway/recordings/rec-1/audio")
			.build()

		val status = client.newCall(request).execute().use { response -> response.code }

		assertEquals(HTTP_NOT_FOUND, status)
	}

	private fun rawFile(resourceId: Int): File {
		val name = R.raw::class.java.fields.first { field -> field.getInt(null) == resourceId }.name
		return raw.listFiles()!!.first { file -> file.nameWithoutExtension == name }
	}
}
