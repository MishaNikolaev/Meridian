package com.nmichail.meridian.features.profile.presentation

import com.nmichail.meridian.component.photopicker.domain.usecase.InstallPhotoUseCase
import com.nmichail.meridian.component.photopicker.domain.usecase.SavePersonPhotoUseCase
import com.nmichail.meridian.core.network.error.presentation.BlockingErrorProcessResult
import com.nmichail.meridian.core.network.error.presentation.ErrorDelegate
import com.nmichail.meridian.core.network.error.userMessage
import com.nmichail.meridian.core.presentation.BaseViewModel
import com.nmichail.meridian.features.profile.domain.entity.ProfileAccount
import com.nmichail.meridian.features.profile.domain.usecase.LoadProfileUseCase
import com.nmichail.meridian.features.profile.domain.usecase.SaveStatusUseCase
import com.nmichail.meridian.shared.push.domain.entity.PushSettings
import com.nmichail.meridian.shared.push.domain.usecase.GetPushSettingsUseCase
import com.nmichail.meridian.shared.push.domain.usecase.UpdatePushSettingsUseCase
import com.nmichail.meridian.shared.session.domain.usecase.LogoutUseCase
import javax.inject.Inject
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

class ProfileViewModel @Inject constructor(
	private val loadProfileUseCase: LoadProfileUseCase,
	private val installPhotoUseCase: InstallPhotoUseCase,
	private val savePersonPhotoUseCase: SavePersonPhotoUseCase,
	private val saveStatusUseCase: SaveStatusUseCase,
	private val logoutUseCase: LogoutUseCase,
	private val getPushSettingsUseCase: GetPushSettingsUseCase,
	private val updatePushSettingsUseCase: UpdatePushSettingsUseCase,
	private val errorDelegate: ErrorDelegate,
	private val router: ProfileRouter,
) : BaseViewModel<ProfileState, ProfileIntent, Nothing>() {

	private companion object {

		const val STATUS_LIMIT = 140
	}

	private data class LoadedAccount(
		val profile: ProfileAccount,
		val settings: List<PushSettings>,
	)

	override fun initState(): ProfileState = ProfileState.Initial(loggingOut = false)

	override fun applyIntent(intent: ProfileIntent) {
		when (intent) {
			is ProfileIntent.LoadInitialData      -> handleLoadInitialData()
			is ProfileIntent.OpenAbout            -> handleOpenAbout()
			is ProfileIntent.Logout               -> handleLogout()
			is ProfileIntent.InstallPhoto         -> handleInstallPhoto(intent)
			is ProfileIntent.StartStatus          -> handleStartStatus()
			is ProfileIntent.ChangeStatus         -> handleChangeStatus(intent.value)
			is ProfileIntent.SaveStatus           -> handleSaveStatus()
			is ProfileIntent.DismissPhotoSaved    -> handleDismissPhotoSaved()
			is ProfileIntent.OpenPlan             -> handleOpenPlan()
			is ProfileIntent.OpenManager          -> handleOpenManager()
			is ProfileIntent.TogglePushSetting    -> handleTogglePushSetting(intent)
			is ProfileIntent.OpenNetworkSelection -> handleOpenNetworkSelection()
		}
	}

	private fun handleLoadInitialData() {
		val current = state.value

		if (current is ProfileState.Loading || current.busy()) {
			return
		}

		if (current !is ProfileState.Content) {
			setState(ProfileState.Loading(loggingOut = current.loggingOut()))
		}

		launchTry {
			val loaded = loadAccount()
			val content = state.value as? ProfileState.Content

			savePersonPhotoUseCase(loaded.profile.userId, loaded.profile.photo)

			setState(
				ProfileState.Content(
					name = loaded.profile.name,
					email = loaded.profile.email,
					status = loaded.profile.status,
					vacationUntil = loaded.profile.vacationUntil,
					statusDraft = content?.statusDraft,
					position = loaded.profile.position,
					department = loaded.profile.department,
					division = loaded.profile.division,
					manager = loaded.profile.manager,
					managerId = loaded.profile.managerId,
					host = loaded.profile.host,
					photo = loaded.profile.photo,
					userId = loaded.profile.userId,
					online = loaded.profile.online,
					lastSeenAt = loaded.profile.lastSeenAt,
					installing = content?.installing ?: false,
					savingStatus = content?.savingStatus ?: false,
					photoSaved = content?.photoSaved ?: false,
					loggingOut = state.value.loggingOut(),
					pushSettings = loaded.settings,
					updatingPushId = content?.updatingPushId,
				),
			)
		} catch { error ->
			handleRefreshFailure(error)
		}
	}

	private suspend fun loadAccount() = coroutineScope {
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

	private fun handleRefreshFailure(error: Exception) {
		if (state.value is ProfileState.Content) {
			errorDelegate.processNonBlockingError(error)
			return
		}

		handleLoadFailure(error)
	}

	private fun ProfileState.busy(): Boolean {
		val content = this as? ProfileState.Content ?: return false

		return content.statusDraft != null ||
			content.savingStatus ||
			content.installing ||
			content.updatingPushId != null
	}

	private fun handleTogglePushSetting(intent: ProfileIntent.TogglePushSetting) {
		val current = state.value as? ProfileState.Content ?: return
		if (current.updatingPushId != null || current.vacationUntil.isNotEmpty()) {
			return
		}

		val updated = current.pushSettings.map { setting ->
			if (setting.id == intent.id) setting.copy(enabled = intent.enabled) else setting
		}

		setState(current.copy(pushSettings = updated, updatingPushId = intent.id))

		launchTry {
			val saved = updatePushSettingsUseCase(updated)

			val content = state.value as? ProfileState.Content ?: return@launchTry

			setState(
				content.copy(
					pushSettings = saved,
					updatingPushId = null,
				),
			)
		} catch ::handlePushFailure
	}

	private fun handlePushFailure(error: Exception) {
		val current = state.value as? ProfileState.Content
		if (current != null) {
			setState(current.copy(updatingPushId = null))
		}

		errorDelegate.processNonBlockingError(error)

		launchTry {
			val settings = getPushSettingsUseCase()
			val content = state.value as? ProfileState.Content ?: return@launchTry
			setState(content.copy(pushSettings = settings))
		} catch { _ -> }
	}

	private fun handleInstallPhoto(intent: ProfileIntent.InstallPhoto) {
		val current = state.value as? ProfileState.Content ?: return

		if (current.installing) {
			return
		}

		setState(current.copy(installing = true, photoSaved = false))

		launchTry {
			val photo = installPhotoUseCase(intent.bytes, intent.type)
			val content = state.value as? ProfileState.Content ?: return@launchTry

			savePersonPhotoUseCase(content.userId, photo)

			setState(content.copy(photo = photo, installing = false, photoSaved = true))
		} catch ::handleInstallFailure
	}

	private fun handleDismissPhotoSaved() {
		val current = state.value as? ProfileState.Content ?: return

		if (!current.photoSaved) {
			return
		}

		setState(current.copy(photoSaved = false))
	}

	private fun handleInstallFailure(error: Exception) {
		val current = state.value as? ProfileState.Content

		if (current != null) {
			setState(current.copy(installing = false))
		}

		errorDelegate.processNonBlockingError(error)
	}

	private fun handleStartStatus() {
		val current = state.value as? ProfileState.Content ?: return

		if (current.statusDraft != null) {
			return
		}

		setState(current.copy(statusDraft = current.status))
	}

	private fun handleChangeStatus(value: String) {
		val current = state.value as? ProfileState.Content ?: return

		if (current.statusDraft == null) {
			return
		}

		setState(current.copy(statusDraft = value.take(n = STATUS_LIMIT)))
	}

	private fun handleSaveStatus() {
		val current = state.value as? ProfileState.Content ?: return
		val status = current.statusDraft?.trim() ?: return

		if (current.savingStatus) {
			return
		}

		setState(current.copy(savingStatus = true))

		launchTry {
			val saved = saveStatusUseCase(status)
			val content = state.value as? ProfileState.Content ?: return@launchTry

			setState(content.copy(status = saved, statusDraft = null, savingStatus = false))
		} catch ::handleStatusFailure
	}

	private fun handleStatusFailure(error: Exception) {
		val current = state.value as? ProfileState.Content

		if (current != null) {
			setState(current.copy(savingStatus = false))
		}

		errorDelegate.processNonBlockingError(error)
	}

	private fun handleOpenNetworkSelection() {
		router.navigateToNetworkSelection()
	}

	private fun handleOpenAbout() {
		router.navigateToAbout()
	}

	private fun handleOpenPlan() {
		router.navigateToBusy()
	}

	private fun handleOpenManager() {
		val managerId = (state.value as? ProfileState.Content)?.managerId.orEmpty()
		if (managerId.isEmpty()) {
			return
		}

		router.navigateToPerson(managerId)
	}

	private fun handleLogout() {
		if (state.value.loggingOut()) {
			return
		}

		setState(state.value.withLoggingOut())

		launchTry {
			logoutUseCase()

			handleNavigateToWorkspace()
		} catch ::handleLogoutError
	}

	private fun handleNavigateToWorkspace() {
		router.navigateToWorkspace()
	}

	private fun handleLogoutError(error: Exception) {
		handleNavigateToWorkspace()
	}

	private fun handleLoadFailure(error: Exception) {
		val result = errorDelegate.processBlockingError(
			exception = error,
			retryIntent = ProfileIntent.LoadInitialData,
			backIntent = null,
		)

		if (result is BlockingErrorProcessResult.NotHandled<*>) {
			setState(
				ProfileState.Error(
					message = error.userMessage(),
					loggingOut = state.value.loggingOut(),
				),
			)
		}
	}

	private fun ProfileState.loggingOut(): Boolean = when (this) {
		is ProfileState.Initial -> loggingOut
		is ProfileState.Loading -> loggingOut
		is ProfileState.Content -> loggingOut
		is ProfileState.Error   -> loggingOut
	}

	private fun ProfileState.withLoggingOut(): ProfileState = when (this) {
		is ProfileState.Initial -> copy(loggingOut = true)
		is ProfileState.Loading -> copy(loggingOut = true)
		is ProfileState.Content -> copy(loggingOut = true)
		is ProfileState.Error   -> copy(loggingOut = true)
	}
}
