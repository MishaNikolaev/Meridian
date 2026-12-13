package com.nmichail.meridian.features.groups.presentation

import com.nmichail.meridian.component.photopicker.domain.usecase.ReadChatPhotoUseCase
import com.nmichail.meridian.component.photopicker.domain.usecase.SaveChatPhotoUseCase
import com.nmichail.meridian.component.photopicker.domain.usecase.UploadPhotoUseCase
import com.nmichail.meridian.core.network.error.presentation.ErrorDelegate
import com.nmichail.meridian.core.network.error.presentation.NonBlockingErrorProcessResult
import com.nmichail.meridian.core.network.error.userMessage
import com.nmichail.meridian.core.presentation.BaseViewModel
import com.nmichail.meridian.core.validation.displayName.DisplayNameValidationItem
import com.nmichail.meridian.core.validation.displayName.ValidateDisplayNameUseCase
import com.nmichail.meridian.core.validation.displayName.isValid
import com.nmichail.meridian.core.validation.username.UsernameValidationItem
import com.nmichail.meridian.core.validation.username.ValidateUsernameUseCase
import com.nmichail.meridian.core.validation.username.isValid
import com.nmichail.meridian.shared.chat.domain.entity.ChatType
import com.nmichail.meridian.shared.chat.domain.usecase.CreateChatUseCase
import com.nmichail.meridian.shared.chat.domain.usecase.FindPersonUseCase
import com.nmichail.meridian.shared.group.domain.usecase.UpdateChatUseCase
import javax.inject.Inject

class GroupViewModel @Inject constructor(
	private val findPersonUseCase: FindPersonUseCase,
	private val createChatUseCase: CreateChatUseCase,
	private val updateChatUseCase: UpdateChatUseCase,
	private val uploadPhotoUseCase: UploadPhotoUseCase,
	private val readChatPhotoUseCase: ReadChatPhotoUseCase,
	private val saveChatPhotoUseCase: SaveChatPhotoUseCase,
	private val validateUsernameUseCase: ValidateUsernameUseCase,
	private val validateDisplayNameUseCase: ValidateDisplayNameUseCase,
	private val errorDelegate: ErrorDelegate,
	private val router: GroupRouter,
) : BaseViewModel<GroupState, GroupIntent, GroupEvent>() {

	override fun initState(): GroupState = GroupState.Initial

	override fun applyIntent(intent: GroupIntent) {
		when (intent) {
			is GroupIntent.Load              -> handleLoad()
			is GroupIntent.Open              -> handleOpen(intent.chatId, intent.title, intent.description)
			is GroupIntent.ChangeTitle       -> handleChangeTitle(intent.title)
			is GroupIntent.ChangeDescription -> handleChangeDescription(intent.description)
			is GroupIntent.ChangeLogin       -> handleChangeLogin(intent.login)
			is GroupIntent.OpenMembers       -> handleOpenMembers()
			is GroupIntent.AddMember         -> handleAddMember()
			is GroupIntent.RemoveMember      -> handleRemoveMember(intent.userId)
			is GroupIntent.Submit            -> handleSubmit()
			is GroupIntent.InstallPhoto      -> handleInstall(intent.bytes, intent.type)
			is GroupIntent.NavigateBack      -> router.navigateBack()
		}
	}

	private fun handleLoad() {
		if (state.value != GroupState.Initial) {
			return
		}

		setState(
			GroupState.Content(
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
		)
	}

	private fun handleOpen(chatId: String, title: String, description: String) {
		if (state.value != GroupState.Initial) {
			return
		}
		val saved = readChatPhotoUseCase(chatId)

		setState(
			GroupState.Content(
				title = validateDisplayNameUseCase(title),
				description = description,
				login = UsernameValidationItem(),
				adding = false,
				members = emptyList(),
				photo = saved,
				editing = true,
				chatId = chatId,
				uploading = false,
			),
		)
	}

	private fun handleInstall(bytes: ByteArray, type: String) {
		val content = when (val current = state.value) {
			GroupState.Initial -> return
			is GroupState.Content -> current
			is GroupState.Loading -> current.content
			is GroupState.Error -> current.content
		}
		if (content.uploading) {
			return
		}

		handleUpdatePhoto(photoId = null, uploading = true)

		launchTry {
			val photoId = uploadPhotoUseCase(bytes, type)
			saveChatPhotoUseCase(content.chatId, photoId)
			handleUpdatePhoto(photoId, uploading = false)
		} catch ::handleUploadFailure
	}

	private fun handleUpdatePhoto(photoId: String?, uploading: Boolean) {
		val current = state.value
		val content = when (current) {
			GroupState.Initial -> return
			is GroupState.Content -> current
			is GroupState.Loading -> current.content
			is GroupState.Error -> current.content
		}
		val updated = content.copy(photo = photoId ?: content.photo, uploading = uploading)

		when (current) {
			GroupState.Initial -> Unit
			is GroupState.Content -> setState(updated)
			is GroupState.Loading -> setState(current.copy(content = updated))
			is GroupState.Error -> setState(current.copy(content = updated))
		}
	}

	private fun handleUploadFailure(error: Exception) {
		handleUpdatePhoto(photoId = null, uploading = false)
		errorDelegate.processNonBlockingError(error)
	}

	private fun handleChangeTitle(title: String) {
		val content = when (val current = state.value) {
			is GroupState.Content -> current
			is GroupState.Error -> current.content
			GroupState.Initial, is GroupState.Loading -> return
		}

		setState(content.copy(title = validateDisplayNameUseCase(title)))
	}

	private fun handleChangeDescription(description: String) {
		val content = when (val current = state.value) {
			is GroupState.Content -> current
			is GroupState.Error -> current.content
			GroupState.Initial, is GroupState.Loading -> return
		}

		setState(content.copy(description = description))
	}

	private fun handleChangeLogin(login: String) {
		val content = when (val current = state.value) {
			is GroupState.Content -> current
			is GroupState.Error -> current.content
			GroupState.Initial, is GroupState.Loading -> return
		}

		setState(content.copy(login = validateUsernameUseCase(login)))
	}

	private fun handleOpenMembers() {
		val content = when (val current = state.value) {
			is GroupState.Content -> current
			is GroupState.Error -> current.content
			GroupState.Initial, is GroupState.Loading -> return
		}

		setState(content.copy(adding = true))
	}

	private fun handleRemoveMember(userId: String) {
		val content = when (val current = state.value) {
			is GroupState.Content -> current
			is GroupState.Error -> current.content
			GroupState.Initial, is GroupState.Loading -> return
		}

		val members = content.members.filter { person -> person.userId != userId }
		setState(content.copy(members = members))
	}

	private fun handleAddMember() {
		val content = when (val current = state.value) {
			is GroupState.Content -> current
			is GroupState.Error -> current.content
			GroupState.Initial, is GroupState.Loading -> return
		}
		val checked = validateUsernameUseCase(content.login.data.trim())

		if (!checked.isValid()) {
			setState(content.copy(login = checked))

			return
		}

		if (content.members.any { person -> person.username.equals(checked.data, ignoreCase = true) }) {
			setState(content.copy(login = UsernameValidationItem(), adding = false))

			return
		}

		setState(GroupState.Loading(content.copy(login = checked)))
		loadPerson(checked.data)
	}

	private fun loadPerson(username: String) {
		launchTry {
			val person = findPersonUseCase(username)
			val current = state.value as? GroupState.Loading ?: return@launchTry
			val content = current.content

			setState(
				content.copy(
					login = UsernameValidationItem(),
					adding = false,
					members = content.members + person,
				),
			)
		} catch ::handleRequestFailure
	}

	private fun handleSubmit() {
		val content = when (val current = state.value) {
			is GroupState.Content -> current
			is GroupState.Error -> current.content
			GroupState.Initial, is GroupState.Loading -> return
		}

		if (content.editing) {
			handleSave(content)
		} else {
			handleCreateChat(content)
		}
	}

	private fun handleSave(content: GroupState.Content) {
		val checked = validateDisplayNameUseCase(content.title.data.trim())
		val updatedContent = content.copy(
			title = checked,
			login = UsernameValidationItem(),
			adding = false,
			members = emptyList(),
		)

		if (!checked.isValid()) {
			setState(updatedContent)

			return
		}

		val id = content.chatId
		val photo = content.photo
		setState(GroupState.Loading(updatedContent))

		launchTry {
			val saved = updateChatUseCase(
				id,
				checked.data,
				content.description.trim(),
				photo,
			)

			if (photo.isNotEmpty()) {
				saveChatPhotoUseCase(id, photo)
			}

			setEvent(
				GroupEvent.Saved(
					title = saved.title,
					description = saved.description,
				),
			)

			router.navigateBack()
		} catch ::handleRequestFailure
	}

	private fun handleCreateChat(content: GroupState.Content) {
		val checked = validateDisplayNameUseCase(content.title.data.trim())
		val updatedContent = content.copy(title = checked)

		if (!checked.isValid()) {
			setState(updatedContent)

			return
		}

		setState(GroupState.Loading(updatedContent))

		launchTry {
			val chat = createChatUseCase(
				ChatType.GROUP,
				checked.data,
				content.members.map { person -> person.username },
			)

			if (content.photo.isNotEmpty()) {
				updateChatUseCase(
					chat.id,
					checked.data,
					content.description.trim(),
					content.photo,
				)
				saveChatPhotoUseCase(chat.id, content.photo)
			}

			router.navigateBack()

			router.navigateToConversation(
				chatId = chat.id,
				title = chat.title,
				corporate = false,
				personId = "",
			)
		} catch ::handleRequestFailure
	}

	private fun handleRequestFailure(error: Exception) {
		val current = state.value as? GroupState.Loading ?: return
		val result = errorDelegate.processNonBlockingError(error)
		val next = if (result is NonBlockingErrorProcessResult.Handled) {
			current.content
		} else {
			GroupState.Error(content = current.content, message = error.userMessage())
		}

		setState(next)
	}
}
