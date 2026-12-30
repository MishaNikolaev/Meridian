package com.nmichail.meridian.features.person.presentation

import com.arkivanov.mvikotlin.core.store.Reducer
import com.arkivanov.mvikotlin.core.store.Store
import com.arkivanov.mvikotlin.core.store.StoreFactory
import com.arkivanov.mvikotlin.logging.store.LoggingStoreFactory
import com.nmichail.meridian.component.photopicker.domain.usecase.SavePersonPhotoUseCase
import com.nmichail.meridian.core.network.error.presentation.BlockingErrorProcessResult
import com.nmichail.meridian.core.network.error.presentation.ErrorDelegate
import com.nmichail.meridian.core.network.error.userMessage
import com.nmichail.meridian.core.presentation.BaseExecutor
import com.nmichail.meridian.core.validation.capitalize.CapitalizeUseCase
import com.nmichail.meridian.features.person.domain.entity.PersonProfile
import com.nmichail.meridian.features.person.domain.usecase.LoadPersonUseCase
import com.nmichail.meridian.features.person.domain.usecase.ReadPersonUseCase
import com.nmichail.meridian.features.person.presentation.PersonStore.CannotOpenSelf
import com.nmichail.meridian.features.person.presentation.PersonStore.Intent
import com.nmichail.meridian.features.person.presentation.PersonStore.Label
import com.nmichail.meridian.features.person.presentation.PersonStore.State
import com.nmichail.meridian.shared.chat.domain.entity.ChatType
import com.nmichail.meridian.shared.chat.domain.usecase.CreateChatUseCase
import com.nmichail.meridian.shared.chat.domain.usecase.ReadChatsUseCase
import com.nmichail.meridian.shared.session.domain.usecase.GetUserIdUseCase
import javax.inject.Inject

class PersonStoreFactory @Inject constructor(
	private val storeFactory: StoreFactory,
	private val loadPersonUseCase: LoadPersonUseCase,
	private val readPersonUseCase: ReadPersonUseCase,
	private val savePersonPhotoUseCase: SavePersonPhotoUseCase,
	private val createChatUseCase: CreateChatUseCase,
	private val readChatsUseCase: ReadChatsUseCase,
	private val errorDelegate: ErrorDelegate,
	private val getUserIdUseCase: GetUserIdUseCase,
	private val capitalizeUseCase: CapitalizeUseCase,
) {

	internal fun create(): PersonStore =
		object : PersonStore, Store<Intent, State, Label> by LoggingStoreFactory(storeFactory).create(
			name = "PersonStore",
			initialState = State.Initial(
				userId = "",
				corporate = false,
			),
			executorFactory = {
				ExecutorImpl(
					loadPersonUseCase = loadPersonUseCase,
					readPersonUseCase = readPersonUseCase,
					savePersonPhotoUseCase = savePersonPhotoUseCase,
					createChatUseCase = createChatUseCase,
					readChatsUseCase = readChatsUseCase,
					errorDelegate = errorDelegate,
					getUserIdUseCase = getUserIdUseCase,
					capitalizeUseCase = capitalizeUseCase,
				)
			},
			reducer = ReducerImpl,
		) {}

	private sealed interface Action

	private sealed interface Msg {
		data class LoadStarted(
			val userId: String,
			val corporate: Boolean,
		) : Msg

		data class Loaded(
			val userId: String,
			val person: PersonProfile,
			val position: String,
			val corporate: Boolean,
		) : Msg

		data class LoadFailed(
			val message: Int,
		) : Msg

		data class CannotOpenSelfShown(
			val cannotOpenSelf: CannotOpenSelf,
		) : Msg

		data object CannotOpenSelfDismissed : Msg
	}

	private class ExecutorImpl(
		private val loadPersonUseCase: LoadPersonUseCase,
		private val readPersonUseCase: ReadPersonUseCase,
		private val savePersonPhotoUseCase: SavePersonPhotoUseCase,
		private val createChatUseCase: CreateChatUseCase,
		private val readChatsUseCase: ReadChatsUseCase,
		private val errorDelegate: ErrorDelegate,
		private val getUserIdUseCase: GetUserIdUseCase,
		private val capitalizeUseCase: CapitalizeUseCase,
	) : BaseExecutor<Intent, Action, State, Msg, Label>() {

		override fun executeIntent(intent: Intent) {
			when (intent) {
				is Intent.Load                 -> handleLoad(intent)
				is Intent.Back                 -> handleNavigateBack()
				is Intent.Write                -> handleOpen(video = null)
				is Intent.Call                 -> handleOpen(video = false)
				is Intent.Video                -> handleOpen(video = true)
				is Intent.OpenManager          -> handleOpenManager()
				is Intent.DismissCannotOpenSelf -> handleDismissCannotOpenSelf()
			}
		}

		private fun handleNavigateBack() {
			publish(Label.NavigateBack)
		}

		private fun handleOpenManager() {
			val current = state() as? State.Content ?: return

			if (current.managerId.isEmpty()) {
				return
			}

			handleNavigateToPerson(current.managerId)
		}

		private fun handleNavigateToPerson(userId: String) {
			publish(
				Label.NavigateToPerson(
					userId = userId,
					corporate = true,
				),
			)
		}

		private fun handleOpen(video: Boolean?) {
			val current = state() as? State.Content ?: return
			val userId = current.userId

			if (userId.isEmpty()) {
				return
			}

			val currentUserId = getUserIdUseCase().orEmpty()

			if (userId == currentUserId) {
				handleCannotOpenSelf(video)
				return
			}

			launchSafe {
				val directChat = readChatsUseCase()?.firstOrNull { chat ->
					chat.personId == userId && chat.type == ChatType.DIRECT
				}

				if (directChat != null) {
					handleNavigateToChat(
						chatId = directChat.id,
						title = directChat.title.ifBlank { current.name },
						corporate = directChat.corporate,
						userId = userId,
						video = video,
					)

					return@launchSafe
				}

				val chat = createChatUseCase(
					ChatType.DIRECT, "",
					listOf(userId)
				)

				handleNavigateToChat(
					chatId = chat.id,
					title = chat.title.ifBlank { current.name },
					corporate = chat.corporate,
					userId = userId,
					video = video,
				)
			} catch ::handleOpenFailure
		}

		private fun handleCannotOpenSelf(video: Boolean?) {
			if (video == null) {
				dispatch(Msg.CannotOpenSelfShown(cannotOpenSelf = CannotOpenSelf.Write))
			} else {
				dispatch(Msg.CannotOpenSelfShown(cannotOpenSelf = CannotOpenSelf.Call))
			}
		}

		private fun handleDismissCannotOpenSelf() {
			val current = state() as? State.Content ?: return

			if (current.cannotOpenSelf == null) {
				return
			}

			dispatch(Msg.CannotOpenSelfDismissed)
		}

		private fun handleNavigateToChat(
			chatId: String,
			title: String,
			corporate: Boolean,
			userId: String,
			video: Boolean?,
		) {
			if (video == null) {
				publish(
					Label.NavigateToConversation(
						chatId = chatId,
						title = title,
						corporate = corporate,
						personId = userId,
					),
				)
				return
			}

			publish(
				Label.NavigateToCall(
					chatId = chatId,
					title = title,
					personId = userId,
					video = video,
				),
			)
		}

		private fun handleLoad(intent: Intent.Load) {
			val current = state()

			if (current is State.Loading) {
				return
			}

			launchSafe {
				val person = readPersonUseCase(intent.userId)

				if (person == null) {
					dispatch(
						Msg.LoadStarted(
							userId = intent.userId,
							corporate = intent.corporate,
						),
					)
				} else {
					savePersonPhotoUseCase(intent.userId, person.photo)
					dispatch(
						Msg.Loaded(
							userId = intent.userId,
							person = person,
							position = capitalizeUseCase(person.position),
							corporate = intent.corporate,
						),
					)
				}

				val card = loadPersonUseCase(intent.userId)
				savePersonPhotoUseCase(intent.userId, card.photo)
				dispatch(
					Msg.Loaded(
						userId = intent.userId,
						person = card,
						position = capitalizeUseCase(card.position),
						corporate = intent.corporate,
					),
				)
			} catch ::handleOpenFailure
		}

		private fun handleOpenFailure(error: Exception) {
			if (state() is State.Content) {
				errorDelegate.processBlockingError(
					exception = error,
					retryIntent = Intent.Back,
					backIntent = Intent.Back,
				)

				return
			}

			handleLoadFailure(error)
		}

		private fun handleLoadFailure(error: Exception) {
			val result = errorDelegate.processBlockingError(
				exception = error,
				retryIntent = Intent.Back,
				backIntent = Intent.Back,
			)

			if (result is BlockingErrorProcessResult.Handled) {
				return
			}

			dispatch(
				Msg.LoadFailed(
					message = error.userMessage(),
				),
			)
		}
	}

	private object ReducerImpl : Reducer<State, Msg> {

		override fun State.reduce(msg: Msg): State =
			when (msg) {
				is Msg.LoadStarted              -> State.Loading(
					userId = msg.userId,
					corporate = msg.corporate,
				)

				is Msg.Loaded                   -> State.Content(
					userId = msg.userId,
					name = msg.person.name,
					position = msg.position,
					department = msg.person.department,
					division = msg.person.division,
					office = msg.person.office,
					server = msg.person.server,
					status = msg.person.status,
					vacationUntil = msg.person.vacationUntil,
					manager = msg.person.manager,
					managerId = msg.person.managerId,
					email = msg.person.email,
					phone = msg.person.phone,
					photo = msg.person.photo,
					online = msg.person.online,
					lastSeenAt = msg.person.lastSeenAt,
					corporate = corporatePerson(msg.corporate, msg.person),
					cannotOpenSelf = cannotOpenSelf,
				)

				is Msg.LoadFailed               -> State.Error(
					userId = userId,
					corporate = corporate,
					message = msg.message,
				)

				is Msg.CannotOpenSelfShown      -> {
					val content = this as? State.Content ?: return this
					content.copy(cannotOpenSelf = msg.cannotOpenSelf)
				}

				is Msg.CannotOpenSelfDismissed  -> {
					val content = this as? State.Content ?: return this
					content.copy(cannotOpenSelf = null)
				}
			}

		private fun corporatePerson(corporate: Boolean, person: PersonProfile): Boolean {
			return corporate || person.department.isNotEmpty() || person.position.isNotEmpty() || person.division.isNotEmpty()
		}
	}
}