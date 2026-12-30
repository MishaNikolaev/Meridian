package com.nmichail.meridian.features.profile.presentation

import com.arkivanov.mvikotlin.core.store.Reducer
import com.arkivanov.mvikotlin.core.store.Store
import com.arkivanov.mvikotlin.core.store.StoreFactory
import com.arkivanov.mvikotlin.logging.store.LoggingStoreFactory
import com.nmichail.meridian.component.photopicker.domain.usecase.InstallPhotoUseCase
import com.nmichail.meridian.component.photopicker.domain.usecase.SavePersonPhotoUseCase
import com.nmichail.meridian.core.network.error.presentation.BlockingErrorProcessResult
import com.nmichail.meridian.core.network.error.presentation.ErrorDelegate
import com.nmichail.meridian.core.network.error.userMessage
import com.nmichail.meridian.core.presentation.BaseExecutor
import com.nmichail.meridian.features.profile.domain.entity.ProfileAccount
import com.nmichail.meridian.features.profile.domain.usecase.LoadProfileUseCase
import com.nmichail.meridian.features.profile.domain.usecase.SaveStatusUseCase
import com.nmichail.meridian.features.profile.presentation.ProfileStore.Intent
import com.nmichail.meridian.features.profile.presentation.ProfileStore.Label
import com.nmichail.meridian.features.profile.presentation.ProfileStore.State
import com.nmichail.meridian.shared.push.domain.entity.PushSettings
import com.nmichail.meridian.shared.push.domain.usecase.GetPushSettingsUseCase
import com.nmichail.meridian.shared.push.domain.usecase.UpdatePushSettingsUseCase
import com.nmichail.meridian.shared.session.domain.usecase.LogoutUseCase
import javax.inject.Inject
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

class ProfileStoreFactory @Inject constructor(
	private val storeFactory: StoreFactory,
	private val loadProfileUseCase: LoadProfileUseCase,
	private val installPhotoUseCase: InstallPhotoUseCase,
	private val savePersonPhotoUseCase: SavePersonPhotoUseCase,
	private val saveStatusUseCase: SaveStatusUseCase,
	private val logoutUseCase: LogoutUseCase,
	private val getPushSettingsUseCase: GetPushSettingsUseCase,
	private val updatePushSettingsUseCase: UpdatePushSettingsUseCase,
	private val errorDelegate: ErrorDelegate,
) {

	internal fun create(): ProfileStore =
		object : ProfileStore, Store<Intent, State, Label> by LoggingStoreFactory(storeFactory).create(
			name = "ProfileStore",
			initialState = State.Initial(loggingOut = false),
			executorFactory = {
				ExecutorImpl(
					loadProfileUseCase = loadProfileUseCase,
					installPhotoUseCase = installPhotoUseCase,
					savePersonPhotoUseCase = savePersonPhotoUseCase,
					saveStatusUseCase = saveStatusUseCase,
					logoutUseCase = logoutUseCase,
					getPushSettingsUseCase = getPushSettingsUseCase,
					updatePushSettingsUseCase = updatePushSettingsUseCase,
					errorDelegate = errorDelegate,
				)
			},
			reducer = ReducerImpl,
		) {}

	private sealed interface Action

	private sealed interface Msg {
		data object LoadStarted : Msg

		data class Loaded(
			val profile: ProfileAccount,
			val settings: List<PushSettings>,
			val statusDraft: String?,
			val installing: Boolean,
			val savingStatus: Boolean,
			val photoSaved: Boolean,
			val updatingPushId: Int?,
		) : Msg

		data class LoadFailed(
			val message: Int,
		) : Msg

		data object LoggingOut : Msg

		data class StatusDraftStarted(
			val statusDraft: String,
		) : Msg

		data class StatusDraftChanged(
			val statusDraft: String,
		) : Msg

		data object StatusSaving : Msg

		data class StatusSaved(
			val status: String,
		) : Msg

		data object StatusSaveFailed : Msg

		data object PhotoInstalling : Msg

		data class PhotoInstalled(
			val photo: String,
		) : Msg

		data object PhotoInstallFailed : Msg

		data object PhotoSavedDismissed : Msg

		data class PushUpdating(
			val settings: List<PushSettings>,
			val updatingPushId: Int,
		) : Msg

		data class PushUpdated(
			val settings: List<PushSettings>,
		) : Msg

		data object PushUpdateFailed : Msg

		data class PushSettingsReloaded(
			val settings: List<PushSettings>,
		) : Msg
	}

	private class ExecutorImpl(
		private val loadProfileUseCase: LoadProfileUseCase,
		private val installPhotoUseCase: InstallPhotoUseCase,
		private val savePersonPhotoUseCase: SavePersonPhotoUseCase,
		private val saveStatusUseCase: SaveStatusUseCase,
		private val logoutUseCase: LogoutUseCase,
		private val getPushSettingsUseCase: GetPushSettingsUseCase,
		private val updatePushSettingsUseCase: UpdatePushSettingsUseCase,
		private val errorDelegate: ErrorDelegate,
	) : BaseExecutor<Intent, Action, State, Msg, Label>() {

		private companion object {

			const val STATUS_LIMIT = 140
		}

		private data class LoadedAccount(
			val profile: ProfileAccount,
			val settings: List<PushSettings>,
		)

		override fun executeIntent(intent: Intent) {
			when (intent) {
				is Intent.LoadInitialData      -> handleLoadInitialData()
				is Intent.OpenAbout            -> handleOpenAbout()
				is Intent.Logout               -> handleLogout()
				is Intent.InstallPhoto         -> handleInstallPhoto(intent)
				is Intent.StartStatus          -> handleStartStatus()
				is Intent.ChangeStatus         -> handleChangeStatus(intent.value)
				is Intent.SaveStatus           -> handleSaveStatus()
				is Intent.DismissPhotoSaved    -> handleDismissPhotoSaved()
				is Intent.OpenPlan             -> handleOpenPlan()
				is Intent.OpenManager          -> handleOpenManager()
				is Intent.TogglePushSetting    -> handleTogglePushSetting(intent)
				is Intent.OpenNetworkSelection -> handleOpenNetworkSelection()
			}
		}

		private fun handleLoadInitialData() {
			val current = state()
			val content = current as? State.Content

			if (
				current is State.Loading ||
				content?.statusDraft != null ||
				content?.savingStatus == true
			) {
				return
			}

			if (content?.installing == true || content?.updatingPushId != null) {
				return
			}

			if (content == null) {
				dispatch(Msg.LoadStarted)
			}

			launchSafe {
				val loaded = handleLoadAccount()
				val latest = state() as? State.Content

				savePersonPhotoUseCase(
					loaded.profile.userId,
					loaded.profile.photo
				)

				dispatch(
					Msg.Loaded(
						profile = loaded.profile,
						settings = loaded.settings,
						statusDraft = latest?.statusDraft,
						installing = latest?.installing ?: false,
						savingStatus = latest?.savingStatus ?: false,
						photoSaved = latest?.photoSaved ?: false,
						updatingPushId = latest?.updatingPushId,
					),
				)
			} catch { error ->
				handleRefreshFailure(error)
			}
		}

		private suspend fun handleLoadAccount(): LoadedAccount {
			return coroutineScope {
				val profileDeferred = async { loadProfileUseCase() }
				val settingsDeferred = async {
					try {
						getPushSettingsUseCase()
					} catch (_: Exception) {
						emptyList()
					}
				}

				LoadedAccount(
					profile = profileDeferred.await(),
					settings = settingsDeferred.await(),
				)
			}
		}

		private fun handleRefreshFailure(error: Exception) {
			if (state() is State.Content) {
				errorDelegate.processNonBlockingError(error)
				return
			}

			handleLoadFailure(error)
		}

		private fun handleTogglePushSetting(intent: Intent.TogglePushSetting) {
			val current = state() as? State.Content ?: return
			if (current.updatingPushId != null || current.vacationUntil.isNotEmpty()) {
				return
			}

			val updated = current.pushSettings.map { setting ->
				if (setting.id == intent.id) {
					setting.copy(enabled = intent.enabled)
				} else {
					setting
				}
			}

			dispatch(
				Msg.PushUpdating(
					settings = updated,
					updatingPushId = intent.id,
				),
			)

			launchSafe {
				val updatePushSettingsUseCase = updatePushSettingsUseCase(updated)

				dispatch(Msg.PushUpdated(settings = updatePushSettingsUseCase))
			} catch ::handlePushFailure
		}

		private fun handlePushFailure(error: Exception) {
			dispatch(Msg.PushUpdateFailed)

			errorDelegate.processNonBlockingError(error)

			launchSafe {
				val getPushSettingsUseCase = getPushSettingsUseCase()
				dispatch(Msg.PushSettingsReloaded(settings = getPushSettingsUseCase))
			} catch { _ -> }
		}

		private fun handleInstallPhoto(intent: Intent.InstallPhoto) {
			val current = state() as? State.Content ?: return

			if (current.installing) {
				return
			}

			dispatch(Msg.PhotoInstalling)

			launchSafe {
				val photo = installPhotoUseCase(
					intent.bytes,
					intent.type
				)
				val content = state() as? State.Content ?: return@launchSafe

				savePersonPhotoUseCase(
					content.userId,
					photo
				)

				dispatch(Msg.PhotoInstalled(photo = photo))
			} catch ::handleInstallFailure
		}

		private fun handleDismissPhotoSaved() {
			val current = state() as? State.Content ?: return

			if (!current.photoSaved) {
				return
			}

			dispatch(Msg.PhotoSavedDismissed)
		}

		private fun handleInstallFailure(error: Exception) {
			dispatch(Msg.PhotoInstallFailed)

			errorDelegate.processNonBlockingError(error)
		}

		private fun handleStartStatus() {
			val current = state() as? State.Content ?: return

			if (current.statusDraft != null) {
				return
			}

			dispatch(Msg.StatusDraftStarted(statusDraft = current.status))
		}

		private fun handleChangeStatus(value: String) {
			val current = state() as? State.Content ?: return

			if (current.statusDraft == null) {
				return
			}

			dispatch(Msg.StatusDraftChanged(statusDraft = value.take(n = STATUS_LIMIT)))
		}

		private fun handleSaveStatus() {
			val current = state() as? State.Content ?: return
			val status = current.statusDraft?.trim() ?: return

			if (current.savingStatus) {
				return
			}

			dispatch(Msg.StatusSaving)

			launchSafe {
				val saved = saveStatusUseCase(status)
				dispatch(Msg.StatusSaved(status = saved))
			} catch ::handleStatusFailure
		}

		private fun handleStatusFailure(error: Exception) {
			dispatch(Msg.StatusSaveFailed)

			errorDelegate.processNonBlockingError(error)
		}

		private fun handleOpenNetworkSelection() {
			publish(Label.NavigateToNetworkSelection)
		}

		private fun handleOpenAbout() {
			publish(Label.NavigateToAbout)
		}

		private fun handleOpenPlan() {
			publish(Label.NavigateToBusy)
		}

		private fun handleOpenManager() {
			val managerId = (state() as? State.Content)?.managerId.orEmpty()
			if (managerId.isEmpty()) {
				return
			}

			publish(Label.NavigateToPerson(userId = managerId))
		}

		private fun handleLogout() {
			val loggingOut = when (val currentState = state()) {
				is State.Initial -> currentState.loggingOut
				is State.Loading -> currentState.loggingOut
				is State.Content -> currentState.loggingOut
				is State.Error   -> currentState.loggingOut
			}

			if (loggingOut) {
				return
			}

			dispatch(Msg.LoggingOut)

			launchSafe {
				logoutUseCase()

				handleNavigateToWorkspace()
			} catch ::handleLogoutError
		}

		private fun handleNavigateToWorkspace() {
			publish(Label.NavigateToWorkspace)
		}

		private fun handleLogoutError(error: Exception) {
			handleNavigateToWorkspace()
		}

		private fun handleLoadFailure(error: Exception) {
			val result = errorDelegate.processBlockingError(
				exception = error,
				retryIntent = Intent.LoadInitialData,
				backIntent = null,
			)

			if (result is BlockingErrorProcessResult.NotHandled<*>) {
				dispatch(
					Msg.LoadFailed(
						message = error.userMessage(),
					),
				)
			}
		}
	}

	private object ReducerImpl : Reducer<State, Msg> {

		@Suppress("LongMethod", "CyclomaticComplexMethod")
		override fun State.reduce(msg: Msg): State =
			when (msg) {
				is Msg.LoadStarted          -> State.Loading(loggingOut = loggingOut())

				is Msg.Loaded               -> State.Content(
					name = msg.profile.name,
					email = msg.profile.email,
					status = msg.profile.status,
					vacationUntil = msg.profile.vacationUntil,
					statusDraft = msg.statusDraft,
					position = msg.profile.position,
					department = msg.profile.department,
					division = msg.profile.division,
					manager = msg.profile.manager,
					managerId = msg.profile.managerId,
					host = msg.profile.host,
					photo = msg.profile.photo,
					userId = msg.profile.userId,
					online = msg.profile.online,
					lastSeenAt = msg.profile.lastSeenAt,
					installing = msg.installing,
					savingStatus = msg.savingStatus,
					photoSaved = msg.photoSaved,
					loggingOut = loggingOut(),
					pushSettings = msg.settings,
					updatingPushId = msg.updatingPushId,
				)

				is Msg.LoadFailed           -> State.Error(
					message = msg.message,
					loggingOut = loggingOut(),
				)

				is Msg.LoggingOut           -> when (this) {
					is State.Initial -> copy(loggingOut = true)
					is State.Loading -> copy(loggingOut = true)
					is State.Content -> copy(loggingOut = true)
					is State.Error   -> copy(loggingOut = true)
				}

				is Msg.StatusDraftStarted   -> {
					val content = this as? State.Content ?: return this
					content.copy(statusDraft = msg.statusDraft)
				}

				is Msg.StatusDraftChanged   -> {
					val content = this as? State.Content ?: return this
					content.copy(statusDraft = msg.statusDraft)
				}

				is Msg.StatusSaving         -> {
					val content = this as? State.Content ?: return this
					content.copy(savingStatus = true)
				}

				is Msg.StatusSaved          -> {
					val content = this as? State.Content ?: return this

					content.copy(
						status = msg.status,
						statusDraft = null,
						savingStatus = false,
					)
				}

				is Msg.StatusSaveFailed     -> {
					val content = this as? State.Content ?: return this
					content.copy(savingStatus = false)
				}

				is Msg.PhotoInstalling      -> {
					val content = this as? State.Content ?: return this

					content.copy(
						installing = true,
						photoSaved = false,
					)
				}

				is Msg.PhotoInstalled       -> {
					val content = this as? State.Content ?: return this

					content.copy(
						photo = msg.photo,
						installing = false,
						photoSaved = true,
					)
				}

				is Msg.PhotoInstallFailed   -> {
					val content = this as? State.Content ?: return this
					content.copy(installing = false)
				}

				is Msg.PhotoSavedDismissed  -> {
					val content = this as? State.Content ?: return this
					content.copy(photoSaved = false)
				}

				is Msg.PushUpdating         -> {
					val content = this as? State.Content ?: return this

					content.copy(
						pushSettings = msg.settings,
						updatingPushId = msg.updatingPushId,
					)
				}

				is Msg.PushUpdated          -> {
					val content = this as? State.Content ?: return this

					content.copy(
						pushSettings = msg.settings,
						updatingPushId = null,
					)
				}

				is Msg.PushUpdateFailed     -> {
					val content = this as? State.Content ?: return this
					content.copy(updatingPushId = null)
				}

				is Msg.PushSettingsReloaded -> {
					val content = this as? State.Content ?: return this
					content.copy(pushSettings = msg.settings)
				}
			}

		private fun State.loggingOut(): Boolean {
			return when (this) {
				is State.Initial -> loggingOut
				is State.Loading -> loggingOut
				is State.Content -> loggingOut
				is State.Error   -> loggingOut
			}
		}
	}
}