package com.nmichail.meridian.features.contacts.presentation

import androidx.lifecycle.Observer
import com.nmichail.meridian.component.photopicker.domain.entity.PersonPhoto
import com.nmichail.meridian.component.photopicker.domain.usecase.LoadPhotoUseCase
import com.nmichail.meridian.core.network.R
import com.nmichail.meridian.features.contacts.domain.entity.Contact
import com.nmichail.meridian.features.contacts.domain.usecase.FilterContactsUseCase
import com.nmichail.meridian.features.contacts.domain.usecase.LoadContactsUseCase
import com.nmichail.meridian.features.contacts.domain.usecase.MatchContactsUseCase
import com.nmichail.meridian.shared.chat.domain.entity.Chat
import com.nmichail.meridian.shared.chat.domain.entity.ChatType
import com.nmichail.meridian.shared.chat.domain.entity.CreatedChat
import com.nmichail.meridian.shared.chat.domain.usecase.CreateChatUseCase
import com.nmichail.meridian.shared.chat.domain.usecase.ReadChatsUseCase
import com.nmichail.meridian.shared.organization.domain.usecase.ReadOrganizationMembersUseCase
import com.nmichail.meridian.shared.session.domain.usecase.GetUserIdUseCase
import com.nmichail.meridian.testutils.InstantExecutorExtension
import com.nmichail.meridian.testutils.TestCoroutineExtension
import com.nmichail.meridian.testutils.doThrowSafe
import java.lang.SecurityException
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.kotlin.any
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@ExtendWith(TestCoroutineExtension::class, InstantExecutorExtension::class)
class ContactsViewModelTest {

	private val loadContactsUseCase: LoadContactsUseCase = mock()
	private val loadPhotoUseCase: LoadPhotoUseCase = mock()
	private val readOrganizationMembersUseCase: ReadOrganizationMembersUseCase = mock()
	private val matchContactsUseCase: MatchContactsUseCase = mock()
	private val filterContactsUseCase = FilterContactsUseCase()
	private val readChatsUseCase: ReadChatsUseCase = mock()
	private val createChatUseCase: CreateChatUseCase = mock()
	private val getUserIdUseCase: GetUserIdUseCase = mock()
	private val router: ContactsRouter = mock()
	private val eventObserver: Observer<ContactsEvent> = mock()
	private val viewModel = ContactsViewModel(
		loadContactsUseCase = loadContactsUseCase,
		loadPhotoUseCase = loadPhotoUseCase,
		readOrganizationMembersUseCase = readOrganizationMembersUseCase,
		matchContactsUseCase = matchContactsUseCase,
		filterContactsUseCase = filterContactsUseCase,
		readChatsUseCase = readChatsUseCase,
		createChatUseCase = createChatUseCase,
		getUserIdUseCase = getUserIdUseCase,
		router = router,
	)
	private val user = Contact(
		id = "user",
		name = "user",
		company = "",
		title = "",
		userId = "user",
		subtitle = "user",
		corporate = true,
		photo = "",
		phone = "",
	)
	private val person = Contact(
		id = "person",
		name = "person",
		company = "",
		title = "",
		userId = "",
		subtitle = "person",
		corporate = false,
		photo = "",
		phone = "phone",
	)
	private val userPhoto = PersonPhoto(name = "user", photoId = "avatar")
	private val contactPhotos = mapOf(user.userId to userPhoto.photoId)
	private val directChat = Chat(
		id = "chat",
		type = ChatType.DIRECT,
		title = "user",
		preview = "",
		fileId = "",
		fileName = "",
		fileType = "",
		sentAt = null,
		unread = 0,
		corporate = true,
		mentioned = false,
		personId = "user",
		discussionRoot = null,
		discussionText = null,
		discussionComment = null,
		discussionSentAt = null,
		photoId = "",
	)

	@Test
	fun `load EXPECT contacts`() = runTest {
		whenever(loadContactsUseCase.invoke()) doReturn listOf(user, person)
		whenever(readOrganizationMembersUseCase.invoke()) doReturn emptyList()
		whenever(matchContactsUseCase.invoke(listOf(user, person), emptyList())) doReturn listOf(user, person)

		viewModel.applyIntent(ContactsIntent.Load)

		assertEquals(
			ContactsState.Content(
				query = "",
				contacts = listOf(user, person),
				corporate = listOf(user),
				external = listOf(person),
				photoId = emptyMap(),
			),
			viewModel.state.value,
		)
	}

	@Test
	fun `load failed EXPECT error`() = runTest {
		whenever(loadContactsUseCase.invoke()) doThrowSafe SecurityException()

		viewModel.applyIntent(ContactsIntent.Load)

		assertEquals(
			ContactsState.Error(message = R.string.error_unknown),
			viewModel.state.value,
		)
	}

	@Test
	fun `query EXPECT filtered contacts`() = runTest {
		whenever(loadContactsUseCase.invoke()) doReturn listOf(user, person)
		whenever(readOrganizationMembersUseCase.invoke()) doReturn emptyList()
		whenever(matchContactsUseCase.invoke(listOf(user, person), emptyList())) doReturn listOf(user, person)
		viewModel.applyIntent(ContactsIntent.Load)

		viewModel.applyIntent(ContactsIntent.ChangeQuery(query = "person"))

		assertEquals(
			ContactsState.Content(
				query = "person",
				contacts = listOf(user, person),
				corporate = emptyList(),
				external = listOf(person),
				photoId = emptyMap(),
			),
			viewModel.state.value,
		)
	}

	@Test
	fun `load corporate photo EXPECT photo retained after filtering`() = runTest {
		whenever(loadContactsUseCase.invoke()) doReturn listOf(user)
		whenever(readOrganizationMembersUseCase.invoke()) doReturn emptyList()
		whenever(matchContactsUseCase.invoke(listOf(user), emptyList())) doReturn listOf(user)
		whenever(loadPhotoUseCase.invoke(user.userId)) doReturn userPhoto
		viewModel.applyIntent(ContactsIntent.Load)

		viewModel.applyIntent(ContactsIntent.LoadPhoto(userId = user.userId))
		viewModel.applyIntent(ContactsIntent.ChangeQuery(query = "person"))

		val content = viewModel.state.value as ContactsState.Content
		assertEquals(contactPhotos, content.photoId)
	}

	@Test
	fun `reload contacts EXPECT missing photo loaded`() = runTest {
		whenever(loadContactsUseCase.invoke()) doReturn listOf(user)
		whenever(readOrganizationMembersUseCase.invoke()) doReturn emptyList()
		whenever(matchContactsUseCase.invoke(listOf(user), emptyList())) doReturn listOf(user)
		whenever(loadPhotoUseCase.invoke(user.userId)) doReturn null
		viewModel.applyIntent(ContactsIntent.Load)
		viewModel.applyIntent(ContactsIntent.LoadPhoto(userId = user.userId))

		whenever(loadPhotoUseCase.invoke(user.userId)) doReturn userPhoto
		viewModel.applyIntent(ContactsIntent.Load)

		val content = viewModel.state.value as ContactsState.Content
		assertEquals(contactPhotos, content.photoId)
	}

	@Test
	fun `open person EXPECT profile`() = runTest {
		viewModel.applyIntent(ContactsIntent.OpenPerson(contact = user))

		verify(router).navigateToPerson(userId = "user", corporate = true)
	}

	@Test
	fun `open unregistered EXPECT account`() = runTest {
		viewModel.applyIntent(ContactsIntent.OpenPerson(contact = person))

		verify(router).navigateToAccount(
			id = "person",
			name = "person",
			phone = "phone",
			photo = "",
		)
	}

	@Test
	fun `open chat EXPECT new conversation`() = runTest {
		whenever(getUserIdUseCase.invoke()) doReturn "me"
		whenever(createChatUseCase.invoke(ChatType.DIRECT, "", listOf("user"))) doReturn CreatedChat(
			id = "chat",
			title = "",
			corporate = true,
		)

		viewModel.applyIntent(ContactsIntent.OpenChat(contact = user))

		verify(router).navigateToConversation(
			chatId = "chat",
			title = "user",
			corporate = true,
			personId = "user",
		)
	}

	@Test
	fun `open existing chat EXPECT conversation`() = runTest {
		whenever(getUserIdUseCase.invoke()) doReturn "me"
		whenever(readChatsUseCase.invoke()) doReturn listOf(directChat)

		viewModel.applyIntent(ContactsIntent.OpenChat(contact = user))

		verify(router).navigateToConversation(
			chatId = "chat",
			title = "user",
			corporate = true,
			personId = "user",
		)
	}

	@Test
	fun `open self EXPECT cannot write`() = runTest {
		whenever(getUserIdUseCase.invoke()) doReturn "user"
		viewModel.event.observeForever(eventObserver)

		viewModel.applyIntent(ContactsIntent.OpenChat(contact = user))

		verify(eventObserver).onChanged(ContactsEvent.CannotWriteSelf)
	}

	@Test
	fun `open external chat EXPECT no conversation`() = runTest {
		viewModel.applyIntent(ContactsIntent.OpenChat(contact = person))

		verify(router, never()).navigateToConversation(any(), any(), any(), any())
	}
}