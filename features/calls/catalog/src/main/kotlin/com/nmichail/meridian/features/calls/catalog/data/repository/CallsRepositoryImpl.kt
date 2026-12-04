package com.nmichail.meridian.features.calls.catalog.data.repository

import android.content.Context
import androidx.core.content.edit
import com.nmichail.meridian.core.di.ApplicationContext
import com.nmichail.meridian.core.network.config.NetworkConfig
import com.nmichail.meridian.features.calls.catalog.data.api.CallsApi
import com.nmichail.meridian.features.calls.catalog.data.mapper.toRecord
import com.nmichail.meridian.features.calls.catalog.data.model.FinishedConferenceDto
import com.nmichail.meridian.features.calls.catalog.domain.entity.CallRelay
import com.nmichail.meridian.features.calls.catalog.domain.entity.CallRecord
import com.nmichail.meridian.features.calls.catalog.domain.repository.CallsRepository
import com.nmichail.meridian.features.calls.conference.domain.entity.FinishedConference
import com.nmichail.meridian.shared.chat.domain.entity.Chat
import com.nmichail.meridian.shared.chat.domain.usecase.ReadChatUseCase
import javax.inject.Inject
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

class CallsRepositoryImpl @Inject constructor(
	@ApplicationContext context: Context,
	private val json: Json,
	private val calls: CallsApi,
	private val readChatUseCase: ReadChatUseCase,
	private val networkConfig: NetworkConfig,
) : CallsRepository {

	private companion object {
		const val PREFERENCES = "meridian_conferences"
		const val KEY = "finished_"
	}

	private val preferences = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)

	override suspend fun loadCallIce(): CallRelay {
		val ice = calls.loadCallIce()
		return CallRelay(
			stunServer = ice.stunUrl.withHost(),
			turnServer = ice.turnUrl.withHost(),
			username = ice.turnUsername,
			password = ice.turnPassword,
		)
	}

	override suspend fun loadCalls(): List<CallRecord> {
		val chats = mutableMapOf<String, Chat>()

		return calls.loadCalls().items.map { item ->
			val chat = chats.getOrPut(item.chatId) {
				readChatUseCase(item.chatId)
			}
			item.toRecord(chat)
		}
	}

	override fun readFinished(userId: String): List<FinishedConference> {
		val raw = preferences.getString(KEY + userId, null) ?: return emptyList()
		val conferences = try {
			json.decodeFromString<List<FinishedConferenceDto>>(raw)
		} catch (_: SerializationException) {
			return emptyList()
		}
		return conferences.map { item ->
			FinishedConference(
				title = item.title,
				participants = item.participants,
				startedAt = item.startedAt,
				endedAt = item.endedAt,
				photoId = item.photoId,
				faces = item.faces,
			)
		}
	}

	override fun saveFinished(userId: String, items: List<FinishedConference>) {
		val raw = json.encodeToString(items.map { item ->
			FinishedConferenceDto(
				title = item.title,
				participants = item.participants,
				startedAt = item.startedAt,
				endedAt = item.endedAt,
				photoId = item.photoId,
				faces = item.faces,
			)
		})
		preferences.edit { putString(KEY + userId, raw) }
	}

	private fun String.withHost(): String =
		replace(Regex("localhost|127\\.0\\.0\\.1"), networkConfig.host)
}