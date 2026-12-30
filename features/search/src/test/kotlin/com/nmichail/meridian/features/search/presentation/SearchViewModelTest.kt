package com.nmichail.meridian.features.search.presentation

import com.arkivanov.mvikotlin.main.store.DefaultStoreFactory
import com.nmichail.meridian.component.photopicker.domain.entity.PersonPhoto
import com.nmichail.meridian.component.photopicker.domain.usecase.LoadPhotoUseCase
import com.nmichail.meridian.core.network.R
import com.nmichail.meridian.core.network.error.presentation.ErrorDelegate
import com.nmichail.meridian.shared.contacts.domain.entity.Contact
import com.nmichail.meridian.shared.contacts.domain.usecase.LoadContactsUseCase
import com.nmichail.meridian.shared.contacts.domain.usecase.MatchContactsUseCase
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
import com.nmichail.meridian.shared.organization.domain.usecase.ReadOrganizationMembersUseCase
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

@ExtendWith(TestCoroutineExtension::class)
class SearchViewModelTest {

	private val readRecentQueriesUseCase: ReadRecentQueriesUseCase = mock()
	private val rememberRecentQueryUseCase: RememberRecentQueryUseCase = mock()
	private val forgetRecentQueryUseCase: ForgetRecentQueryUseCase = mock()
	private val readChatsUseCase: ReadChatsUseCase = mock()
	private val loadChatsUseCase: LoadChatsUseCase = mock()
	private val loadPhotoUseCase: LoadPhotoUseCase = mock()
	private val loadContactsUseCase: LoadContactsUseCase = mock()
	private val readOrganizationMembersUseCase: ReadOrganizationMembersUseCase = mock()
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
	private val person = Contact(
		id = "anna",
		name = "Анна",
		company = "",
		title = "",
		userId = "anna",
		subtitle = "",
		corporate = true,
		photo = "",
		phone = "",
	)
	private val viewModel = SearchViewModel(
		storeFactory = SearchStoreFactory(
			storeFactory = DefaultStoreFactory(),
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
			errorDelegate = errorDelegate,
		),
		router = router,
	)

	@Test
	fun `load EXPECT recent queries`() = runTest {
		whenever(loadChatsUseCase.invoke()) doReturn emptyList()
		whenever(readChatsUseCase.invoke()) doReturn emptyList()
		whenever(loadContactsUseCase.invoke()) doReturn emptyList()
		whenever(readOrganizationMembersUseCase.invoke()) doReturn emptyList()
		whenever(readRecentQueriesUseCase.invoke()) doReturn listOf("пуши")

		viewModel.accept(SearchStore.Intent.Load)

		assertEquals(
			SearchStore.State.Content(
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

		viewModel.accept(SearchStore.Intent.Load)

		assertEquals(SearchStore.State.Error(message = R.string.error_unknown), viewModel.state.value)
	}

	@Test
	fun `load EXPECT recent person`() = runTest {
		whenever(loadChatsUseCase.invoke()) doReturn emptyList()
		whenever(readChatsUseCase.invoke()) doReturn listOf(direct)
		whenever(loadContactsUseCase.invoke()) doReturn emptyList()
		whenever(readOrganizationMembersUseCase.invoke()) doReturn emptyList()
		whenever(readRecentQueriesUseCase.invoke()) doReturn emptyList()

		viewModel.accept(SearchStore.Intent.Load)

		assertEquals(listOf(person), (viewModel.state.value as SearchStore.State.Content).people)
	}

	@Test
	fun `query EXPECT group photo in chat result`() = runTest {
		whenever(loadChatsUseCase.invoke()) doReturn listOf(group)
		whenever(loadContactsUseCase.invoke()) doReturn emptyList()
		whenever(readOrganizationMembersUseCase.invoke()) doReturn emptyList()
		whenever(readRecentQueriesUseCase.invoke()) doReturn emptyList()
		viewModel.accept(SearchStore.Intent.Load)

		viewModel.accept(SearchStore.Intent.ChangeQuery(query = "Команда"))

		val content = viewModel.state.value as SearchStore.State.Content
		assertEquals(group.photoId, content.chats.single().photoId)
	}

	@Test
	fun `load person photo EXPECT photo in state`() = runTest {
		whenever(loadChatsUseCase.invoke()) doReturn listOf(direct)
		whenever(loadContactsUseCase.invoke()) doReturn emptyList()
		whenever(readOrganizationMembersUseCase.invoke()) doReturn emptyList()
		whenever(readRecentQueriesUseCase.invoke()) doReturn emptyList()
		whenever(loadPhotoUseCase.invoke(person.userId)) doReturn personPhoto
		viewModel.accept(SearchStore.Intent.Load)

		viewModel.accept(SearchStore.Intent.LoadPhoto(userId = person.userId))

		val content = viewModel.state.value as SearchStore.State.Content
		assertEquals(personPhotoId, content.photoId)
	}

	@Test
	fun `query EXPECT chat`() = runTest {
		whenever(loadChatsUseCase.invoke()) doReturn emptyList()
		whenever(readChatsUseCase.invoke()) doReturn listOf(direct)
		whenever(loadContactsUseCase.invoke()) doReturn emptyList()
		whenever(readOrganizationMembersUseCase.invoke()) doReturn emptyList()
		whenever(readRecentQueriesUseCase.invoke()) doReturn emptyList()
		viewModel.accept(SearchStore.Intent.Load)

		viewModel.accept(SearchStore.Intent.ChangeQuery(query = "анна"))

		assertEquals(listOf(direct), (viewModel.state.value as SearchStore.State.Content).chats)
	}

	@Test
	fun `people section EXPECT chat kept`() = runTest {
		whenever(loadChatsUseCase.invoke()) doReturn emptyList()
		whenever(readChatsUseCase.invoke()) doReturn listOf(direct)
		whenever(loadContactsUseCase.invoke()) doReturn emptyList()
		whenever(readOrganizationMembersUseCase.invoke()) doReturn emptyList()
		whenever(readRecentQueriesUseCase.invoke()) doReturn emptyList()
		viewModel.accept(SearchStore.Intent.Load)
		viewModel.accept(SearchStore.Intent.ChangeQuery(query = "анна"))

		viewModel.accept(SearchStore.Intent.ChangeSection(section = SearchSection.PEOPLE))

		assertEquals(listOf(direct), (viewModel.state.value as SearchStore.State.Content).chats)
	}

	@Test
	fun `section EXPECT people`() = runTest {
		whenever(loadChatsUseCase.invoke()) doReturn emptyList()
		whenever(readChatsUseCase.invoke()) doReturn emptyList()
		whenever(loadContactsUseCase.invoke()) doReturn emptyList()
		whenever(readOrganizationMembersUseCase.invoke()) doReturn emptyList()
		whenever(readRecentQueriesUseCase.invoke()) doReturn emptyList()
		viewModel.accept(SearchStore.Intent.Load)

		viewModel.accept(SearchStore.Intent.ChangeSection(section = SearchSection.PEOPLE))

		assertEquals(SearchSection.PEOPLE, (viewModel.state.value as SearchStore.State.Content).section)
	}

	@Test
	fun `submit EXPECT query is remembered`() = runTest {
		whenever(loadChatsUseCase.invoke()) doReturn emptyList()
		whenever(readChatsUseCase.invoke()) doReturn emptyList()
		whenever(loadContactsUseCase.invoke()) doReturn emptyList()
		whenever(readOrganizationMembersUseCase.invoke()) doReturn emptyList()
		whenever(readRecentQueriesUseCase.invoke()) doReturn emptyList()
		viewModel.accept(SearchStore.Intent.Load)
		whenever(readRecentQueriesUseCase.invoke()) doReturn listOf("Иванов")
		viewModel.accept(SearchStore.Intent.ChangeQuery(query = "Иванов"))

		viewModel.accept(SearchStore.Intent.Submit)

		verify(rememberRecentQueryUseCase).invoke("Иванов")
	}

	@Test
	fun `submit EXPECT recent queries`() = runTest {
		whenever(loadChatsUseCase.invoke()) doReturn emptyList()
		whenever(readChatsUseCase.invoke()) doReturn emptyList()
		whenever(loadContactsUseCase.invoke()) doReturn emptyList()
		whenever(readOrganizationMembersUseCase.invoke()) doReturn emptyList()
		whenever(readRecentQueriesUseCase.invoke()) doReturn emptyList()
		viewModel.accept(SearchStore.Intent.Load)
		whenever(readRecentQueriesUseCase.invoke()) doReturn listOf("Иванов")
		viewModel.accept(SearchStore.Intent.ChangeQuery(query = "Иванов"))

		viewModel.accept(SearchStore.Intent.Submit)

		assertEquals(
			SearchStore.State.Content(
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
		viewModel.accept(SearchStore.Intent.Load)
		whenever(readRecentQueriesUseCase.invoke()) doReturn emptyList()

		viewModel.accept(SearchStore.Intent.RemoveRecent(query = "пуши"))

		verify(forgetRecentQueryUseCase).invoke("пуши")
	}

	@Test
	fun `remove recent EXPECT query is gone`() = runTest {
		whenever(loadChatsUseCase.invoke()) doReturn emptyList()
		whenever(readChatsUseCase.invoke()) doReturn emptyList()
		whenever(loadContactsUseCase.invoke()) doReturn emptyList()
		whenever(readOrganizationMembersUseCase.invoke()) doReturn emptyList()
		whenever(readRecentQueriesUseCase.invoke()) doReturn listOf("пуши")
		viewModel.accept(SearchStore.Intent.Load)
		whenever(readRecentQueriesUseCase.invoke()) doReturn emptyList()

		viewModel.accept(SearchStore.Intent.RemoveRecent(query = "пуши"))

		assertEquals(
			SearchStore.State.Content(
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
		viewModel.accept(SearchStore.Intent.Load)

		viewModel.accept(
			SearchStore.Intent.OpenChat(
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
		viewModel.accept(SearchStore.Intent.Load)
		viewModel.accept(SearchStore.Intent.ChangeQuery(query = "Иванов"))

		viewModel.accept(SearchStore.Intent.NavigateBack)

		verify(rememberRecentQueryUseCase).invoke("Иванов")
	}

	@Test
	fun `back EXPECT router back`() = runTest {
		whenever(loadChatsUseCase.invoke()) doReturn emptyList()
		whenever(readChatsUseCase.invoke()) doReturn emptyList()
		whenever(loadContactsUseCase.invoke()) doReturn emptyList()
		whenever(readOrganizationMembersUseCase.invoke()) doReturn emptyList()
		whenever(readRecentQueriesUseCase.invoke()) doReturn emptyList()
		viewModel.accept(SearchStore.Intent.Load)
		viewModel.accept(SearchStore.Intent.ChangeQuery(query = "Иванов"))

		viewModel.accept(SearchStore.Intent.NavigateBack)

		verify(router).navigateBack()
	}
}