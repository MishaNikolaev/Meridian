package com.nmichail.meridian.features.search.presentation

import android.content.Context
import com.nmichail.meridian.component.photopicker.domain.entity.PersonPhoto
import com.nmichail.meridian.component.photopicker.domain.usecase.LoadPhotoUseCase
import com.nmichail.meridian.core.network.R
import com.nmichail.meridian.core.network.error.presentation.ErrorDelegate
import com.nmichail.meridian.features.contacts.domain.usecase.LoadContactsUseCase
import com.nmichail.meridian.features.contacts.domain.usecase.MatchContactsUseCase
import com.nmichail.meridian.features.search.domain.entity.SearchChat
import com.nmichail.meridian.features.search.domain.entity.SearchPerson
import com.nmichail.meridian.features.search.domain.usecase.FilterSearchChatsUseCase
import com.nmichail.meridian.features.search.domain.usecase.FilterSearchFilesUseCase
import com.nmichail.meridian.features.search.domain.usecase.FilterSearchMessagesUseCase
import com.nmichail.meridian.features.search.domain.usecase.FilterSearchPeopleUseCase
import com.nmichail.meridian.features.search.domain.usecase.ForgetRecentQueryUseCase
import com.nmichail.meridian.features.search.domain.usecase.ReadRecentQueriesUseCase
import com.nmichail.meridian.features.search.domain.usecase.RememberRecentQueryUseCase
import com.nmichail.meridian.shared.chat.domain.entity.Chat
import com.nmichail.meridian.shared.chat.domain.entity.ChatType
import com.nmichail.meridian.shared.chat.domain.usecase.LoadChatsUseCase
import com.nmichail.meridian.shared.chat.domain.usecase.ReadChatsUseCase
import com.nmichail.meridian.shared.dateconverter.DateConverterImpl
import com.nmichail.meridian.shared.organization.domain.usecase.ReadOrganizationMembersUseCase
import com.nmichail.meridian.testutils.InstantExecutorExtension
import com.nmichail.meridian.testutils.TestCoroutineExtension
import com.nmichail.meridian.testutils.doThrowSafe
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@ExtendWith(TestCoroutineExtension::class, InstantExecutorExtension::class)
class SearchViewModelTest {

	private val readRecentQueriesUseCase: ReadRecentQueriesUseCase = mock()
	private val rememberRecentQueryUseCase: RememberRecentQueryUseCase = mock()
	private val forgetRecentQueryUseCase: ForgetRecentQueryUseCase = mock()
	private val readChatsUseCase: ReadChatsUseCase = mock()
	private val loadChatsUseCase: LoadChatsUseCase = mock()
	private val loadPhotoUseCase: LoadPhotoUseCase = mock()
	private val loadContactsUseCase: LoadContactsUseCase = mock()
	private val readOrganizationMembersUseCase: ReadOrganizationMembersUseCase = mock()
	private val context: Context = mock()
	private val errorDelegate: ErrorDelegate = mock()
	private val router: SearchRouter = mock()
	private val direct = Chat(
		id = "chat",
		type = ChatType.DIRECT,
		title = "Анна",
		preview = "макет",
		fileId = "",
		fileName = "",
		fileType = "",
		sentAt = null,
		unread = 0,
		corporate = true,
		mentioned = false,
		personId = "anna",
		discussionRoot = null,
		discussionText = null,
		discussionComment = null,
		discussionSentAt = null,
		photoId = "",
	)
	private val group = direct.copy(id = "group", type = ChatType.GROUP, title = "Команда", personId = null, photoId = "group-photo")
	private val personPhoto = PersonPhoto(name = "Анна", photoId = "person-photo")
	private val personPhotoId = mapOf("anna" to personPhoto.photoId)
	private val person = SearchPerson(
		id = "anna",
		userId = "anna",
		name = "Анна",
		photo = "",
		subtitle = "",
		corporate = true,
		phone = "",
	)
	private val viewModel = SearchViewModel(
		readRecentQueriesUseCase = readRecentQueriesUseCase,
		rememberRecentQueryUseCase = rememberRecentQueryUseCase,
		forgetRecentQueryUseCase = forgetRecentQueryUseCase,
		readChatsUseCase = readChatsUseCase,
		loadChatsUseCase = loadChatsUseCase,
		loadPhotoUseCase = loadPhotoUseCase,
		loadContactsUseCase = loadContactsUseCase,
		readOrganizationMembersUseCase = readOrganizationMembersUseCase,
		matchContactsUseCase = MatchContactsUseCase(),
		filterSearchPeopleUseCase = FilterSearchPeopleUseCase(),
		filterSearchChatsUseCase = FilterSearchChatsUseCase(),
		filterSearchMessagesUseCase = FilterSearchMessagesUseCase(),
		filterSearchFilesUseCase = FilterSearchFilesUseCase(),
		dateConverter = DateConverterImpl(),
		context = context,
		errorDelegate = errorDelegate,
		router = router,
	)

	@Test
	fun `load EXPECT recent queries`() = runTest {
		whenever(loadChatsUseCase.invoke()) doReturn emptyList()
		whenever(readChatsUseCase.invoke()) doReturn emptyList()
		whenever(loadContactsUseCase.invoke()) doReturn emptyList()
		whenever(readOrganizationMembersUseCase.invoke()) doReturn emptyList()
		whenever(readRecentQueriesUseCase.invoke()) doReturn listOf("пуши")

		viewModel.applyIntent(SearchIntent.Load)

		assertEquals(
			SearchState.Content(
				query = "",
				section = SearchSection.ALL,
				recent = listOf("пуши"),
				persons = emptyList(),
				searchChats = emptyList(),
				people = emptyList(),
				chats = emptyList(),
				messages = emptyList(),
				files = emptyList(),
				photoId = emptyMap(),
			),
			viewModel.state.value,
		)
	}

	@Test
	fun `load failed EXPECT error`() = runTest {
		whenever(loadChatsUseCase.invoke()) doReturn emptyList()
		whenever(readChatsUseCase.invoke()) doThrowSafe RuntimeException()
		whenever(loadContactsUseCase.invoke()) doReturn emptyList()
		whenever(readOrganizationMembersUseCase.invoke()) doReturn emptyList()
		whenever(readRecentQueriesUseCase.invoke()) doReturn emptyList()

		viewModel.applyIntent(SearchIntent.Load)

		assertEquals(SearchState.Error(message = R.string.error_unknown), viewModel.state.value)
	}

	@Test
	fun `load EXPECT recent person`() = runTest {
		whenever(loadChatsUseCase.invoke()) doReturn emptyList()
		whenever(readChatsUseCase.invoke()) doReturn listOf(direct)
		whenever(loadContactsUseCase.invoke()) doReturn emptyList()
		whenever(readOrganizationMembersUseCase.invoke()) doReturn emptyList()
		whenever(readRecentQueriesUseCase.invoke()) doReturn emptyList()

		viewModel.applyIntent(SearchIntent.Load)

		assertEquals(listOf(person), (viewModel.state.value as SearchState.Content).people)
	}

	@Test
	fun `query EXPECT group photo in chat result`() = runTest {
		whenever(loadChatsUseCase.invoke()) doReturn listOf(group)
		whenever(loadContactsUseCase.invoke()) doReturn emptyList()
		whenever(readOrganizationMembersUseCase.invoke()) doReturn emptyList()
		whenever(readRecentQueriesUseCase.invoke()) doReturn emptyList()
		viewModel.applyIntent(SearchIntent.Load)

		viewModel.applyIntent(SearchIntent.ChangeQuery(query = "Команда"))

		val content = viewModel.state.value as SearchState.Content
		assertEquals(group.photoId, content.chats.single().photoId)
	}

	@Test
	fun `load person photo EXPECT photo in state`() = runTest {
		whenever(loadChatsUseCase.invoke()) doReturn listOf(direct)
		whenever(loadContactsUseCase.invoke()) doReturn emptyList()
		whenever(readOrganizationMembersUseCase.invoke()) doReturn emptyList()
		whenever(readRecentQueriesUseCase.invoke()) doReturn emptyList()
		whenever(loadPhotoUseCase.invoke(person.userId)) doReturn personPhoto
		viewModel.applyIntent(SearchIntent.Load)

		viewModel.applyIntent(SearchIntent.LoadPhoto(userId = person.userId))

		val content = viewModel.state.value as SearchState.Content
		assertEquals(personPhotoId, content.photoId)
	}

	@Test
	fun `query EXPECT chat`() = runTest {
		whenever(loadChatsUseCase.invoke()) doReturn emptyList()
		whenever(readChatsUseCase.invoke()) doReturn listOf(direct)
		whenever(loadContactsUseCase.invoke()) doReturn emptyList()
		whenever(readOrganizationMembersUseCase.invoke()) doReturn emptyList()
		whenever(readRecentQueriesUseCase.invoke()) doReturn emptyList()
		viewModel.applyIntent(SearchIntent.Load)

		viewModel.applyIntent(SearchIntent.ChangeQuery(query = "анна"))

		assertEquals(
			listOf(
				SearchChat(
					id = "chat",
					title = "Анна",
					lastMessage = "макет",
					sentAt = "",
					personId = "anna",
					photoId = "",
					corporate = true,
					direct = true,
					fileName = "",
				),
			),
			(viewModel.state.value as SearchState.Content).chats,
		)
	}

	@Test
	fun `people section EXPECT empty chats`() = runTest {
		whenever(loadChatsUseCase.invoke()) doReturn emptyList()
		whenever(readChatsUseCase.invoke()) doReturn listOf(direct)
		whenever(loadContactsUseCase.invoke()) doReturn emptyList()
		whenever(readOrganizationMembersUseCase.invoke()) doReturn emptyList()
		whenever(readRecentQueriesUseCase.invoke()) doReturn emptyList()
		viewModel.applyIntent(SearchIntent.Load)
		viewModel.applyIntent(SearchIntent.ChangeQuery(query = "анна"))

		viewModel.applyIntent(SearchIntent.ChangeSection(section = SearchSection.PEOPLE))

		assertEquals(emptyList<SearchChat>(), (viewModel.state.value as SearchState.Content).chats)
	}

	@Test
	fun `section EXPECT people`() = runTest {
		whenever(loadChatsUseCase.invoke()) doReturn emptyList()
		whenever(readChatsUseCase.invoke()) doReturn emptyList()
		whenever(loadContactsUseCase.invoke()) doReturn emptyList()
		whenever(readOrganizationMembersUseCase.invoke()) doReturn emptyList()
		whenever(readRecentQueriesUseCase.invoke()) doReturn emptyList()
		viewModel.applyIntent(SearchIntent.Load)

		viewModel.applyIntent(SearchIntent.ChangeSection(section = SearchSection.PEOPLE))

		assertEquals(SearchSection.PEOPLE, (viewModel.state.value as SearchState.Content).section)
	}

	@Test
	fun `submit EXPECT query is remembered`() = runTest {
		whenever(loadChatsUseCase.invoke()) doReturn emptyList()
		whenever(readChatsUseCase.invoke()) doReturn emptyList()
		whenever(loadContactsUseCase.invoke()) doReturn emptyList()
		whenever(readOrganizationMembersUseCase.invoke()) doReturn emptyList()
		whenever(readRecentQueriesUseCase.invoke()) doReturn emptyList()
		viewModel.applyIntent(SearchIntent.Load)
		whenever(readRecentQueriesUseCase.invoke()) doReturn listOf("Иванов")
		viewModel.applyIntent(SearchIntent.ChangeQuery(query = "Иванов"))

		viewModel.applyIntent(SearchIntent.Submit)

		verify(rememberRecentQueryUseCase).invoke("Иванов")
	}

	@Test
	fun `submit EXPECT recent queries`() = runTest {
		whenever(loadChatsUseCase.invoke()) doReturn emptyList()
		whenever(readChatsUseCase.invoke()) doReturn emptyList()
		whenever(loadContactsUseCase.invoke()) doReturn emptyList()
		whenever(readOrganizationMembersUseCase.invoke()) doReturn emptyList()
		whenever(readRecentQueriesUseCase.invoke()) doReturn emptyList()
		viewModel.applyIntent(SearchIntent.Load)
		whenever(readRecentQueriesUseCase.invoke()) doReturn listOf("Иванов")
		viewModel.applyIntent(SearchIntent.ChangeQuery(query = "Иванов"))

		viewModel.applyIntent(SearchIntent.Submit)

		assertEquals(
			SearchState.Content(
				query = "Иванов",
				section = SearchSection.ALL,
				recent = listOf("Иванов"),
				persons = emptyList(),
				searchChats = emptyList(),
				people = emptyList(),
				chats = emptyList(),
				messages = emptyList(),
				files = emptyList(),
				photoId = emptyMap(),
			),
			viewModel.state.value,
		)
	}

	@Test
	fun `remove recent EXPECT query is forgotten`() = runTest {
		whenever(loadChatsUseCase.invoke()) doReturn emptyList()
		whenever(readChatsUseCase.invoke()) doReturn emptyList()
		whenever(loadContactsUseCase.invoke()) doReturn emptyList()
		whenever(readOrganizationMembersUseCase.invoke()) doReturn emptyList()
		whenever(readRecentQueriesUseCase.invoke()) doReturn listOf("пуши")
		viewModel.applyIntent(SearchIntent.Load)
		whenever(readRecentQueriesUseCase.invoke()) doReturn emptyList()

		viewModel.applyIntent(SearchIntent.RemoveRecent(query = "пуши"))

		verify(forgetRecentQueryUseCase).invoke("пуши")
	}

	@Test
	fun `remove recent EXPECT query is gone`() = runTest {
		whenever(loadChatsUseCase.invoke()) doReturn emptyList()
		whenever(readChatsUseCase.invoke()) doReturn emptyList()
		whenever(loadContactsUseCase.invoke()) doReturn emptyList()
		whenever(readOrganizationMembersUseCase.invoke()) doReturn emptyList()
		whenever(readRecentQueriesUseCase.invoke()) doReturn listOf("пуши")
		viewModel.applyIntent(SearchIntent.Load)
		whenever(readRecentQueriesUseCase.invoke()) doReturn emptyList()

		viewModel.applyIntent(SearchIntent.RemoveRecent(query = "пуши"))

		assertEquals(
			SearchState.Content(
				query = "",
				section = SearchSection.ALL,
				recent = emptyList(),
				persons = emptyList(),
				searchChats = emptyList(),
				people = emptyList(),
				chats = emptyList(),
				messages = emptyList(),
				files = emptyList(),
				photoId = emptyMap(),
			),
			viewModel.state.value,
		)
	}

	@Test
	fun `open chat EXPECT conversation`() = runTest {
		whenever(loadChatsUseCase.invoke()) doReturn emptyList()
		whenever(readChatsUseCase.invoke()) doReturn emptyList()
		whenever(loadContactsUseCase.invoke()) doReturn emptyList()
		whenever(readOrganizationMembersUseCase.invoke()) doReturn emptyList()
		whenever(readRecentQueriesUseCase.invoke()) doReturn emptyList()
		viewModel.applyIntent(SearchIntent.Load)

		viewModel.applyIntent(
			SearchIntent.OpenChat(
				chatId = "chat",
				title = "Анна",
				corporate = true,
				personId = "anna",
			),
		)

		verify(router).navigateToConversation(
			chatId = "chat",
			title = "Анна",
			corporate = true,
			personId = "anna",
		)
	}

	@Test
	fun `back EXPECT query is remembered`() = runTest {
		whenever(loadChatsUseCase.invoke()) doReturn emptyList()
		whenever(readChatsUseCase.invoke()) doReturn emptyList()
		whenever(loadContactsUseCase.invoke()) doReturn emptyList()
		whenever(readOrganizationMembersUseCase.invoke()) doReturn emptyList()
		whenever(readRecentQueriesUseCase.invoke()) doReturn emptyList()
		viewModel.applyIntent(SearchIntent.Load)
		viewModel.applyIntent(SearchIntent.ChangeQuery(query = "Иванов"))

		viewModel.applyIntent(SearchIntent.NavigateBack)

		verify(rememberRecentQueryUseCase).invoke("Иванов")
	}

	@Test
	fun `back EXPECT router back`() = runTest {
		whenever(loadChatsUseCase.invoke()) doReturn emptyList()
		whenever(readChatsUseCase.invoke()) doReturn emptyList()
		whenever(loadContactsUseCase.invoke()) doReturn emptyList()
		whenever(readOrganizationMembersUseCase.invoke()) doReturn emptyList()
		whenever(readRecentQueriesUseCase.invoke()) doReturn emptyList()
		viewModel.applyIntent(SearchIntent.Load)
		viewModel.applyIntent(SearchIntent.ChangeQuery(query = "Иванов"))

		viewModel.applyIntent(SearchIntent.NavigateBack)

		verify(router).navigateBack()
	}
}