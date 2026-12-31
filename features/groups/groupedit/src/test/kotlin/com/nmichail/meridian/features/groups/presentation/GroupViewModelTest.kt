package com.nmichail.meridian.features.groups.presentation

import com.arkivanov.mvikotlin.main.store.DefaultStoreFactory
import com.nmichail.meridian.component.photopicker.domain.usecase.ReadChatPhotoUseCase
import com.nmichail.meridian.component.photopicker.domain.usecase.SaveChatPhotoUseCase
import com.nmichail.meridian.component.photopicker.domain.usecase.UploadPhotoUseCase
import com.nmichail.meridian.core.network.R
import com.nmichail.meridian.core.network.error.presentation.ErrorDelegate
import com.nmichail.meridian.core.validation.DefaultValidationState
import com.nmichail.meridian.core.validation.displayName.DisplayNameInvalidState
import com.nmichail.meridian.core.validation.displayName.DisplayNameValidationItem
import com.nmichail.meridian.core.validation.displayName.ValidateDisplayNameUseCase
import com.nmichail.meridian.core.validation.username.UsernameInvalidState
import com.nmichail.meridian.core.validation.username.UsernameValidationItem
import com.nmichail.meridian.core.validation.username.ValidateUsernameUseCase
import com.nmichail.meridian.shared.chat.domain.entity.ChatPerson
import com.nmichail.meridian.shared.chat.domain.entity.ChatType
import com.nmichail.meridian.shared.chat.domain.entity.CreatedChat
import com.nmichail.meridian.shared.chat.domain.usecase.CreateChatUseCase
import com.nmichail.meridian.shared.chat.domain.usecase.FindPersonUseCase
import com.nmichail.meridian.shared.group.domain.usecase.UpdateChatUseCase
import com.nmichail.meridian.testutils.TestCoroutineExtension
import com.nmichail.meridian.testutils.doThrowSafe
import java.io.IOException
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@ExtendWith(TestCoroutineExtension::class)
class GroupViewModelTest {
	private val findPersonUseCase: FindPersonUseCase = mock()
	private val createChatUseCase: CreateChatUseCase = mock()
	private val updateChatUseCase: UpdateChatUseCase = mock()
	private val uploadPhotoUseCase: UploadPhotoUseCase = mock()
	private val readChatPhotoUseCase: ReadChatPhotoUseCase = mock()
	private val saveChatPhotoUseCase: SaveChatPhotoUseCase = mock()
	private val validateUsernameUseCase: ValidateUsernameUseCase = mock()
	private val validateDisplayNameUseCase: ValidateDisplayNameUseCase = mock()
	private val router: GroupRouter = mock()
	private val viewModel = GroupViewModel(
		storeFactory = GroupStoreFactory(
			storeFactory = DefaultStoreFactory(),
			findPersonUseCase = findPersonUseCase,
			createChatUseCase = createChatUseCase,
			updateChatUseCase = updateChatUseCase,
			uploadPhotoUseCase = uploadPhotoUseCase,
			readChatPhotoUseCase = readChatPhotoUseCase,
			saveChatPhotoUseCase = saveChatPhotoUseCase,
			validateUsernameUseCase = validateUsernameUseCase,
			validateDisplayNameUseCase = validateDisplayNameUseCase,
			errorDelegate = mock<ErrorDelegate>(),
		),
		router = router,
	)
	private val title = DisplayNameValidationItem(
		data = "Платформа",
		validationState = DefaultValidationState.Valid,
	)
	private val login = UsernameValidationItem(
		data = "chief",
		validationState = DefaultValidationState.Valid,
	)
	private val chief = ChatPerson(
		userId = "abea9342-21a2-43e3-9fd0-f20b51c9a81c",
		username = "chief",
		displayName = "Волков Сергей Андреевич",
		role = "",
		photoId = "",
	)
	private val member = ChatPerson(
		userId = "2f288e3d-c526-4f8d-b4bf-28c4779fd60a",
		username = "member",
		displayName = "Новикова Анна Павловна",
		role = "",
		photoId = "",
	)
	private val created = CreatedChat(
		id = "chat",
		title = "Платформа",
		corporate = false,
	)

	@Test
	fun `load EXPECT empty form`() = runTest {
		viewModel.accept(GroupStore.Intent.Load)

		assertEquals(
			GroupStore.State.Content(
				title = DisplayNameValidationItem(),
				description = "",
				login = UsernameValidationItem(),
				adding = false,
				members = emptyList(),
				photo = "",
				editing = false,
				chatId = "",
				uploading = false,
			),
			viewModel.state.value,
		)
	}

	@Test
	fun `second load EXPECT form is kept`() = runTest {
		whenever(validateDisplayNameUseCase.invoke("Платформа")) doReturn title
		viewModel.accept(GroupStore.Intent.Load)
		viewModel.accept(GroupStore.Intent.ChangeTitle(title = "Платформа"))

		viewModel.accept(GroupStore.Intent.Load)

		assertEquals(
			GroupStore.State.Content(
				title = title,
				description = "",
				login = UsernameValidationItem(),
				adding = false,
				members = emptyList(),
				photo = "",
				editing = false,
				chatId = "",
				uploading = false,
			),
			viewModel.state.value,
		)
	}

	@Test
	fun `change title EXPECT validated title`() = runTest {
		whenever(validateDisplayNameUseCase.invoke("Платформа")) doReturn title
		viewModel.accept(GroupStore.Intent.Load)

		viewModel.accept(GroupStore.Intent.ChangeTitle(title = "Платформа"))

		assertEquals(
			GroupStore.State.Content(
				title = title,
				description = "",
				login = UsernameValidationItem(),
				adding = false,
				members = emptyList(),
				photo = "",
				editing = false,
				chatId = "",
				uploading = false,
			),
			viewModel.state.value,
		)
	}

	@Test
	fun `change description EXPECT description`() = runTest {
		viewModel.accept(GroupStore.Intent.Load)

		viewModel.accept(GroupStore.Intent.ChangeDescription(description = "о платформе"))

		assertEquals(
			GroupStore.State.Content(
				title = DisplayNameValidationItem(),
				description = "о платформе",
				login = UsernameValidationItem(),
				adding = false,
				members = emptyList(),
				photo = "",
				editing = false,
				chatId = "",
				uploading = false,
			),
			viewModel.state.value,
		)
	}

	@Test
	fun `change login EXPECT validated login`() = runTest {
		whenever(validateUsernameUseCase.invoke("chief")) doReturn login
		viewModel.accept(GroupStore.Intent.Load)

		viewModel.accept(GroupStore.Intent.ChangeLogin(login = "chief"))

		assertEquals(
			GroupStore.State.Content(
				title = DisplayNameValidationItem(),
				description = "",
				login = login,
				adding = false,
				members = emptyList(),
				photo = "",
				editing = false,
				chatId = "",
				uploading = false,
			),
			viewModel.state.value,
		)
	}

	@Test
	fun `open members EXPECT adding`() = runTest {
		viewModel.accept(GroupStore.Intent.Load)

		viewModel.accept(GroupStore.Intent.OpenMembers)

		assertEquals(
			GroupStore.State.Content(
				title = DisplayNameValidationItem(),
				description = "",
				login = UsernameValidationItem(),
				adding = true,
				members = emptyList(),
				photo = "",
				editing = false,
				chatId = "",
				uploading = false,
			),
			viewModel.state.value,
		)
	}

	@Test
	fun `add invalid login EXPECT content`() = runTest {
		val invalid = UsernameValidationItem(
			data = "x",
			validationState = DefaultValidationState.Invalid(UsernameInvalidState.INVALID_LENGTH),
		)
		whenever(validateUsernameUseCase.invoke("x")) doReturn invalid
		viewModel.accept(GroupStore.Intent.Load)
		viewModel.accept(GroupStore.Intent.ChangeLogin(login = "x"))

		viewModel.accept(GroupStore.Intent.AddMember)

		assertEquals(
			GroupStore.State.Content(
				title = DisplayNameValidationItem(),
				description = "",
				login = invalid,
				adding = false,
				members = emptyList(),
				photo = "",
				editing = false,
				chatId = "",
				uploading = false,
			),
			viewModel.state.value,
		)
	}

	@Test
	fun `add invalid login EXPECT person is not requested`() = runTest {
		val invalid = UsernameValidationItem(
			data = "x",
			validationState = DefaultValidationState.Invalid(UsernameInvalidState.INVALID_LENGTH),
		)
		whenever(validateUsernameUseCase.invoke("x")) doReturn invalid
		viewModel.accept(GroupStore.Intent.Load)
		viewModel.accept(GroupStore.Intent.ChangeLogin(login = "x"))

		viewModel.accept(GroupStore.Intent.AddMember)

		verify(findPersonUseCase, never()).invoke("x")
	}

	@Test
	fun `add member EXPECT member`() = runTest {
		whenever(validateUsernameUseCase.invoke("chief")) doReturn login
		whenever(findPersonUseCase.invoke("chief")) doReturn chief
		viewModel.accept(GroupStore.Intent.Load)
		viewModel.accept(GroupStore.Intent.ChangeLogin(login = "chief"))

		viewModel.accept(GroupStore.Intent.AddMember)

		assertEquals(
			GroupStore.State.Content(
				title = DisplayNameValidationItem(),
				description = "",
				login = UsernameValidationItem(),
				adding = false,
				members = listOf(chief),
				photo = "",
				editing = false,
				chatId = "",
				uploading = false,
			),
			viewModel.state.value,
		)
	}

	@Test
	fun `add duplicate EXPECT login is cleared`() = runTest {
		whenever(validateUsernameUseCase.invoke("chief")) doReturn login
		whenever(findPersonUseCase.invoke("chief")) doReturn chief
		viewModel.accept(GroupStore.Intent.Load)
		viewModel.accept(GroupStore.Intent.ChangeLogin(login = "chief"))
		viewModel.accept(GroupStore.Intent.AddMember)
		viewModel.accept(GroupStore.Intent.ChangeLogin(login = "chief"))

		viewModel.accept(GroupStore.Intent.AddMember)

		assertEquals(
			GroupStore.State.Content(
				title = DisplayNameValidationItem(),
				description = "",
				login = UsernameValidationItem(),
				adding = false,
				members = listOf(chief),
				photo = "",
				editing = false,
				chatId = "",
				uploading = false,
			),
			viewModel.state.value,
		)
	}

	@Test
	fun `add duplicate EXPECT person is requested once`() = runTest {
		whenever(validateUsernameUseCase.invoke("chief")) doReturn login
		whenever(findPersonUseCase.invoke("chief")) doReturn chief
		viewModel.accept(GroupStore.Intent.Load)
		viewModel.accept(GroupStore.Intent.ChangeLogin(login = "chief"))
		viewModel.accept(GroupStore.Intent.AddMember)
		viewModel.accept(GroupStore.Intent.ChangeLogin(login = "chief"))

		viewModel.accept(GroupStore.Intent.AddMember)

		verify(findPersonUseCase, times(1)).invoke("chief")
	}

	@Test
	fun `add member failure EXPECT error`() = runTest {
		whenever(validateUsernameUseCase.invoke("chief")) doReturn login
		whenever(findPersonUseCase.invoke("chief")) doThrowSafe IOException("down")
		viewModel.accept(GroupStore.Intent.Load)
		viewModel.accept(GroupStore.Intent.ChangeLogin(login = "chief"))

		viewModel.accept(GroupStore.Intent.AddMember)

		assertEquals(
			GroupStore.State.Error(
				content = GroupStore.State.Content(
					title = DisplayNameValidationItem(),
					description = "",
					login = login,
					adding = false,
					members = emptyList(),
					photo = "",
					editing = false,
					chatId = "",
					uploading = false,
				),
				message = R.string.error_no_connection,
			),
			viewModel.state.value,
		)
	}

	@Test
	fun `remove member EXPECT member is gone`() = runTest {
		whenever(validateUsernameUseCase.invoke("chief")) doReturn login
		whenever(validateUsernameUseCase.invoke("member")) doReturn UsernameValidationItem(
			data = "member",
			validationState = DefaultValidationState.Valid,
		)
		whenever(findPersonUseCase.invoke("chief")) doReturn chief
		whenever(findPersonUseCase.invoke("member")) doReturn member
		viewModel.accept(GroupStore.Intent.Load)
		viewModel.accept(GroupStore.Intent.ChangeLogin(login = "chief"))
		viewModel.accept(GroupStore.Intent.AddMember)
		viewModel.accept(GroupStore.Intent.ChangeLogin(login = "member"))
		viewModel.accept(GroupStore.Intent.AddMember)

		viewModel.accept(GroupStore.Intent.RemoveMember(userId = chief.userId))

		assertEquals(
			GroupStore.State.Content(
				title = DisplayNameValidationItem(),
				description = "",
				login = UsernameValidationItem(),
				adding = false,
				members = listOf(member),
				photo = "",
				editing = false,
				chatId = "",
				uploading = false,
			),
			viewModel.state.value,
		)
	}

	@Test
	fun `submit invalid title EXPECT content`() = runTest {
		val invalid = DisplayNameValidationItem(
			data = "",
			validationState = DefaultValidationState.Invalid(DisplayNameInvalidState.EMPTY),
		)
		whenever(validateDisplayNameUseCase.invoke("")) doReturn invalid
		viewModel.accept(GroupStore.Intent.Load)

		viewModel.accept(GroupStore.Intent.Submit)

		assertEquals(
			GroupStore.State.Content(
				title = invalid,
				description = "",
				login = UsernameValidationItem(),
				adding = false,
				members = emptyList(),
				photo = "",
				editing = false,
				chatId = "",
				uploading = false,
			),
			viewModel.state.value,
		)
	}

	@Test
	fun `submit invalid title EXPECT chat is not created`() = runTest {
		val invalid = DisplayNameValidationItem(
			data = "",
			validationState = DefaultValidationState.Invalid(DisplayNameInvalidState.EMPTY),
		)
		whenever(validateDisplayNameUseCase.invoke("")) doReturn invalid
		viewModel.accept(GroupStore.Intent.Load)

		viewModel.accept(GroupStore.Intent.Submit)

		verify(createChatUseCase, never()).invoke(ChatType.GROUP, "", emptyList())
	}

	@Test
	fun `submit EXPECT navigate back`() = runTest {
		whenever(validateDisplayNameUseCase.invoke("Платформа")) doReturn title
		whenever(
			createChatUseCase.invoke(
				ChatType.GROUP,
				"Платформа",
				emptyList(),
			),
		) doReturn created
		viewModel.accept(GroupStore.Intent.Load)
		viewModel.accept(GroupStore.Intent.ChangeTitle(title = "Платформа"))

		viewModel.accept(GroupStore.Intent.Submit)

		verify(router).navigateBack()
	}

	@Test
	fun `submit EXPECT conversation`() = runTest {
		whenever(validateDisplayNameUseCase.invoke("Платформа")) doReturn title
		whenever(
			createChatUseCase.invoke(
				ChatType.GROUP,
				"Платформа",
				emptyList(),
			),
		) doReturn created
		viewModel.accept(GroupStore.Intent.Load)
		viewModel.accept(GroupStore.Intent.ChangeTitle(title = "Платформа"))

		viewModel.accept(GroupStore.Intent.Submit)

		verify(router).navigateToConversation(
			chatId = "chat",
			title = "Платформа",
			corporate = true,
			personId = "",
		)
	}

	@Test
	fun `submit failure EXPECT error`() = runTest {
		whenever(validateDisplayNameUseCase.invoke("Платформа")) doReturn title
		whenever(
			createChatUseCase.invoke(
				ChatType.GROUP,
				"Платформа",
				emptyList(),
			),
		) doThrowSafe IOException("down")
		viewModel.accept(GroupStore.Intent.Load)
		viewModel.accept(GroupStore.Intent.ChangeTitle(title = "Платформа"))

		viewModel.accept(GroupStore.Intent.Submit)

		assertEquals(
			GroupStore.State.Error(
				content = GroupStore.State.Content(
					title = title,
					description = "",
					login = UsernameValidationItem(),
					adding = false,
					members = emptyList(),
					photo = "",
					editing = false,
					chatId = "",
					uploading = false,
				),
				message = R.string.error_no_connection,
			),
			viewModel.state.value,
		)
	}

	@Test
	fun `change description after error EXPECT content`() = runTest {
		whenever(validateDisplayNameUseCase.invoke("Платформа")) doReturn title
		whenever(
			createChatUseCase.invoke(
				ChatType.GROUP,
				"Платформа",
				emptyList(),
			),
		) doThrowSafe IOException("down")
		viewModel.accept(GroupStore.Intent.Load)
		viewModel.accept(GroupStore.Intent.ChangeTitle(title = "Платформа"))
		viewModel.accept(GroupStore.Intent.Submit)

		viewModel.accept(GroupStore.Intent.ChangeDescription(description = "о платформе"))

		assertEquals(
			GroupStore.State.Content(
				title = title,
				description = "о платформе",
				login = UsernameValidationItem(),
				adding = false,
				members = emptyList(),
				photo = "",
				editing = false,
				chatId = "",
				uploading = false,
			),
			viewModel.state.value,
		)
	}

	@Test
	fun `navigate back EXPECT router back`() = runTest {
		viewModel.accept(GroupStore.Intent.NavigateBack)

		verify(router).navigateBack()
	}

	@Test
	fun `open EXPECT filled form`() = runTest {
		whenever(readChatPhotoUseCase.invoke("chat")) doReturn ""
		whenever(validateDisplayNameUseCase.invoke("Платформа")) doReturn title

		viewModel.accept(
			GroupStore.Intent.Open(
				chatId = "chat",
				title = "Платформа",
				description = "оплата",
			),
		)

		assertEquals(
			GroupStore.State.Content(
				title = title,
				description = "оплата",
				login = UsernameValidationItem(),
				adding = false,
				members = emptyList(),
				photo = "",
				editing = true,
				chatId = "chat",
				uploading = false,
			),
			viewModel.state.value,
		)
	}

	@Test
	fun `install photo EXPECT uploaded photo`() = runTest {
		val bytes = byteArrayOf(1)
		val photoId = "photo-1"
		whenever(uploadPhotoUseCase.invoke(bytes, "image/jpeg")) doReturn photoId
		viewModel.accept(GroupStore.Intent.Load)

		viewModel.accept(GroupStore.Intent.InstallPhoto(bytes = bytes, type = "image/jpeg"))

		assertEquals(
			GroupStore.State.Content(
				title = DisplayNameValidationItem(),
				description = "",
				login = UsernameValidationItem(),
				adding = false,
				members = emptyList(),
				photo = photoId,
				editing = false,
				chatId = "",
				uploading = false,
			),
			viewModel.state.value,
		)
	}
}