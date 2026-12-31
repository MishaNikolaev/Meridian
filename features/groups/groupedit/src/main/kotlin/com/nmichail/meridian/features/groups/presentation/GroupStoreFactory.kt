package com.nmichail.meridian.features.groups.presentation

import com.arkivanov.mvikotlin.core.store.Reducer
import com.arkivanov.mvikotlin.core.store.Store
import com.arkivanov.mvikotlin.core.store.StoreFactory
import com.arkivanov.mvikotlin.logging.store.LoggingStoreFactory
import com.nmichail.meridian.component.photopicker.domain.usecase.ReadChatPhotoUseCase
import com.nmichail.meridian.component.photopicker.domain.usecase.SaveChatPhotoUseCase
import com.nmichail.meridian.component.photopicker.domain.usecase.UploadPhotoUseCase
import com.nmichail.meridian.core.network.error.presentation.ErrorDelegate
import com.nmichail.meridian.core.network.error.presentation.NonBlockingErrorProcessResult
import com.nmichail.meridian.core.network.error.userMessage
import com.nmichail.meridian.core.presentation.BaseExecutor
import com.nmichail.meridian.core.validation.displayName.DisplayNameValidationItem
import com.nmichail.meridian.core.validation.displayName.ValidateDisplayNameUseCase
import com.nmichail.meridian.core.validation.displayName.isValid
import com.nmichail.meridian.core.validation.username.UsernameValidationItem
import com.nmichail.meridian.core.validation.username.ValidateUsernameUseCase
import com.nmichail.meridian.core.validation.username.isValid
import com.nmichail.meridian.features.groups.presentation.GroupStore.Intent
import com.nmichail.meridian.features.groups.presentation.GroupStore.Label
import com.nmichail.meridian.features.groups.presentation.GroupStore.State
import com.nmichail.meridian.shared.chat.domain.entity.ChatPerson
import com.nmichail.meridian.shared.chat.domain.entity.ChatType
import com.nmichail.meridian.shared.chat.domain.entity.CreatedChat
import com.nmichail.meridian.shared.chat.domain.usecase.CreateChatUseCase
import com.nmichail.meridian.shared.chat.domain.usecase.FindPersonUseCase
import com.nmichail.meridian.shared.group.domain.usecase.UpdateChatUseCase
import javax.inject.Inject

class GroupStoreFactory @Inject constructor(
	private val storeFactory: StoreFactory,
	private val findPersonUseCase: FindPersonUseCase,
	private val createChatUseCase: CreateChatUseCase,
	private val updateChatUseCase: UpdateChatUseCase,
	private val uploadPhotoUseCase: UploadPhotoUseCase,
	private val readChatPhotoUseCase: ReadChatPhotoUseCase,
	private val saveChatPhotoUseCase: SaveChatPhotoUseCase,
	private val validateUsernameUseCase: ValidateUsernameUseCase,
	private val validateDisplayNameUseCase: ValidateDisplayNameUseCase,
	private val errorDelegate: ErrorDelegate,
) {

	internal fun create(): GroupStore =
		object : GroupStore, Store<Intent, State, Label> by LoggingStoreFactory(storeFactory).create(
			name = "GroupStore",
			initialState = State.Initial,
			executorFactory = {
				ExecutorImpl(
					findPersonUseCase = findPersonUseCase,
					createChatUseCase = createChatUseCase,
					updateChatUseCase = updateChatUseCase,
					uploadPhotoUseCase = uploadPhotoUseCase,
					readChatPhotoUseCase = readChatPhotoUseCase,
					saveChatPhotoUseCase = saveChatPhotoUseCase,
					validateUsernameUseCase = validateUsernameUseCase,
					validateDisplayNameUseCase = validateDisplayNameUseCase,
					errorDelegate = errorDelegate,
				)
			},
			reducer = ReducerImpl,
		) {}

	private sealed interface Action

	private sealed interface Msg {
		data object Loaded : Msg

		data class Opened(
			val chatId: String,
			val title: DisplayNameValidationItem,
			val description: String,
			val photo: String,
		) : Msg

		data class TitleChanged(
			val title: DisplayNameValidationItem,
		) : Msg

		data class DescriptionChanged(
			val description: String,
		) : Msg

		data class LoginChanged(
			val login: UsernameValidationItem,
		) : Msg

		data object MembersOpened : Msg

		data class MemberRemoved(
			val userId: String,
		) : Msg

		data object DuplicateMember : Msg

		data class MemberAdding(
			val login: UsernameValidationItem,
		) : Msg

		data class MemberAdded(
			val person: ChatPerson,
		) : Msg

		data object PhotoInstalling : Msg

		data class PhotoInstalled(
			val photo: String,
		) : Msg

		data object PhotoInstallFailed : Msg

		data class SaveInvalid(
			val title: DisplayNameValidationItem,
		) : Msg

		data class CreateInvalid(
			val title: DisplayNameValidationItem,
		) : Msg

		data class SaveStarted(
			val title: DisplayNameValidationItem,
		) : Msg

		data class CreateStarted(
			val title: DisplayNameValidationItem,
		) : Msg

		data object RequestHandled : Msg

		data class RequestFailed(
			val message: Int,
		) : Msg
	}

	private class ExecutorImpl(
		private val findPersonUseCase: FindPersonUseCase,
		private val createChatUseCase: CreateChatUseCase,
		private val updateChatUseCase: UpdateChatUseCase,
		private val uploadPhotoUseCase: UploadPhotoUseCase,
		private val readChatPhotoUseCase: ReadChatPhotoUseCase,
		private val saveChatPhotoUseCase: SaveChatPhotoUseCase,
		private val validateUsernameUseCase: ValidateUsernameUseCase,
		private val validateDisplayNameUseCase: ValidateDisplayNameUseCase,
		private val errorDelegate: ErrorDelegate,
	) : BaseExecutor<Intent, Action, State, Msg, Label>() {

		override fun executeIntent(intent: Intent) {
			when (intent) {
				is Intent.Load              -> handleLoad()
				is Intent.Open              -> handleOpen(
					chatId = intent.chatId,
					title = intent.title,
					description = intent.description,
				)

				is Intent.ChangeTitle       -> handleChangeTitle(intent.title)
				is Intent.ChangeDescription -> handleChangeDescription(intent.description)
				is Intent.ChangeLogin       -> handleChangeLogin(intent.login)
				is Intent.OpenMembers       -> handleOpenMembers()
				is Intent.AddMember         -> handleAddMember()
				is Intent.RemoveMember      -> handleRemoveMember(intent.userId)
				is Intent.Submit            -> handleSubmit()
				is Intent.InstallPhoto      -> handleInstall(
					bytes = intent.bytes,
					type = intent.type,
				)

				is Intent.NavigateBack      -> handleNavigateBack()
			}
		}

		private fun handleLoad() {
			if (state() != State.Initial) {
				return
			}

			dispatch(Msg.Loaded)
		}

		private fun handleOpen(
			chatId: String,
			title: String,
			description: String,
		) {
			if (state() != State.Initial) {
				return
			}

			dispatch(
				Msg.Opened(
					chatId = chatId,
					title = validateDisplayNameUseCase(title),
					description = description,
					photo = readChatPhotoUseCase(chatId),
				),
			)
		}

		private fun handleChangeTitle(title: String) {
			if (state() !is State.Content && state() !is State.Error) {
				return
			}

			dispatch(
				Msg.TitleChanged(
					title = validateDisplayNameUseCase(title),
				),
			)
		}

		private fun handleChangeDescription(description: String) {
			if (state() !is State.Content && state() !is State.Error) {
				return
			}

			dispatch(Msg.DescriptionChanged(description = description))
		}

		private fun handleChangeLogin(login: String) {
			if (state() !is State.Content && state() !is State.Error) {
				return
			}

			dispatch(
				Msg.LoginChanged(
					login = validateUsernameUseCase(login),
				),
			)
		}

		private fun handleOpenMembers() {
			if (state() !is State.Content && state() !is State.Error) {
				return
			}

			dispatch(Msg.MembersOpened)
		}

		private fun handleRemoveMember(userId: String) {
			if (state() !is State.Content && state() !is State.Error) {
				return
			}

			dispatch(Msg.MemberRemoved(userId = userId))
		}

		private fun handleAddMember() {
			val content = when (val current = state()) {
				is State.Content                -> current
				is State.Error                  -> current.content
				State.Initial, is State.Loading -> return
			}
			val validateUsernameUseCase = validateUsernameUseCase(content.login.data.trim())

			if (!validateUsernameUseCase.isValid()) {
				dispatch(Msg.LoginChanged(login = validateUsernameUseCase))
				return
			}

			if (content.members.any { person ->
					person.username.equals(
						validateUsernameUseCase.data,
						ignoreCase = true
					)
				}) {
				dispatch(Msg.DuplicateMember)
				return
			}

			dispatch(Msg.MemberAdding(login = validateUsernameUseCase))

			handleLoadPerson(validateUsernameUseCase.data)
		}

		private fun handleLoadPerson(username: String) {
			launchSafe {
				val person = findPersonUseCase(username)
				if (state() !is State.Loading) {
					return@launchSafe
				}

				dispatch(Msg.MemberAdded(person = person))
			} catch ::handleRequestFailure
		}

		private fun handleInstall(bytes: ByteArray, type: String) {
			val content = when (val current = state()) {
				is State.Initial -> return
				is State.Content -> current
				is State.Loading -> current.content
				is State.Error   -> current.content
			}
			if (content.uploading) {
				return
			}

			dispatch(Msg.PhotoInstalling)

			launchSafe {
				val photoId = uploadPhotoUseCase(bytes, type)
				saveChatPhotoUseCase(
					content.chatId,
					photoId
				)

				dispatch(Msg.PhotoInstalled(photo = photoId))
			} catch ::handleUploadFailure
		}

		private fun handleUploadFailure(error: Exception) {
			dispatch(Msg.PhotoInstallFailed)
			errorDelegate.processNonBlockingError(error)
		}

		private fun handleSubmit() {
			val content = when (val current = state()) {
				is State.Content                -> current
				is State.Error                  -> current.content
				State.Initial, is State.Loading -> return
			}

			if (content.editing) {
				handleSave(content)
			} else {
				handleCreateChat(content)
			}
		}

		private fun handleSave(content: State.Content) {
			val validateDisplayNameUseCase = validateDisplayNameUseCase(
				content.title.data.trim()
			)

			if (!validateDisplayNameUseCase.isValid()) {
				dispatch(Msg.SaveInvalid(title = validateDisplayNameUseCase))
				return
			}

			dispatch(Msg.SaveStarted(title = validateDisplayNameUseCase))

			launchSafe {
				val updateChatUseCase = updateChatUseCase(
					content.chatId,
					validateDisplayNameUseCase.data,
					content.description.trim(),
					content.photo,
				)

				if (content.photo.isNotEmpty()) {
					saveChatPhotoUseCase(content.chatId, content.photo)
				}

				handleSaved(
					title = updateChatUseCase.title,
					description = updateChatUseCase.description,
				)
				handleNavigateBack()
			} catch ::handleRequestFailure
		}

		private fun handleCreateChat(content: State.Content) {
			val checked = validateDisplayNameUseCase(content.title.data.trim())

			if (!checked.isValid()) {
				dispatch(Msg.CreateInvalid(title = checked))
				return
			}

			dispatch(Msg.CreateStarted(title = checked))

			launchSafe {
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

				handleCreated(chat)
			} catch ::handleRequestFailure
		}

		private fun handleRequestFailure(error: Exception) {
			if (state() !is State.Loading) {
				return
			}

			val result = errorDelegate.processNonBlockingError(error)

			if (result is NonBlockingErrorProcessResult.Handled) {
				dispatch(Msg.RequestHandled)
			} else {
				dispatch(
					Msg.RequestFailed(
						message = error.userMessage(),
					),
				)
			}
		}

		private fun handleCreated(chat: CreatedChat) {
			handleNavigateBack()
			handleNavigateToConversation(chat)
		}

		private fun handleSaved(title: String, description: String) {
			publish(
				Label.Saved(
					title = title,
					description = description,
				),
			)
		}

		private fun handleNavigateToConversation(chat: CreatedChat) {
			publish(
				Label.NavigateToConversation(
					chatId = chat.id,
					title = chat.title,
					corporate = true,
					personId = "",
				),
			)
		}

		private fun handleNavigateBack() {
			publish(Label.NavigateBack)
		}
	}

	private object ReducerImpl : Reducer<State, Msg> {

		@Suppress("LongMethod", "CyclomaticComplexMethod")
		override fun State.reduce(msg: Msg): State =
			when (msg) {
				is Msg.Loaded             -> {
					if (this != State.Initial) {
						this
					} else {
						State.Content(
							title = DisplayNameValidationItem(),
							description = "",
							login = UsernameValidationItem(),
							adding = false,
							members = emptyList(),
							photo = "",
							editing = false,
							chatId = "",
							uploading = false,
						)
					}
				}

				is Msg.Opened             -> {
					if (this != State.Initial) {
						this
					} else {
						State.Content(
							title = msg.title,
							description = msg.description,
							login = UsernameValidationItem(),
							adding = false,
							members = emptyList(),
							photo = msg.photo,
							editing = true,
							chatId = msg.chatId,
							uploading = false,
						)
					}
				}

				is Msg.TitleChanged       -> when (this) {
					is State.Content                -> copy(title = msg.title)
					is State.Error                  -> content.copy(title = msg.title)
					State.Initial, is State.Loading -> this
				}

				is Msg.DescriptionChanged -> when (this) {
					is State.Content                -> copy(description = msg.description)
					is State.Error                  -> content.copy(description = msg.description)
					State.Initial, is State.Loading -> this
				}

				is Msg.LoginChanged       -> when (this) {
					is State.Content                -> copy(login = msg.login)
					is State.Error                  -> content.copy(login = msg.login)
					State.Initial, is State.Loading -> this
				}

				is Msg.MembersOpened      -> when (this) {
					is State.Content                -> copy(adding = true)
					is State.Error                  -> content.copy(adding = true)
					State.Initial, is State.Loading -> this
				}

				is Msg.MemberRemoved      -> when (this) {
					is State.Content                -> copy(
						members = members.filter { person -> person.userId != msg.userId },
					)

					is State.Error                  -> content.copy(
						members = content.members.filter { person -> person.userId != msg.userId },
					)

					State.Initial, is State.Loading -> this
				}

				is Msg.DuplicateMember    -> when (this) {
					is State.Content                -> copy(
						login = UsernameValidationItem(),
						adding = false,
					)

					is State.Error                  -> content.copy(
						login = UsernameValidationItem(),
						adding = false,
					)

					State.Initial, is State.Loading -> this
				}

				is Msg.MemberAdding       -> when (this) {
					is State.Content                -> State.Loading(
						content = copy(login = msg.login),
					)

					is State.Error                  -> State.Loading(
						content = content.copy(login = msg.login),
					)

					State.Initial, is State.Loading -> this
				}

				is Msg.MemberAdded        -> {
					val loading = this as? State.Loading ?: return this

					loading.content.copy(
						login = UsernameValidationItem(),
						adding = false,
						members = loading.content.members + msg.person,
					)
				}

				is Msg.PhotoInstalling    -> when (this) {
					State.Initial    -> this
					is State.Content -> copy(uploading = true)
					is State.Loading -> copy(
						content = content.copy(uploading = true),
					)

					is State.Error   -> copy(
						content = content.copy(uploading = true),
					)
				}

				is Msg.PhotoInstalled     -> when (this) {
					State.Initial    -> this
					is State.Content -> copy(
						photo = msg.photo,
						uploading = false,
					)

					is State.Loading -> copy(
						content = content.copy(
							photo = msg.photo,
							uploading = false,
						),
					)

					is State.Error   -> copy(
						content = content.copy(
							photo = msg.photo,
							uploading = false,
						),
					)
				}

				is Msg.PhotoInstallFailed -> when (this) {
					State.Initial    -> this
					is State.Content -> copy(uploading = false)
					is State.Loading -> copy(
						content = content.copy(uploading = false),
					)

					is State.Error   -> copy(
						content = content.copy(uploading = false),
					)
				}

				is Msg.SaveInvalid        -> when (this) {
					is State.Content                -> copy(
						title = msg.title,
						login = UsernameValidationItem(),
						adding = false,
						members = emptyList(),
					)

					is State.Error                  -> content.copy(
						title = msg.title,
						login = UsernameValidationItem(),
						adding = false,
						members = emptyList(),
					)

					State.Initial, is State.Loading -> this
				}

				is Msg.CreateInvalid      -> when (this) {
					is State.Content                -> copy(title = msg.title)
					is State.Error                  -> content.copy(title = msg.title)
					State.Initial, is State.Loading -> this
				}

				is Msg.SaveStarted        -> when (this) {
					is State.Content                -> State.Loading(
						content = copy(
							title = msg.title,
							login = UsernameValidationItem(),
							adding = false,
							members = emptyList(),
						),
					)

					is State.Error                  -> State.Loading(
						content = content.copy(
							title = msg.title,
							login = UsernameValidationItem(),
							adding = false,
							members = emptyList(),
						),
					)

					State.Initial, is State.Loading -> this
				}

				is Msg.CreateStarted      -> when (this) {
					is State.Content                -> State.Loading(
						content = copy(title = msg.title),
					)

					is State.Error                  -> State.Loading(
						content = content.copy(title = msg.title),
					)

					State.Initial, is State.Loading -> this
				}

				is Msg.RequestHandled     -> {
					val loading = this as? State.Loading ?: return this
					loading.content
				}

				is Msg.RequestFailed      -> {
					val loading = this as? State.Loading ?: return this

					State.Error(
						content = loading.content,
						message = msg.message,
					)
				}
			}
	}
}