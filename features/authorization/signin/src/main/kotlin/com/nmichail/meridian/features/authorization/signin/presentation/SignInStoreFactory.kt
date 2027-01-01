package com.nmichail.meridian.features.authorization.signin.presentation

import com.arkivanov.mvikotlin.core.store.Reducer
import com.arkivanov.mvikotlin.core.store.Store
import com.arkivanov.mvikotlin.core.store.StoreFactory
import com.arkivanov.mvikotlin.logging.store.LoggingStoreFactory
import com.nmichail.meridian.core.network.error.userMessage
import com.nmichail.meridian.core.presentation.BaseExecutor
import com.nmichail.meridian.core.validation.DefaultValidationState
import com.nmichail.meridian.core.validation.password.PasswordValidationItem
import com.nmichail.meridian.core.validation.password.ValidatePasswordUseCase
import com.nmichail.meridian.core.validation.password.isValid
import com.nmichail.meridian.core.validation.username.UsernameValidationItem
import com.nmichail.meridian.core.validation.username.ValidateUsernameUseCase
import com.nmichail.meridian.core.validation.username.isValid
import com.nmichail.meridian.features.authorization.signin.presentation.SignInStore.Intent
import com.nmichail.meridian.features.authorization.signin.presentation.SignInStore.Label
import com.nmichail.meridian.features.authorization.signin.presentation.SignInStore.State
import com.nmichail.meridian.shared.session.domain.usecase.SignInUseCase
import javax.inject.Inject

class SignInStoreFactory @Inject constructor(
	private val storeFactory: StoreFactory,
	private val signInUseCase: SignInUseCase,
	private val validateUsernameUseCase: ValidateUsernameUseCase,
	private val validatePasswordUseCase: ValidatePasswordUseCase,
) {

	internal fun create(): SignInStore =
		object : SignInStore, Store<Intent, State, Label> by LoggingStoreFactory(storeFactory).create(
			name = "SignInStore",
			initialState = State.Initial,
			executorFactory = {
				ExecutorImpl(
					signInUseCase = signInUseCase,
					validateUsernameUseCase = validateUsernameUseCase,
					validatePasswordUseCase = validatePasswordUseCase,
				)
			},
			reducer = ReducerImpl,
		) {}

	private sealed interface Action

	private sealed interface Msg {
		data class ContentChanged(
			val username: UsernameValidationItem,
			val password: PasswordValidationItem,
		) : Msg

		data class Loading(
			val username: UsernameValidationItem,
			val password: PasswordValidationItem,
		) : Msg

		data class SignInFailed(
			val message: Int,
		) : Msg
	}

	private class ExecutorImpl(
		private val signInUseCase: SignInUseCase,
		private val validateUsernameUseCase: ValidateUsernameUseCase,
		private val validatePasswordUseCase: ValidatePasswordUseCase,
	) : BaseExecutor<Intent, Action, State, Msg, Label>() {

		override fun executeIntent(intent: Intent) {
			when (intent) {
				is Intent.ChangeUsername   -> handleChangeUsername(intent.value)
				is Intent.ChangePassword   -> handleChangePassword(intent.value)
				is Intent.Submit           -> handleSubmit()
				is Intent.OpenRegistration -> handleNavigateToRegistration()
				is Intent.OpenWorkspace    -> handleNavigateToWorkspace()
				is Intent.NavigateBack     -> handleNavigateBack()
			}
		}

		private fun handleChangeUsername(value: String) {
			val username = validateUsernameUseCase(value)

			when (val current = state()) {
				is State.Loading -> return
				State.Initial    -> dispatch(
					Msg.ContentChanged(
						username = username,
						password = PasswordValidationItem(),
					),
				)

				is State.Content -> dispatch(
					Msg.ContentChanged(
						username = username,
						password = current.password,
					),
				)

				is State.Error   -> dispatch(
					Msg.ContentChanged(
						username = username,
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
						password = password,
					),
				)

				is State.Content -> dispatch(
					Msg.ContentChanged(
						username = current.username,
						password = password,
					),
				)

				is State.Error   -> dispatch(
					Msg.ContentChanged(
						username = current.username,
						password = password,
					),
				)
			}
		}

		private fun handleSubmit() {
			when (val current = state()) {
				is State.Loading -> return
				State.Initial    -> handleSignIn(
					usernameData = "",
					passwordData = "",
				)

				is State.Content -> handleSignIn(
					usernameData = current.username.data,
					passwordData = current.password.data,
				)

				is State.Error   -> handleSignIn(
					usernameData = current.username.data,
					passwordData = current.password.data,
				)
			}
		}

		private fun handleSignIn(usernameData: String, passwordData: String) {
			val username = validateUsernameUseCase(usernameData)
			val password = validatePasswordUseCase(passwordData)

			if (!username.isValid() || !password.isValid()) {
				dispatch(
					Msg.ContentChanged(
						username = username,
						password = password,
					),
				)
				return
			}

			dispatch(
				Msg.Loading(
					username = username,
					password = password,
				),
			)

			launchSafe {
				signInUseCase(
					username.data.trim(),
					password.data,
				)
				handleNavigateToHome()
			} catch ::handleSignInFailure
		}

		private fun handleSignInFailure(error: Exception) {
			if (state() !is State.Loading) {
				return
			}

			dispatch(
				Msg.SignInFailed(
					message = error.userMessage(),
				),
			)
		}

		private fun handleNavigateToHome() {
			publish(Label.NavigateToHome)
		}

		private fun handleNavigateToRegistration() {
			publish(Label.NavigateToRegistration)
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
					password = msg.password,
				)

				is Msg.Loading        -> State.Loading(
					username = msg.username,
					password = msg.password,
				)

				is Msg.SignInFailed   -> {
					val loading = this as? State.Loading ?: return this

					State.Error(
						username = loading.username,
						password = loading.password,
						message = msg.message,
					)
				}
			}
	}
}