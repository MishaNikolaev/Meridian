package com.nmichail.meridian.features.search.presentation

import android.content.Context
import com.nmichail.meridian.core.di.ApplicationContext
import com.nmichail.meridian.core.network.error.presentation.ErrorDelegate
import com.nmichail.meridian.core.network.error.userMessage
import com.nmichail.meridian.core.presentation.BaseViewModel
import com.nmichail.meridian.features.contacts.domain.usecase.LoadContactsUseCase
import com.nmichail.meridian.features.contacts.domain.usecase.MatchContactsUseCase
import com.nmichail.meridian.features.search.domain.entity.SearchChat
import com.nmichail.meridian.features.search.domain.entity.SearchPerson
import com.nmichail.meridian.features.search.domain.entity.SearchResult
import com.nmichail.meridian.features.search.domain.usecase.FilterSearchChatsUseCase
import com.nmichail.meridian.features.search.domain.usecase.FilterSearchFilesUseCase
import com.nmichail.meridian.features.search.domain.usecase.FilterSearchMessagesUseCase
import com.nmichail.meridian.features.search.domain.usecase.FilterSearchPeopleUseCase
import com.nmichail.meridian.features.search.domain.usecase.ForgetRecentQueryUseCase
import com.nmichail.meridian.features.search.domain.usecase.ReadRecentQueriesUseCase
import com.nmichail.meridian.features.search.domain.usecase.RememberRecentQueryUseCase
import com.nmichail.meridian.shared.chat.domain.usecase.LoadChatsUseCase
import com.nmichail.meridian.shared.chat.domain.usecase.ReadChatsUseCase
import com.nmichail.meridian.shared.dateconverter.DateConverter
import com.nmichail.meridian.shared.organization.domain.usecase.ReadOrganizationMembersUseCase
import javax.inject.Inject

class SearchViewModel @Inject constructor(
	private val readRecentQueriesUseCase: ReadRecentQueriesUseCase,
	private val rememberRecentQueryUseCase: RememberRecentQueryUseCase,
	private val forgetRecentQueryUseCase: ForgetRecentQueryUseCase,
	private val readChatsUseCase: ReadChatsUseCase,
	private val loadChatsUseCase: LoadChatsUseCase,
	private val loadContactsUseCase: LoadContactsUseCase,
	private val readOrganizationMembersUseCase: ReadOrganizationMembersUseCase,
	private val matchContactsUseCase: MatchContactsUseCase,
	private val filterSearchPeopleUseCase: FilterSearchPeopleUseCase,
	private val filterSearchChatsUseCase: FilterSearchChatsUseCase,
	private val filterSearchMessagesUseCase: FilterSearchMessagesUseCase,
	private val filterSearchFilesUseCase: FilterSearchFilesUseCase,
	private val dateConverter: DateConverter,
	@param:ApplicationContext private val context: Context,
	private val errorDelegate: ErrorDelegate,
	private val router: SearchRouter,
) : BaseViewModel<SearchState, SearchIntent, Nothing>() {

	override fun initState(): SearchState = SearchState.Initial

	override fun applyIntent(intent: SearchIntent) {
		when (intent) {
			is SearchIntent.Load          -> handleLoad()
			is SearchIntent.ChangeQuery   -> handleChangeQuery(intent.query)
			is SearchIntent.ChangeSection -> handleChangeSection(intent.section)
			is SearchIntent.Submit        -> handleSubmit()
			is SearchIntent.OpenRecent    -> handleOpenRecent(intent.query)
			is SearchIntent.RemoveRecent  -> handleRemoveRecent(intent.query)
			is SearchIntent.OpenChat      -> handleOpenChat(intent)
			is SearchIntent.OpenPerson    -> handleOpenPerson(intent)
			is SearchIntent.NavigateBack  -> handleNavigateBack()
		}
	}

	private fun handleLoad() {
		if (state.value is SearchState.Content || state.value is SearchState.Loading) {
			return
		}
		setState(SearchState.Loading)
		launchTry {
			val persons = matchContactsUseCase(
				contacts = loadContactsUseCase(),
				members = readOrganizationMembersUseCase(),
			).map { contact ->
				contact.toSearchPerson()
			}
			val loadedChats = loadChatsUseCase()
			val chats = if (loadedChats.isNotEmpty()) {
				loadedChats
			} else {
				readChatsUseCase().orEmpty()
			}

			val searchChats = chats.map { chat ->
				chat.toSearchChat(persons, dateConverter, context)
			}
			val result = handleSearchResult(persons, searchChats, query = "").only(SearchSection.ALL)
			setState(
				SearchState.Content(
					query = "",
					section = SearchSection.ALL,
					recent = readRecentQueriesUseCase(),
					persons = persons,
					searchChats = searchChats,
					people = result.people,
					chats = result.chats,
					messages = result.messages,
					files = result.files,
				),
			)
		} catch ::handleLoadFailure
	}

	private fun handleLoadFailure(error: Exception) {
		errorDelegate.processNonBlockingError(error)
		setState(SearchState.Error(message = error.userMessage()))
	}

	private fun handleChangeQuery(query: String) {
		val current = state.value as? SearchState.Content ?: return
		val result = handleSearchResult(current.persons, current.searchChats, query).only(current.section)
		setState(
			current.copy(
				query = query,
				people = result.people,
				chats = result.chats,
				messages = result.messages,
				files = result.files,
			),
		)
	}

	private fun handleChangeSection(section: SearchSection) {
		val current = state.value as? SearchState.Content ?: return
		val result = handleSearchResult(current.persons, current.searchChats, current.query).only(section)
		setState(
			current.copy(
				section = section,
				people = result.people,
				chats = result.chats,
				messages = result.messages,
				files = result.files,
			),
		)
	}

	private fun handleSubmit() {
		val current = state.value as? SearchState.Content ?: return
		rememberRecentQueryUseCase(current.query)
		setState(current.copy(recent = readRecentQueriesUseCase()))
	}

	private fun handleOpenRecent(query: String) {
		val current = state.value as? SearchState.Content ?: return
		val result = handleSearchResult(current.persons, current.searchChats, query).only(current.section)
		setState(
			current.copy(
				query = query,
				people = result.people,
				chats = result.chats,
				messages = result.messages,
				files = result.files,
			),
		)
	}

	private fun handleRemoveRecent(query: String) {
		val current = state.value as? SearchState.Content ?: return
		forgetRecentQueryUseCase(query)
		setState(current.copy(recent = readRecentQueriesUseCase()))
	}

	private fun handleOpenChat(intent: SearchIntent.OpenChat) {
		val current = state.value as? SearchState.Content
		if (current != null) {
			rememberRecentQueryUseCase(current.query)
		}

		router.navigateToConversation(
			chatId = intent.chatId,
			title = intent.title,
			corporate = intent.corporate,
			personId = intent.personId,
		)
	}

	private fun handleOpenPerson(intent: SearchIntent.OpenPerson) {
		val current = state.value as? SearchState.Content
		if (current != null) {
			rememberRecentQueryUseCase(current.query)
		}

		if (intent.userId.isEmpty()) {
			router.navigateToAccount(
				id = intent.id,
				name = intent.name,
				phone = intent.phone,
				photo = intent.photo,
			)
			return
		}

		router.navigateToPerson(
			userId = intent.userId,
			corporate = intent.corporate,
		)
	}

	private fun handleNavigateBack() {
		val current = state.value as? SearchState.Content
		if (current != null) {
			rememberRecentQueryUseCase(current.query)
		}
		router.navigateBack()
	}

	private fun handleSearchResult(
		persons: List<SearchPerson>,
		searchChats: List<SearchChat>,
		query: String,
	): SearchResult {
		val query = query.trim()
		if (query.isEmpty()) {
			return SearchResult(
				people = recentPeople(persons, searchChats),
				chats = emptyList(),
				messages = emptyList(),
				files = emptyList(),
			)
		}

		return SearchResult(
			people = filterSearchPeopleUseCase(persons, query),
			chats = filterSearchChatsUseCase(searchChats, persons, query),
			messages = filterSearchMessagesUseCase(searchChats, query),
			files = filterSearchFilesUseCase(searchChats, query),
		)
	}
}