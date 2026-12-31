package com.nmichail.meridian.features.groups.info.presentation

import com.nmichail.meridian.component.photopicker.domain.usecase.ReadChatPhotoUseCase
import com.nmichail.meridian.component.photopicker.domain.usecase.DownloadPhotoUseCase
import com.nmichail.meridian.component.photopicker.domain.usecase.SaveChatPhotoUseCase
import com.nmichail.meridian.component.photopicker.domain.usecase.SavePersonPhotoUseCase
import com.nmichail.meridian.component.photopicker.domain.entity.PersonPhoto
import com.nmichail.meridian.component.photopicker.domain.usecase.LoadPhotoUseCase
import com.nmichail.meridian.shared.bots.atlassian.domain.usecase.MatchGroupEpicUseCase
import com.nmichail.meridian.shared.organization.domain.usecase.ReadOrganizationMembersUseCase
import com.nmichail.meridian.core.network.error.ForbiddenException
import com.nmichail.meridian.core.validation.username.ValidateUsernameUseCase
import com.nmichail.meridian.shared.chat.domain.entity.ChatLine
import com.nmichail.meridian.shared.chat.domain.entity.ChatPerson
import com.nmichail.meridian.shared.chat.domain.entity.ChatProfile
import com.nmichail.meridian.shared.chat.domain.usecase.FindPersonUseCase
import com.nmichail.meridian.shared.chat.domain.usecase.LoadMessagesUseCase
import com.nmichail.meridian.shared.chat.domain.usecase.ReadCachedMessagesUseCase
import com.nmichail.meridian.shared.group.domain.usecase.AddChatMemberUseCase
import com.nmichail.meridian.shared.chat.domain.entity.ChatThread
import com.nmichail.meridian.shared.chat.domain.entity.ChatType
import com.nmichail.meridian.shared.group.domain.usecase.LeaveChatUseCase
import com.nmichail.meridian.shared.group.domain.usecase.PromoteChatUseCase
import com.nmichail.meridian.shared.group.domain.usecase.ReadChatProfileUseCase
import com.nmichail.meridian.shared.group.domain.usecase.RemoveChatMemberUseCase
import com.nmichail.meridian.shared.group.domain.usecase.SearchPeopleUseCase
import com.nmichail.meridian.shared.group.domain.usecase.TransferChatUseCase
import com.nmichail.meridian.features.groups.info.domain.MatchGroupMembersUseCase
import com.nmichail.meridian.features.groups.info.domain.usecase.LoadGroupLinkPreviewUseCase
import com.nmichail.meridian.shared.push.domain.usecase.IsChatNotificationsEnabledUseCase
import com.nmichail.meridian.shared.push.domain.usecase.ObserveChatNotificationsEnabledUseCase
import com.nmichail.meridian.shared.push.domain.usecase.SetChatNotificationsEnabledUseCase
import com.arkivanov.mvikotlin.main.store.DefaultStoreFactory
import com.nmichail.meridian.features.groups.info.presentation.file.GroupFile
import com.nmichail.meridian.features.groups.info.presentation.file.GroupLink
import com.nmichail.meridian.features.groups.info.presentation.file.GroupMate
import com.nmichail.meridian.testutils.TestCoroutineExtension
import com.nmichail.meridian.testutils.doThrowSafe
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@ExtendWith(TestCoroutineExtension::class)
@Suppress("LargeClass")
class GroupInfoViewModelTest {

	private val readChatProfileUseCase: ReadChatProfileUseCase = mock()
	private val findPersonUseCase: FindPersonUseCase = mock()
	private val addChatMemberUseCase: AddChatMemberUseCase = mock()
	private val removeChatMemberUseCase: RemoveChatMemberUseCase = mock()
	private val transferChatUseCase: TransferChatUseCase = mock()
	private val promoteChatUseCase: PromoteChatUseCase = mock()
	private val leaveChatUseCase: LeaveChatUseCase = mock()
	private val validateUsernameUseCase: ValidateUsernameUseCase = mock()
	private val loadPhotoUseCase: LoadPhotoUseCase = mock()
	private val readChatPhotoUseCase: ReadChatPhotoUseCase = mock()
	private val saveChatPhotoUseCase: SaveChatPhotoUseCase = mock()
	private val savePersonPhotoUseCase: SavePersonPhotoUseCase = mock()
	private val readOrganizationMembersUseCase: ReadOrganizationMembersUseCase = mock()
	private val searchPeopleUseCase: SearchPeopleUseCase = mock()
	private val loadMessagesUseCase: LoadMessagesUseCase = mock()
	private val readCachedMessagesUseCase: ReadCachedMessagesUseCase = mock()
	private val downloadPhotoUseCase: DownloadPhotoUseCase = mock()
	private val isChatNotificationsEnabledUseCase: IsChatNotificationsEnabledUseCase = mock()
	private val observeChatNotificationsEnabledUseCase: ObserveChatNotificationsEnabledUseCase = mock()
	private val setChatNotificationsEnabledUseCase: SetChatNotificationsEnabledUseCase = mock()
	private val matchGroupEpicUseCase: MatchGroupEpicUseCase = mock()
	private val loadGroupLinkPreviewUseCase: LoadGroupLinkPreviewUseCase = mock()
	private val router: GroupInfoRouter = mock()
	private val viewModel = GroupInfoViewModel(
		storeFactory = GroupInfoStoreFactory(
			storeFactory = DefaultStoreFactory(),
			readChatProfileUseCase = readChatProfileUseCase,
			findPersonUseCase = findPersonUseCase,
			addChatMemberUseCase = addChatMemberUseCase,
			removeChatMemberUseCase = removeChatMemberUseCase,
			transferChatUseCase = transferChatUseCase,
			promoteChatUseCase = promoteChatUseCase,
			leaveChatUseCase = leaveChatUseCase,
			validateUsernameUseCase = validateUsernameUseCase,
			loadPhotoUseCase = loadPhotoUseCase,
			readChatPhotoUseCase = readChatPhotoUseCase,
			saveChatPhotoUseCase = saveChatPhotoUseCase,
			savePersonPhotoUseCase = savePersonPhotoUseCase,
			readOrganizationMembersUseCase = readOrganizationMembersUseCase,
			searchPeopleUseCase = searchPeopleUseCase,
			loadMessagesUseCase = loadMessagesUseCase,
			readCachedMessagesUseCase = readCachedMessagesUseCase,
			downloadPhotoUseCase = downloadPhotoUseCase,
			matchGroupMembersUseCase = MatchGroupMembersUseCase(),
			isChatNotificationsEnabledUseCase = isChatNotificationsEnabledUseCase,
			observeChatNotificationsEnabledUseCase = observeChatNotificationsEnabledUseCase,
			setChatNotificationsEnabledUseCase = setChatNotificationsEnabledUseCase,
			matchGroupEpicUseCase = matchGroupEpicUseCase,
			loadGroupLinkPreviewUseCase = loadGroupLinkPreviewUseCase,
		),
		router = router,
	)

	private val mediaFile = GroupFile(
		id = "media-photo",
		name = "image.jpg",
		type = "image/jpeg"
	)
	private val searchProfile = ChatProfile(
		title = "Платформа",
		description = "",
		owner = "",
		members = emptyList(),
		selfId = "self",
		photoId = "",
		type = ChatType.GROUP,
	)
	private val photoProfile = searchProfile.copy(
		selfId = "",
		photoId = "group-photo"
	)

	private val currentMember = GroupMate(
		name = "",
		self = true,
		admin = false,
		userId = "",
		owner = false,
		photoId = "",
	)
	private val invitedMember = currentMember.copy(
		name = "Волков Сергей",
		self = false
	)

	private val profileWithOwnerName = ChatProfile(
		title = "Платформа",
		description = "",
		owner = "Волков Сергей Андреевич",
		members = emptyList(),
		selfId = "",
		photoId = "",
		type = ChatType.GROUP,
	)

	private val ownerProfile = ChatProfile(
		title = "Платформа",
		description = "",
		owner = "Я",
		members = listOf(
			ChatPerson(
				userId = "me", username = "me",
				displayName = "Я",
				role = "OWNER",
				photoId = ""
			),
			ChatPerson(
				userId = "2",
				username = "volkov",
				displayName = "Волков Сергей",
				role = "MEMBER",
				photoId = ""
			),
		),
		selfId = "me",
		photoId = "",
		type = ChatType.GROUP,
	)

	private val adminProfile = ChatProfile(
		title = "Платформа",
		description = "",
		owner = "Волков Сергей",
		members = listOf(
			ChatPerson(
				userId = "me",
				username = "me",
				displayName = "Я",
				role = "ADMIN",
				photoId = ""
			),
			ChatPerson(
				userId = "2",
				username = "volkov",
				displayName = "Волков Сергей",
				role = "OWNER",
				photoId = ""
			),
		),
		selfId = "me",
		photoId = "",
		type = ChatType.GROUP,
	)

	private val memberProfile = ChatProfile(
		title = "Платформа",
		description = "",
		owner = "Волков Сергей",
		members = listOf(
			ChatPerson(
				userId = "me",
				username = "me",
				displayName = "Я",
				role = "MEMBER",
				photoId = ""
			),
			ChatPerson(
				userId = "2",
				username = "volkov",
				displayName = "Волков Сергей",
				role = "OWNER",
				photoId = ""
			),
		),
		selfId = "me",
		photoId = "",
		type = ChatType.GROUP,
	)

	private val ownerOnlyProfile = ChatProfile(
		title = "Платформа",
		description = "",
		owner = "",
		members = listOf(
			ChatPerson(
				userId = "me",
				username = "me",
				displayName = "Я",
				role = "OWNER",
				photoId = ""
			),
		),
		selfId = "me",
		photoId = "",
		type = ChatType.GROUP,
	)

	private val foundLine = ChatLine(
		id = "message",
		mine = false,
		text = "Обсудим отчёт",
		sentAt = null,
		author = "Сергей",
		authorId = "sergey",
		replyAuthor = null,
		replyText = null,
		threadRoot = null,
		deleted = false,
		edited = false,
		service = false,
		fileId = "",
		fileName = "",
		fileType = "",
		poll = null,
		vote = null,
		end = null,
		loudness = emptyList(),
		authorPhoto = "",
		forwardFrom = null,
		forwardPhotoId = "",
	)
	private val searchThread = ChatThread(
		lines = listOf(
			foundLine,
			foundLine.copy(id = "other", text = "Другая тема"),
			foundLine.copy(id = "deleted", deleted = true),
		),
		members = 1,
		readUpTo = null,
		reactions = emptyMap(),
		reactionViewers = emptyMap(),
		people = emptyList(),
		selfName = "",
		description = "",
		writable = true,
		photoId = "",
		type = ChatType.GROUP,
	)

	private val comment = foundLine.copy(threadRoot = "discussion")
	private val discussionThread = searchThread.copy(lines = listOf(comment))

	private val attachmentUrl = "https://example.com/report"
	private val attachmentThread = searchThread.copy(
		lines = listOf(
			foundLine.copy(text = "Отчёт: $attachmentUrl."),
			foundLine.copy(id = "repeat", text = attachmentUrl),
			foundLine.copy(id = "deleted", text = "https://example.com/deleted", deleted = true),
		),
	)

	private val voice = foundLine.copy(fileId = "voice-file", fileName = "voice-9.m4a", fileType = "audio/mp4")
	private val voiceThread = searchThread.copy(
		lines = listOf(
			voice,
			voice.copy(id = "deleted-voice", deleted = true),
			foundLine.copy(id = "image", fileId = "image-file", fileType = "image/jpeg"),
		),
	)

	private val channelId = "c1000002-0001-4000-8000-000000000002"
	private val channelProfile = ChatProfile(
		title = "Новости компании",
		description = "Новости, события и поздравления коллег",
		owner = "",
		members = emptyList(),
		selfId = "self",
		photoId = "",
		type = ChatType.CHANNEL,
	)

	@Test
	fun `open media EXPECT only visible voice messages`() = runTest {
		whenever(readChatProfileUseCase.invoke("1")) doReturn searchProfile
		whenever(readChatPhotoUseCase.invoke("1")) doReturn ""
		whenever(loadMessagesUseCase.invoke("1")) doReturn voiceThread
		viewModel.accept(
			GroupInfoStore.Intent.Load(
				chatId = "1",
				title = "Платформа",
				members = emptyList(),
				corporate = false,
			),
		)

		viewModel.accept(GroupInfoStore.Intent.OpenMedia)

		val content = viewModel.state.value as GroupInfoStore.State.Content
		assertEquals(listOf(voice), content.voices)
	}

	@Test
	fun `open media EXPECT unique links from visible messages`() = runTest {
		whenever(readChatProfileUseCase.invoke("1")) doReturn searchProfile
		whenever(readChatPhotoUseCase.invoke("1")) doReturn ""
		whenever(loadMessagesUseCase.invoke("1")) doReturn attachmentThread
		viewModel.accept(
			GroupInfoStore.Intent.Load(
				chatId = "1",
				title = "Платформа",
				members = emptyList(),
				corporate = false,
			),
		)

		viewModel.accept(GroupInfoStore.Intent.OpenMedia)

		val content = viewModel.state.value as GroupInfoStore.State.Content
		assertEquals(listOf(attachmentUrl), content.links.map(GroupLink::url))
	}

	@Test
	fun `search group EXPECT matching visible message`() = runTest {
		whenever(readChatProfileUseCase.invoke("1")) doReturn searchProfile
		whenever(readChatPhotoUseCase.invoke("1")) doReturn ""
		whenever(loadMessagesUseCase.invoke("1")) doReturn searchThread
		whenever(readCachedMessagesUseCase.invoke("1")) doReturn searchThread
		viewModel.accept(
			GroupInfoStore.Intent.Load(
				chatId = "1",
				title = "Платформа",
				members = emptyList(),
				corporate = false,
			),
		)
		viewModel.accept(GroupInfoStore.Intent.OpenSearch)

		viewModel.accept(GroupInfoStore.Intent.ChangeSearchQuery(query = "ОТЧЕТ"))

		val content = viewModel.state.value as GroupInfoStore.State.Content
		assertEquals(listOf(foundLine), content.searchResults)
	}

	@Test
	fun `open search result EXPECT navigation to comment`() = runTest {
		whenever(readChatProfileUseCase.invoke("1")) doReturn searchProfile
		whenever(readChatPhotoUseCase.invoke("1")) doReturn ""
		whenever(loadMessagesUseCase.invoke("1")) doReturn discussionThread
		whenever(readCachedMessagesUseCase.invoke("1")) doReturn discussionThread
		viewModel.accept(
			GroupInfoStore.Intent.Load(
				chatId = "1",
				title = "Платформа",
				members = emptyList(),
				corporate = true,
			),
		)
		viewModel.accept(GroupInfoStore.Intent.OpenSearch)
		viewModel.accept(GroupInfoStore.Intent.ChangeSearchQuery(query = "отчёт"))

		viewModel.accept(GroupInfoStore.Intent.OpenMessage(messageId = comment.id))

		verify(router).navigateToMessage(
			chatId = "1",
			title = searchProfile.title,
			corporate = true,
			messageId = comment.id,
			rootId = "discussion",
		)
	}

	@Test
	fun `load draft EXPECT initial members`() = runTest {
		val expected = listOf(currentMember, invitedMember)

		viewModel.accept(
			GroupInfoStore.Intent.Load(
				chatId = "",
				title = "Платформа",
				members = listOf("Волков Сергей"),
				corporate = false,
			),
		)

		assertEquals(expected, (viewModel.state.value as GroupInfoStore.State.Content).mates)
	}

	@Test
	fun `load EXPECT owner name`() = runTest {
		whenever(readChatProfileUseCase.invoke("1")) doReturn profileWithOwnerName
		whenever(readChatPhotoUseCase.invoke("1")) doReturn ""

		viewModel.accept(
			GroupInfoStore.Intent.Load(
				chatId = "1",
				title = "Платформа",
				members = listOf("Волков Сергей"),
				corporate = false,
			),
		)

		assertEquals(
			"Волков Сергей Андреевич",
			(viewModel.state.value as GroupInfoStore.State.Content).mates.first().name,
		)
	}

	@Test
	fun `back with open gallery EXPECT gallery closed`() = runTest {
		whenever(readChatProfileUseCase.invoke("1")) doReturn photoProfile
		viewModel.accept(
			GroupInfoStore.Intent.Load(
				chatId = "1",
				title = "Платформа",
				members = emptyList(),
				corporate = false,
			),
		)
		viewModel.accept(GroupInfoStore.Intent.OpenSaved(mediaFile))

		viewModel.accept(GroupInfoStore.Intent.Back)

		assertEquals(null, (viewModel.state.value as GroupInfoStore.State.Content).openedMediaId)
	}

	@Test
	fun `back with open gallery EXPECT group photo retained`() = runTest {
		whenever(readChatProfileUseCase.invoke("1")) doReturn photoProfile
		viewModel.accept(
			GroupInfoStore.Intent.Load(
				chatId = "1",
				title = "Платформа",
				members = emptyList(),
				corporate = false,
			),
		)
		viewModel.accept(GroupInfoStore.Intent.OpenSaved(mediaFile))

		viewModel.accept(GroupInfoStore.Intent.Back)

		assertEquals(photoProfile.photoId, (viewModel.state.value as GroupInfoStore.State.Content).photo)
	}

	@Test
	fun `back with open gallery EXPECT group stays open`() = runTest {
		whenever(readChatProfileUseCase.invoke("1")) doReturn photoProfile
		viewModel.accept(
			GroupInfoStore.Intent.Load(
				chatId = "1",
				title = "Платформа",
				members = emptyList(),
				corporate = false,
			),
		)
		viewModel.accept(GroupInfoStore.Intent.OpenSaved(mediaFile))

		viewModel.accept(GroupInfoStore.Intent.Back)

		verify(router, never()).navigateBack()
	}

	@Test
	fun `back after closing gallery EXPECT navigation back`() = runTest {
		whenever(readChatProfileUseCase.invoke("1")) doReturn photoProfile
		viewModel.accept(
			GroupInfoStore.Intent.Load(
				chatId = "1",
				title = "Платформа",
				members = emptyList(),
				corporate = false,
			),
		)
		viewModel.accept(GroupInfoStore.Intent.OpenSaved(mediaFile))
		viewModel.accept(GroupInfoStore.Intent.Back)

		viewModel.accept(GroupInfoStore.Intent.Back)

		verify(router).navigateBack()
	}

	@Test
	fun `make admin EXPECT admin`() = runTest {
		viewModel.accept(
			GroupInfoStore.Intent.Load(
				chatId = "",
				title = "Платформа",
				members = listOf("Волков Сергей"),
				corporate = false,
			),
		)

		viewModel.accept(GroupInfoStore.Intent.MakeAdmin(name = "Волков Сергей"))

		assertEquals(
			true,
			(viewModel.state.value as GroupInfoStore.State.Content).mates.last().admin,
		)
	}

	@Test
	fun `promote EXPECT use case`() = runTest {
		whenever(readChatProfileUseCase.invoke("1")) doReturn ownerProfile
		whenever(readChatPhotoUseCase.invoke("1")) doReturn ""
		viewModel.accept(
			GroupInfoStore.Intent.Load(
				chatId = "1",
				title = "Платформа",
				members = emptyList(),
				corporate = false,
			),
		)

		viewModel.accept(GroupInfoStore.Intent.MakeAdmin(name = "Волков Сергей"))

		verify(promoteChatUseCase).invoke("1", "2")
	}

	@Test
	fun `promote EXPECT admin stored`() = runTest {
		whenever(readChatProfileUseCase.invoke("1")) doReturn ownerProfile
		whenever(readChatPhotoUseCase.invoke("1")) doReturn ""
		viewModel.accept(
			GroupInfoStore.Intent.Load(
				chatId = "1",
				title = "Платформа",
				members = emptyList(),
				corporate = false,
			),
		)

		viewModel.accept(GroupInfoStore.Intent.MakeAdmin(name = "Волков Сергей"))

		assertEquals(
			true,
			(viewModel.state.value as GroupInfoStore.State.Content).mates.first { mate -> mate.userId == "2" }.admin,
		)
	}

	@Test
	fun `edit EXPECT editor`() = runTest {
		viewModel.accept(
			GroupInfoStore.Intent.Load(
				chatId = "",
				title = "Платформа",
				members = emptyList(),
				corporate = false,
			),
		)

		viewModel.accept(GroupInfoStore.Intent.Edit)

		verify(router).navigateToEdit(
			chatId = "",
			title = "Платформа",
			description = "",
		)
	}

	@Test
	fun `profile EXPECT person`() = runTest {
		whenever(readChatProfileUseCase.invoke("1")) doReturn ownerProfile
		whenever(readChatPhotoUseCase.invoke("1")) doReturn ""
		viewModel.accept(
			GroupInfoStore.Intent.Load(
				chatId = "1",
				title = "Платформа",
				members = emptyList(),
				corporate = true,
			),
		)

		viewModel.accept(GroupInfoStore.Intent.Profile(name = "Волков Сергей"))

		verify(router).navigateToPerson(userId = "2", corporate = true)
	}

	@Test
	fun `transfer EXPECT use case`() = runTest {
		whenever(readChatProfileUseCase.invoke("1")) doReturn ownerProfile
		whenever(readChatPhotoUseCase.invoke("1")) doReturn ""
		viewModel.accept(
			GroupInfoStore.Intent.Load(
				chatId = "1",
				title = "Платформа",
				members = emptyList(),
				corporate = false,
			),
		)

		viewModel.accept(GroupInfoStore.Intent.Transfer(name = "Волков Сергей"))

		verify(transferChatUseCase).invoke("1", "2")
	}

	@Test
	fun `transfer EXPECT self is not owner`() = runTest {
		whenever(readChatProfileUseCase.invoke("1")) doReturn ownerProfile
		whenever(readChatPhotoUseCase.invoke("1")) doReturn ""
		viewModel.accept(
			GroupInfoStore.Intent.Load(
				chatId = "1",
				title = "Платформа",
				members = emptyList(),
				corporate = false,
			),
		)

		viewModel.accept(GroupInfoStore.Intent.Transfer(name = "Волков Сергей"))

		val mates = (viewModel.state.value as GroupInfoStore.State.Content).mates
		assertEquals(false, mates.first { mate -> mate.self }.owner)
	}

	@Test
	fun `transfer EXPECT self stays admin`() = runTest {
		whenever(readChatProfileUseCase.invoke("1")) doReturn ownerProfile
		whenever(readChatPhotoUseCase.invoke("1")) doReturn ""
		viewModel.accept(
			GroupInfoStore.Intent.Load(
				chatId = "1",
				title = "Платформа",
				members = emptyList(),
				corporate = false,
			),
		)

		viewModel.accept(GroupInfoStore.Intent.Transfer(name = "Волков Сергей"))

		val mates = (viewModel.state.value as GroupInfoStore.State.Content).mates
		assertEquals(true, mates.first { mate -> mate.self }.admin)
	}

	@Test
	fun `transfer EXPECT member becomes owner`() = runTest {
		whenever(readChatProfileUseCase.invoke("1")) doReturn ownerProfile
		whenever(readChatPhotoUseCase.invoke("1")) doReturn ""
		viewModel.accept(
			GroupInfoStore.Intent.Load(
				chatId = "1",
				title = "Платформа",
				members = emptyList(),
				corporate = false,
			),
		)

		viewModel.accept(GroupInfoStore.Intent.Transfer(name = "Волков Сергей"))

		val mates = (viewModel.state.value as GroupInfoStore.State.Content).mates
		assertEquals(true, mates.first { mate -> mate.userId == "2" }.owner)
	}

	@Test
	fun `remove EXPECT no call`() = runTest {
		whenever(readChatProfileUseCase.invoke("1")) doReturn adminProfile
		whenever(readChatPhotoUseCase.invoke("1")) doReturn ""
		viewModel.accept(
			GroupInfoStore.Intent.Load(
				chatId = "1",
				title = "Платформа",
				members = emptyList(),
				corporate = false,
			),
		)

		viewModel.accept(GroupInfoStore.Intent.Remove(name = "Волков Сергей"))

		verify(removeChatMemberUseCase, never()).invoke("1", "2")
	}

	@Test
	fun `remove EXPECT denied`() = runTest {
		whenever(readChatProfileUseCase.invoke("1")) doReturn adminProfile
		whenever(readChatPhotoUseCase.invoke("1")) doReturn ""
		viewModel.accept(
			GroupInfoStore.Intent.Load(
				chatId = "1",
				title = "Платформа",
				members = emptyList(),
				corporate = false,
			),
		)

		viewModel.accept(GroupInfoStore.Intent.Remove(name = "Волков Сергей"))

		assertEquals(1, (viewModel.state.value as GroupInfoStore.State.Content).denied)
	}

	@Test
	fun `remove EXPECT owner stays`() = runTest {
		whenever(readChatProfileUseCase.invoke("1")) doReturn adminProfile
		whenever(readChatPhotoUseCase.invoke("1")) doReturn ""
		viewModel.accept(
			GroupInfoStore.Intent.Load(
				chatId = "1",
				title = "Платформа",
				members = emptyList(),
				corporate = false,
			),
		)

		viewModel.accept(GroupInfoStore.Intent.Remove(name = "Волков Сергей"))

		val currentState = viewModel.state.value as GroupInfoStore.State.Content
		assertEquals(true, currentState.mates.any { mate -> mate.userId == "2" })
	}

	@Test
	fun `remove EXPECT member cannot`() = runTest {
		whenever(readChatProfileUseCase.invoke("1")) doReturn memberProfile
		whenever(readChatPhotoUseCase.invoke("1")) doReturn ""
		viewModel.accept(
			GroupInfoStore.Intent.Load(
				chatId = "1",
				title = "Платформа",
				members = emptyList(),
				corporate = false,
			),
		)

		viewModel.accept(GroupInfoStore.Intent.Remove(name = "Волков Сергей"))

		verify(removeChatMemberUseCase, never()).invoke("1", "2")
	}

	@Test
	fun `start add EXPECT member cannot`() = runTest {
		whenever(readChatProfileUseCase.invoke("1")) doReturn memberProfile
		whenever(readChatPhotoUseCase.invoke("1")) doReturn ""
		viewModel.accept(
			GroupInfoStore.Intent.Load(
				chatId = "1",
				title = "Платформа",
				members = emptyList(),
				corporate = false,
			),
		)

		viewModel.accept(GroupInfoStore.Intent.StartAdd)

		assertEquals(false, (viewModel.state.value as GroupInfoStore.State.Content).adding)
	}

	@Test
	fun `leave EXPECT leave call`() = runTest {
		viewModel.accept(
			GroupInfoStore.Intent.Load(
				chatId = "1",
				title = "Платформа",
				members = emptyList(),
				corporate = false,
			),
		)

		viewModel.accept(GroupInfoStore.Intent.Leave)

		verify(leaveChatUseCase).invoke("1")
	}

	@Test
	fun `leave EXPECT chat closed`() = runTest {
		viewModel.accept(
			GroupInfoStore.Intent.Load(
				chatId = "1",
				title = "Платформа",
				members = emptyList(),
				corporate = false,
			),
		)

		viewModel.accept(GroupInfoStore.Intent.Leave)

		verify(router).exitChat()
	}

	@Test
	fun `leave EXPECT no close`() = runTest {
		whenever(leaveChatUseCase.invoke("1")) doThrowSafe ForbiddenException(httpStatus = 403)
		viewModel.accept(
			GroupInfoStore.Intent.Load(
				chatId = "1",
				title = "Платформа",
				members = emptyList(),
				corporate = false,
			),
		)

		viewModel.accept(GroupInfoStore.Intent.Leave)

		verify(router, never()).exitChat()
	}

	@Test
	fun `leave EXPECT owner stays`() = runTest {
		whenever(readChatProfileUseCase.invoke("1")) doReturn ownerOnlyProfile
		whenever(readChatPhotoUseCase.invoke("1")) doReturn ""
		whenever(leaveChatUseCase.invoke("1")) doThrowSafe ForbiddenException(httpStatus = 403)
		viewModel.accept(
			GroupInfoStore.Intent.Load(
				chatId = "1",
				title = "Платформа",
				members = emptyList(),
				corporate = false,
			),
		)

		viewModel.accept(GroupInfoStore.Intent.Leave)

		assertEquals(true, (viewModel.state.value as GroupInfoStore.State.Content).refused)
	}

	@Test
	fun `load EXPECT member photo`() = runTest {
		whenever(readChatProfileUseCase.invoke("1")) doReturn ownerProfile
		whenever(readChatPhotoUseCase.invoke("1")) doReturn ""
		whenever(loadPhotoUseCase.invoke("2")) doReturn PersonPhoto(
			name = "Волков Сергей",
			photoId = "volkov-photo"
		)

		viewModel.accept(
			GroupInfoStore.Intent.Load(
				chatId = "1",
				title = "Платформа",
				members = emptyList(),
				corporate = false,
			),
		)

		assertEquals(
			"volkov-photo",
			(viewModel.state.value as GroupInfoStore.State.Content)
				.mates.first { mate ->
					mate.userId == "2"
				}.photoId,
		)
	}

	@Test
	fun `load channel EXPECT no edit`() = runTest {
		whenever(readChatProfileUseCase.invoke(channelId)) doReturn channelProfile
		whenever(readChatPhotoUseCase.invoke(channelId)) doReturn ""

		viewModel.accept(
			GroupInfoStore.Intent.Load(
				chatId = channelId,
				title = channelProfile.title,
				members = emptyList(),
				corporate = false,
			),
		)

		assertEquals(false, (viewModel.state.value as GroupInfoStore.State.Content).canEdit)
	}

	@Test
	fun `load channel EXPECT channel card`() = runTest {
		whenever(readChatProfileUseCase.invoke(channelId)) doReturn channelProfile
		whenever(readChatPhotoUseCase.invoke(channelId)) doReturn ""

		viewModel.accept(
			GroupInfoStore.Intent.Load(
				chatId = channelId,
				title = channelProfile.title,
				members = emptyList(),
				corporate = false,
			),
		)

		assertEquals(
			true,
			(viewModel.state.value as GroupInfoStore.State.Content).channel
		)
	}

	@Test
	fun `channel call EXPECT no call`() = runTest {
		whenever(readChatProfileUseCase.invoke(channelId)) doReturn channelProfile
		whenever(readChatPhotoUseCase.invoke(channelId)) doReturn ""
		viewModel.accept(
			GroupInfoStore.Intent.Load(
				chatId = channelId,
				title = channelProfile.title,
				members = emptyList(),
				corporate = false,
			),
		)

		viewModel.accept(GroupInfoStore.Intent.StartCall)

		verify(router, never()).navigateToCall(
			chatId = channelId,
			title = channelProfile.title, video = false
		)
	}

	@Test
	fun `channel plan EXPECT no plan`() = runTest {
		whenever(readChatProfileUseCase.invoke(channelId)) doReturn channelProfile
		whenever(readChatPhotoUseCase.invoke(channelId)) doReturn ""
		viewModel.accept(
			GroupInfoStore.Intent.Load(
				chatId = channelId,
				title = channelProfile.title,
				members = emptyList(),
				corporate = false,
			),
		)

		viewModel.accept(GroupInfoStore.Intent.OpenPlan)

		verify(router, never())
			.navigateToPlan(
				channelId,
				channelProfile.title,
				true
			)
	}
}