package com.nmichail.meridian.features.registration.presentation

import com.arkivanov.mvikotlin.core.store.Reducer
import com.arkivanov.mvikotlin.core.store.Store
import com.arkivanov.mvikotlin.core.store.StoreFactory
import com.arkivanov.mvikotlin.logging.store.LoggingStoreFactory
import com.nmichail.meridian.core.network.error.userMessage
import com.nmichail.meridian.core.presentation.BaseExecutor
import com.nmichail.meridian.core.validation.DefaultValidationState
import com.nmichail.meridian.core.validation.displayName.DisplayNameValidationItem
import com.nmichail.meridian.core.validation.displayName.ValidateDisplayNameUseCase
import com.nmichail.meridian.core.validation.displayName.isValid
import com.nmichail.meridian.core.validation.password.PasswordValidationItem
import com.nmichail.meridian.core.validation.password.ValidatePasswordUseCase
import com.nmichail.meridian.core.validation.password.isValid
import com.nmichail.meridian.core.validation.username.UsernameValidationItem
import com.nmichail.meridian.core.validation.username.ValidateUsernameUseCase
import com.nmichail.meridian.core.validation.username.isValid
import com.nmichail.meridian.features.registration.domain.entity.RegistrationData
import com.nmichail.meridian.features.registration.domain.usecase.RegisterUseCase
import com.nmichail.meridian.features.registration.presentation.RegistrationStore.Intent
import com.nmichail.meridian.features.registration.presentation.RegistrationStore.Label
import com.nmichail.meridian.features.registration.presentation.RegistrationStore.State
import javax.inject.Inject

class RegistrationStoreFactory @Inject constructor(
	private val storeFactory: StoreFactory,
	private val registerUseCase: RegisterUseCase,
	private val validateUsernameUseCase: ValidateUsernameUseCase,
	private val validateDisplayNameUseCase: ValidateDisplayNameUseCase,
	private val validatePasswordUseCase: ValidatePasswordUseCase,
) {

	internal fun create(): RegistrationStore =
		object : RegistrationStore, Store<Intent, State, Label> by LoggingStoreFactory(storeFactory).create(
			name = "RegistrationStore",
			initialState = State.Initial,
			executorFactory = {
				ExecutorImpl(
					registerUseCase = registerUseCase,
					validateUsernameUseCase = validateUsernameUseCase,
					validateDisplayNameUseCase = validateDisplayNameUseCase,
					validatePasswordUseCase = validatePasswordUseCase,
				)
			},
			reducer = ReducerImpl,
		) {}

	private sealed interface Action

	private sealed interface Msg {
		data class ContentChanged(
			val username: UsernameValidationItem,
			val displayName: DisplayNameValidationItem,
			val password: PasswordValidationItem,
		) : Msg

		data class Loading(
			val username: UsernameValidationItem,
			val displayName: DisplayNameValidationItem,
			val password: PasswordValidationItem,
		) : Msg

		data class RegisterFailed(
			val message: Int,
		) : Msg
	}

	private class ExecutorImpl(
		private val registerUseCase: RegisterUseCase,
		private val validateUsernameUseCase: ValidateUsernameUseCase,
		private val validateDisplayNameUseCase: ValidateDisplayNameUseCase,
		private val validatePasswordUseCase: ValidatePasswordUseCase,
	) : BaseExecutor<Intent, Action, State, Msg, Label>() {

		override fun executeIntent(intent: Intent) {
			when (intent) {
				is Intent.ChangeUsername    -> handleChangeUsername(intent.value)
				is Intent.ChangeDisplayName -> handleChangeDisplayName(intent.value)
				is Intent.ChangePassword    -> handleChangePassword(intent.value)
				is Intent.Submit            -> handleSubmit()
				is Intent.OpenSignIn        -> handleNavigateToSignIn()
				is Intent.OpenWorkspace     -> handleNavigateToWorkspace()
				is Intent.NavigateBack      -> handleNavigateBack()
			}
		}

		private fun handleChangeUsername(value: String) {
			val username = validateUsernameUseCase(value)

			when (val current = state()) {
				is State.Loading -> return
				State.Initial    -> dispatch(
					Msg.ContentChanged(
						username = username,
						displayName = DisplayNameValidationItem(),
						password = PasswordValidationItem(),
					),
				)

				is State.Content -> dispatch(
					Msg.ContentChanged(
						username = username,
						displayName = current.displayName,
						password = current.password,
					),
				)

				is State.Error   -> dispatch(
					Msg.ContentChanged(
						username = username,
						displayName = current.displayName,
						password = current.password,
					),
				)
			}
		}

		private fun handleChangeDisplayName(value: String) {
			val displayName = validateDisplayNameUseCase(value)

			when (val current = state()) {
				is State.Loading -> return
				State.Initial    -> dispatch(
					Msg.ContentChanged(
						username = UsernameValidationItem(),
						displayName = displayName,
						password = PasswordValidationItem(),
					),
				)

				is State.Content -> dispatch(
					Msg.ContentChanged(
						username = current.username,
						displayName = displayName,
						password = current.password,
					),
				)

				is State.Error   -> dispatch(
					Msg.ContentChanged(
						username = current.username,
						displayName = displayName,
						password = current.password,
					),
				)
			}
		}

		private fun handleChangePassword(value: String) {
			val password = PasswordValidationItem(
				data = value,
				validationState = DefaultValidationState.Unverified,
			)

			when (val current = state()) {
				is State.Loading -> return
				State.Initial    -> dispatch(
					Msg.ContentChanged(
						username = UsernameValidationItem(),
						displayName = DisplayNameValidationItem(),
						password = password,
					),
				)

				is State.Content -> dispatch(
					Msg.ContentChanged(
						username = current.username,
						displayName = current.displayName,
						password = password,
					),
				)

				is State.Error   -> dispatch(
					Msg.ContentChanged(
						username = current.username,
						displayName = current.displayName,
						password = password,
					),
				)
			}
		}

		private fun handleSubmit() {
			when (val current = state()) {
				is State.Loading -> return
				State.Initial    -> handleRegister(
					usernameData = "",
					displayNameData = "",
					passwordData = "",
				)

				is State.Content -> handleRegister(
					usernameData = current.username.data,
					displayNameData = current.displayName.data,
					passwordData = current.password.data,
				)

				is State.Error   -> handleRegister(
					usernameData = current.username.data,
					displayNameData = current.displayName.data,
					passwordData = current.password.data,
				)
			}
		}

		private fun handleRegister(
			usernameData: String,
			displayNameData: String,
			passwordData: String,
		) {
			val username = validateUsernameUseCase(usernameData)
			val displayName = validateDisplayNameUseCase(displayNameData)
			val password = validatePasswordUseCase(passwordData)

			if (!username.isValid() || !displayName.isValid() || !password.isValid()) {
				dispatch(
					Msg.ContentChanged(
						username = username,
						displayName = displayName,
						password = password,
					),
				)
				return
			}

			dispatch(
				Msg.Loading(
					username = username,
					displayName = displayName,
					password = password,
				),
			)

			launchSafe {
				registerUseCase(
					RegistrationData(
						username = username.data.trim(),
						displayName = displayName.data.trim(),
						password = password.data,
					),
				)
				handleNavigateToHome()
			} catch ::handleRegistrationFailure
		}

		private fun handleRegistrationFailure(error: Exception) {
			if (state() !is State.Loading) {
				return
			}

			dispatch(
				Msg.RegisterFailed(
					message = error.userMessage(),
				),
			)
		}

		private fun handleNavigateToHome() {
			publish(Label.NavigateToHome)
		}

		private fun handleNavigateToSignIn() {
			publish(Label.NavigateToSignIn)
		}

		private fun handleNavigateToWorkspace() {
			publish(Label.NavigateToWorkspace)
		}

		private fun handleNavigateBack() {
			publish(Label.NavigateBack)
		}
	}

	private object ReducerImpl : Reducer<State, Msg> {

		override fun State.reduce(msg: Msg): State =
			when (msg) {
				is Msg.ContentChanged -> State.Content(
					username = msg.username,
					displayName = msg.displayName,
					password = msg.password,
				)

				is Msg.Loading        -> State.Loading(
					username = msg.username,
					displayName = msg.displayName,
					password = msg.password,
				)

				is Msg.RegisterFailed -> {
					val loading = this as? State.Loading ?: return this

					State.Error(
						username = loading.username,
						displayName = loading.displayName,
						password = loading.password,
						message = msg.message,
					)
				}
			}
	}
}