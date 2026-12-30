package com.nmichail.meridian.features.search.presentation

import com.arkivanov.mvikotlin.core.store.Reducer
import com.arkivanov.mvikotlin.core.store.Store
import com.arkivanov.mvikotlin.core.store.StoreFactory
import com.arkivanov.mvikotlin.logging.store.LoggingStoreFactory
import com.nmichail.meridian.component.photopicker.domain.usecase.LoadPhotoUseCase
import com.nmichail.meridian.core.network.error.presentation.ErrorDelegate
import com.nmichail.meridian.core.network.error.userMessage
import com.nmichail.meridian.core.presentation.BaseExecutor
import com.nmichail.meridian.features.search.domain.entity.SearchFile
import com.nmichail.meridian.features.search.domain.entity.SearchMessage
import com.nmichail.meridian.features.search.domain.entity.SearchResult
import com.nmichail.meridian.features.search.domain.usecase.FilterSearchChatsUseCase
import com.nmichail.meridian.features.search.domain.usecase.FilterSearchFilesUseCase
import com.nmichail.meridian.features.search.domain.usecase.FilterSearchMessagesUseCase
import com.nmichail.meridian.features.search.domain.usecase.FilterSearchPeopleUseCase
import com.nmichail.meridian.features.search.domain.usecase.ForgetRecentQueryUseCase
import com.nmichail.meridian.features.search.domain.usecase.ReadRecentQueriesUseCase
import com.nmichail.meridian.features.search.domain.usecase.RememberRecentQueryUseCase
import com.nmichail.meridian.features.search.presentation.SearchStore.Intent
import com.nmichail.meridian.features.search.presentation.SearchStore.Label
import com.nmichail.meridian.features.search.presentation.SearchStore.State
import com.nmichail.meridian.shared.chat.domain.entity.Chat
import com.nmichail.meridian.shared.chat.domain.entity.ChatType
import com.nmichail.meridian.shared.chat.domain.usecase.LoadChatsUseCase
import com.nmichail.meridian.shared.chat.domain.usecase.ReadChatsUseCase
import com.nmichail.meridian.shared.contacts.domain.entity.Contact
import com.nmichail.meridian.shared.contacts.domain.usecase.LoadContactsUseCase
import com.nmichail.meridian.shared.contacts.domain.usecase.MatchContactsUseCase
import com.nmichail.meridian.shared.organization.domain.usecase.ReadOrganizationMembersUseCase
import javax.inject.Inject

class SearchStoreFactory @Inject constructor(
	private val storeFactory: StoreFactory,
	private val readRecentQueriesUseCase: ReadRecentQueriesUseCase,
	private val rememberRecentQueryUseCase: RememberRecentQueryUseCase,
	private val forgetRecentQueryUseCase: ForgetRecentQueryUseCase,
	private val readChatsUseCase: ReadChatsUseCase,
	private val loadChatsUseCase: LoadChatsUseCase,
	private val loadPhotoUseCase: LoadPhotoUseCase,
	private val loadContactsUseCase: LoadContactsUseCase,
	private val readOrganizationMembersUseCase: ReadOrganizationMembersUseCase,
	private val matchContactsUseCase: MatchContactsUseCase,
	private val filterSearchPeopleUseCase: FilterSearchPeopleUseCase,
	private val filterSearchChatsUseCase: FilterSearchChatsUseCase,
	private val filterSearchMessagesUseCase: FilterSearchMessagesUseCase,
	private val filterSearchFilesUseCase: FilterSearchFilesUseCase,
	private val errorDelegate: ErrorDelegate,
) {

	internal fun create(): SearchStore =
		object : SearchStore, Store<Intent, State, Label> by LoggingStoreFactory(storeFactory).create(
			name = "SearchStore",
			initialState = State.Initial,
			executorFactory = {
				ExecutorImpl(
					readRecentQueriesUseCase = readRecentQueriesUseCase,
					rememberRecentQueryUseCase = rememberRecentQueryUseCase,
					forgetRecentQueryUseCase = forgetRecentQueryUseCase,
					readChatsUseCase = readChatsUseCase,
					loadChatsUseCase = loadChatsUseCase,
					loadPhotoUseCase = loadPhotoUseCase,
					loadContactsUseCase = loadContactsUseCase,
					readOrganizationMembersUseCase = readOrganizationMembersUseCase,
					matchContactsUseCase = matchContactsUseCase,
					filterSearchPeopleUseCase = filterSearchPeopleUseCase,
					filterSearchChatsUseCase = filterSearchChatsUseCase,
					filterSearchMessagesUseCase = filterSearchMessagesUseCase,
					filterSearchFilesUseCase = filterSearchFilesUseCase,
					errorDelegate = errorDelegate,
				)
			},
			reducer = ReducerImpl,
		) {}

	private sealed interface Action

	private sealed interface Msg {
		data object Loading : Msg

		data class Loaded(
			val query: String,
			val section: SearchSection,
			val recent: List<String>,
			val persons: List<Contact>,
			val searchChats: List<Chat>,
			val people: List<Contact>,
			val chats: List<Chat>,
			val messages: List<SearchMessage>,
			val files: List<SearchFile>,
			val photoId: Map<String, String>,
		) : Msg

		data class LoadFailed(
			val message: Int,
		) : Msg

		data class ContentChanged(
			val query: String,
			val section: SearchSection,
			val recent: List<String>,
			val persons: List<Contact>,
			val searchChats: List<Chat>,
			val people: List<Contact>,
			val chats: List<Chat>,
			val messages: List<SearchMessage>,
			val files: List<SearchFile>,
			val photoId: Map<String, String>,
		) : Msg
	}

	private class ExecutorImpl(
		private val readRecentQueriesUseCase: ReadRecentQueriesUseCase,
		private val rememberRecentQueryUseCase: RememberRecentQueryUseCase,
		private val forgetRecentQueryUseCase: ForgetRecentQueryUseCase,
		private val readChatsUseCase: ReadChatsUseCase,
		private val loadChatsUseCase: LoadChatsUseCase,
		private val loadPhotoUseCase: LoadPhotoUseCase,
		private val loadContactsUseCase: LoadContactsUseCase,
		private val readOrganizationMembersUseCase: ReadOrganizationMembersUseCase,
		private val matchContactsUseCase: MatchContactsUseCase,
		private val filterSearchPeopleUseCase: FilterSearchPeopleUseCase,
		private val filterSearchChatsUseCase: FilterSearchChatsUseCase,
		private val filterSearchMessagesUseCase: FilterSearchMessagesUseCase,
		private val filterSearchFilesUseCase: FilterSearchFilesUseCase,
		private val errorDelegate: ErrorDelegate,
	) : BaseExecutor<Intent, Action, State, Msg, Label>() {

		override fun executeIntent(intent: Intent) {
			when (intent) {
				is Intent.Load          -> handleLoad()
				is Intent.LoadPhoto     -> handleLoadPhoto(intent.userId)
				is Intent.ChangeQuery   -> handleChangeQuery(intent.query)
				is Intent.ChangeSection -> handleChangeSection(intent.section)
				is Intent.Submit        -> handleSubmit()
				is Intent.OpenRecent    -> handleOpenRecent(intent.query)
				is Intent.RemoveRecent  -> handleRemoveRecent(intent.query)
				is Intent.OpenChat      -> handleOpenChat(intent)
				is Intent.OpenPerson    -> handleOpenPerson(intent)
				is Intent.NavigateBack  -> handleNavigateBack()
			}
		}

		private fun handleLoad() {
			if (state() is State.Content || state() is State.Loading) {
				return
			}

			dispatch(Msg.Loading)

			launchSafe {
				val persons = matchContactsUseCase(
					contacts = loadContactsUseCase(),
					members = readOrganizationMembersUseCase(),
				)
				val loadedChats = loadChatsUseCase()
				val chats = loadedChats.ifEmpty {
					readChatsUseCase().orEmpty()
				}

				val result = handleSearchResult(
					persons,
					chats, query = ""
				)

				dispatch(
					Msg.Loaded(
						query = "",
						section = SearchSection.ALL,
						recent = readRecentQueriesUseCase(),
						persons = persons,
						searchChats = chats,
						people = result.people,
						chats = result.chats,
						messages = result.messages,
						files = result.files,
						photoId = chats.filter { chat ->
							chat.type == ChatType.DIRECT && !chat.personId.isNullOrEmpty() && chat.photoId.isNotEmpty()
						}.associate { chat -> chat.personId.orEmpty() to chat.photoId },
					),
				)
			} catch ::handleLoadFailure
		}

		private fun handleLoadPhoto(userId: String) {
			val current = state() as? State.Content ?: return
			if (userId in current.photoId) {
				return
			}

			dispatch(
				Msg.ContentChanged(
					query = current.query,
					section = current.section,
					recent = current.recent,
					persons = current.persons,
					searchChats = current.searchChats,
					people = current.people,
					chats = current.chats,
					messages = current.messages,
					files = current.files,
					photoId = current.photoId + (userId to ""),
				),
			)

			launchSafe {
				handlePhotoResult(
					userId,
					loadPhotoUseCase(userId)?.photoId
				)
			} catch {
				handlePhotoResult(userId, null)
			}
		}

		private fun handlePhotoResult(userId: String, photoId: String?) {
			val current = state() as? State.Content ?: return
			val photos = if (photoId == null) {
				current.photoId - userId
			} else {
				current.photoId + (userId to photoId)
			}
			dispatch(
				Msg.ContentChanged(
					query = current.query,
					section = current.section,
					recent = current.recent,
					persons = current.persons,
					searchChats = current.searchChats,
					people = current.people,
					chats = current.chats,
					messages = current.messages,
					files = current.files,
					photoId = photos,
				),
			)
		}

		private fun handleLoadFailure(error: Exception) {
			errorDelegate.processNonBlockingError(error)
			dispatch(
				Msg.LoadFailed(
					message = error.userMessage(),
				),
			)
		}

		private fun handleChangeQuery(query: String) {
			val current = state() as? State.Content ?: return
			val result = handleSearchResult(current.persons, current.searchChats, query)
			dispatch(
				Msg.ContentChanged(
					query = query,
					section = current.section,
					recent = current.recent,
					persons = current.persons,
					searchChats = current.searchChats,
					people = result.people,
					chats = result.chats,
					messages = result.messages,
					files = result.files,
					photoId = current.photoId,
				),
			)
		}

		private fun handleChangeSection(section: SearchSection) {
			val current = state() as? State.Content ?: return
			dispatch(
				Msg.ContentChanged(
					query = current.query,
					section = section,
					recent = current.recent,
					persons = current.persons,
					searchChats = current.searchChats,
					people = current.people,
					chats = current.chats,
					messages = current.messages,
					files = current.files,
					photoId = current.photoId,
				),
			)
		}

		private fun handleSubmit() {
			val current = state() as? State.Content ?: return
			rememberRecentQueryUseCase(current.query)
			dispatch(
				Msg.ContentChanged(
					query = current.query,
					section = current.section,
					recent = readRecentQueriesUseCase(),
					persons = current.persons,
					searchChats = current.searchChats,
					people = current.people,
					chats = current.chats,
					messages = current.messages,
					files = current.files,
					photoId = current.photoId,
				),
			)
		}

		private fun handleOpenRecent(query: String) {
			val current = state() as? State.Content ?: return
			val result = handleSearchResult(current.persons, current.searchChats, query)
			dispatch(
				Msg.ContentChanged(
					query = query,
					section = current.section,
					recent = current.recent,
					persons = current.persons,
					searchChats = current.searchChats,
					people = result.people,
					chats = result.chats,
					messages = result.messages,
					files = result.files,
					photoId = current.photoId,
				),
			)
		}

		private fun handleRemoveRecent(query: String) {
			val current = state() as? State.Content ?: return
			forgetRecentQueryUseCase(query)
			dispatch(
				Msg.ContentChanged(
					query = current.query,
					section = current.section,
					recent = readRecentQueriesUseCase(),
					persons = current.persons,
					searchChats = current.searchChats,
					people = current.people,
					chats = current.chats,
					messages = current.messages,
					files = current.files,
					photoId = current.photoId,
				),
			)
		}

		private fun handleOpenChat(intent: Intent.OpenChat) {
			handleRememberQuery()
			handleNavigateToConversation(intent)
		}

		private fun handleOpenPerson(intent: Intent.OpenPerson) {
			handleRememberQuery()

			if (intent.userId.isEmpty()) {
				handleNavigateToAccount(intent)
				return
			}

			handleNavigateToPerson(intent)
		}

		private fun handleNavigateBack() {
			handleRememberQuery()
			publish(Label.NavigateBack)
		}

		private fun handleRememberQuery() {
			val current = state() as? State.Content ?: return
			rememberRecentQueryUseCase(current.query)
		}

		private fun handleNavigateToConversation(intent: Intent.OpenChat) {
			publish(
				Label.NavigateToConversation(
					chatId = intent.chatId,
					title = intent.title,
					corporate = intent.corporate,
					personId = intent.personId,
				),
			)
		}

		private fun handleNavigateToPerson(intent: Intent.OpenPerson) {
			publish(
				Label.NavigateToPerson(
					userId = intent.userId,
					corporate = intent.corporate,
				),
			)
		}

		private fun handleNavigateToAccount(intent: Intent.OpenPerson) {
			publish(
				Label.NavigateToAccount(
					id = intent.id,
					name = intent.name,
					phone = intent.phone,
					photo = intent.photo,
				),
			)
		}

		private fun handleSearchResult(
			persons: List<Contact>,
			chats: List<Chat>,
			query: String,
		): SearchResult {
			val query = query.trim()
			if (query.isEmpty()) {
				return SearchResult(
					people = handleRecentPeople(persons, chats),
					chats = emptyList(),
					messages = emptyList(),
					files = emptyList(),
				)
			}

			return SearchResult(
				people = filterSearchPeopleUseCase(persons, query),
				chats = filterSearchChatsUseCase(chats, persons, query),
				messages = filterSearchMessagesUseCase(chats, query),
				files = filterSearchFilesUseCase(chats, query),
			)
		}

		private fun handleRecentPeople(
			persons: List<Contact>,
			chats: List<Chat>,
		): List<Contact> {
			val people = persons.associateBy { person -> person.userId }
			val fromChats = chats.filter { chat ->
				chat.type == ChatType.DIRECT && !chat.personId.isNullOrEmpty()
			}.distinctBy { chat ->
				chat.personId
			}.map { chat ->
				val personId = chat.personId.orEmpty()
				val person = people[personId]

				Contact(
					id = person?.id ?: personId,
					name = person?.name?.takeIf { name ->
						name.isNotBlank()
					} ?: chat.title,
					company = person?.company.orEmpty(),
					title = person?.title.orEmpty(),
					userId = personId,
					subtitle = person?.subtitle.orEmpty(),
					corporate = person?.corporate ?: chat.corporate,
					photo = person?.photo.orEmpty(),
					phone = person?.phone.orEmpty(),
				)
			}

			if (fromChats.isNotEmpty()) {
				return fromChats
			}

			return persons.filter { person ->
				person.corporate && person.userId.isNotEmpty()
			}
		}
	}

	private object ReducerImpl : Reducer<State, Msg> {

		override fun State.reduce(msg: Msg): State =
			when (msg) {
				Msg.Loading           -> State.Loading

				is Msg.Loaded         -> State.Content(
					query = msg.query,
					section = msg.section,
					recent = msg.recent,
					persons = msg.persons,
					searchChats = msg.searchChats,
					people = msg.people,
					chats = msg.chats,
					messages = msg.messages,
					files = msg.files,
					photoId = msg.photoId,
				)

				is Msg.LoadFailed     -> State.Error(message = msg.message)

				is Msg.ContentChanged -> State.Content(
					query = msg.query,
					section = msg.section,
					recent = msg.recent,
					persons = msg.persons,
					searchChats = msg.searchChats,
					people = msg.people,
					chats = msg.chats,
					messages = msg.messages,
					files = msg.files,
					photoId = msg.photoId,
				)
			}
	}
}