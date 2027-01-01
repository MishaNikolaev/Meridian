package com.nmichail.meridian.features.authorization.workspace.presentation

import com.arkivanov.mvikotlin.core.store.Reducer
import com.arkivanov.mvikotlin.core.store.Store
import com.arkivanov.mvikotlin.core.store.StoreFactory
import com.arkivanov.mvikotlin.logging.store.LoggingStoreFactory
import com.nmichail.meridian.component.ui.R as UiR
import com.nmichail.meridian.core.network.config.NetworkConfig
import com.nmichail.meridian.core.network.error.userMessage
import com.nmichail.meridian.core.presentation.BaseExecutor
import com.nmichail.meridian.core.validation.email.ValidateEmailUseCase
import com.nmichail.meridian.core.validation.email.isValid
import com.nmichail.meridian.core.validation.notEmpty.ValidateNotEmptyUseCase
import com.nmichail.meridian.core.validation.notEmpty.isValid
import com.nmichail.meridian.core.validation.password.ValidatePasswordUseCase
import com.nmichail.meridian.core.validation.password.isValid
import com.nmichail.meridian.features.authorization.workspace.R
import com.nmichail.meridian.features.authorization.workspace.presentation.WorkspaceStore.Intent
import com.nmichail.meridian.features.authorization.workspace.presentation.WorkspaceStore.Label
import com.nmichail.meridian.features.authorization.workspace.presentation.WorkspaceStore.State
import com.nmichail.meridian.shared.session.domain.usecase.SignInWorkspaceUseCase
import javax.inject.Inject

class WorkspaceStoreFactory @Inject constructor(
	private val storeFactory: StoreFactory,
	private val signInWorkspaceUseCase: SignInWorkspaceUseCase,
	private val validateNotEmptyUseCase: ValidateNotEmptyUseCase,
	private val validateEmailUseCase: ValidateEmailUseCase,
	private val validatePasswordUseCase: ValidatePasswordUseCase,
	private val networkConfig: NetworkConfig,
) {

	internal fun create(): WorkspaceStore =
		object : WorkspaceStore, Store<Intent, State, Label> by LoggingStoreFactory(storeFactory).create(
			name = "WorkspaceStore",
			initialState = State.Initial(
				devEnabled = networkConfig.canSelectMode,
			),
			executorFactory = {
				ExecutorImpl(
					signInWorkspaceUseCase = signInWorkspaceUseCase,
					validateNotEmptyUseCase = validateNotEmptyUseCase,
					validateEmailUseCase = validateEmailUseCase,
					validatePasswordUseCase = validatePasswordUseCase,
				)
			},
			reducer = ReducerImpl,
		) {}

	private sealed interface Action

	private sealed interface Msg {
		data class ContentChanged(
			val host: String,
			val email: String,
			val password: String,
			val devEnabled: Boolean,
		) : Msg

		data class Loading(
			val host: String,
			val email: String,
			val password: String,
			val devEnabled: Boolean,
		) : Msg

		data class SignInFailed(
			val host: String,
			val email: String,
			val password: String,
			val devEnabled: Boolean,
			val message: Int,
		) : Msg
	}

	private class ExecutorImpl(
		private val signInWorkspaceUseCase: SignInWorkspaceUseCase,
		private val validateNotEmptyUseCase: ValidateNotEmptyUseCase,
		private val validateEmailUseCase: ValidateEmailUseCase,
		private val validatePasswordUseCase: ValidatePasswordUseCase,
	) : BaseExecutor<Intent, Action, State, Msg, Label>() {

		override fun executeIntent(intent: Intent) {
			when (intent) {
				is Intent.ChangeHost           -> handleChangeHost(intent.value)
				is Intent.ChangeEmail          -> handleChangeEmail(intent.value)
				is Intent.ChangePassword       -> handleChangePassword(intent.value)
				is Intent.Submit               -> handleSubmit()
				is Intent.OpenExternalSignIn   -> handleNavigateToSignIn()
				is Intent.NavigateBack         -> handleNavigateBack()
				is Intent.OpenNetworkSelection -> handleNavigateToNetworkSelection()
				is Intent.DismissError         -> handleDismissError()
			}
		}

		private fun handleChangeHost(value: String) {
			when (val current = state()) {
				is State.Loading -> return
				is State.Initial -> dispatch(
					Msg.ContentChanged(
						host = value,
						email = "",
						password = "",
						devEnabled = current.devEnabled,
					),
				)

				is State.Content -> dispatch(
					Msg.ContentChanged(
						host = value,
						email = current.email,
						password = current.password,
						devEnabled = current.devEnabled,
					),
				)

				is State.Error   -> dispatch(
					Msg.ContentChanged(
						host = value,
						email = current.email,
						password = current.password,
						devEnabled = current.devEnabled,
					),
				)
			}
		}

		private fun handleChangeEmail(value: String) {
			when (val current = state()) {
				is State.Loading -> return
				is State.Initial -> dispatch(
					Msg.ContentChanged(
						host = "",
						email = value,
						password = "",
						devEnabled = current.devEnabled,
					),
				)

				is State.Content -> dispatch(
					Msg.ContentChanged(
						host = current.host,
						email = value,
						password = current.password,
						devEnabled = current.devEnabled,
					),
				)

				is State.Error   -> dispatch(
					Msg.ContentChanged(
						host = current.host,
						email = value,
						password = current.password,
						devEnabled = current.devEnabled,
					),
				)
			}
		}

		private fun handleChangePassword(value: String) {
			when (val current = state()) {
				is State.Loading -> return
				is State.Initial -> dispatch(
					Msg.ContentChanged(
						host = "",
						email = "",
						password = value,
						devEnabled = current.devEnabled,
					),
				)

				is State.Content -> dispatch(
					Msg.ContentChanged(
						host = current.host,
						email = current.email,
						password = value,
						devEnabled = current.devEnabled,
					),
				)

				is State.Error   -> dispatch(
					Msg.ContentChanged(
						host = current.host,
						email = current.email,
						password = value,
						devEnabled = current.devEnabled,
					),
				)
			}
		}

		private fun handleSubmit() {
			when (val current = state()) {
				is State.Loading -> return
				is State.Initial -> handleSignIn(
					hostData = "",
					emailData = "",
					passwordData = "",
					devEnabled = current.devEnabled,
				)

				is State.Content -> handleSignIn(
					hostData = current.host,
					emailData = current.email,
					passwordData = current.password,
					devEnabled = current.devEnabled,
				)

				is State.Error   -> handleSignIn(
					hostData = current.host,
					emailData = current.email,
					passwordData = current.password,
					devEnabled = current.devEnabled,
				)
			}
		}

		private fun handleSignIn(
			hostData: String,
			emailData: String,
			passwordData: String,
			devEnabled: Boolean,
		) {
			val host = hostData.trim()
			val email = emailData.trim()

			when {
				!validateNotEmptyUseCase(host).isValid()
					|| !validateEmailUseCase(email).isValid()    -> {
					dispatch(
						Msg.SignInFailed(
							host = host,
							email = email,
							password = passwordData,
							devEnabled = devEnabled,
							message = R.string.workspace_not_found,
						),
					)
					return
				}

				!validatePasswordUseCase(passwordData).isValid() -> {
					dispatch(
						Msg.SignInFailed(
							host = host,
							email = email,
							password = passwordData,
							devEnabled = devEnabled,
							message = UiR.string.validation_error_password_length,
						),
					)
					return
				}
			}

			dispatch(
				Msg.Loading(
					host = host,
					email = email,
					password = passwordData,
					devEnabled = devEnabled,
				),
			)

			launchSafe {
				signInWorkspaceUseCase(host, email, passwordData)
				handleNavigateToHome()
			} catch ::handleSignInFailure
		}

		private fun handleSignInFailure(error: Exception) {
			val failed = state() as? State.Loading ?: return

			dispatch(
				Msg.SignInFailed(
					host = failed.host,
					email = failed.email,
					password = failed.password,
					devEnabled = failed.devEnabled,
					message = error.userMessage(),
				),
			)
		}

		private fun handleDismissError() {
			val current = state() as? State.Error ?: return

			dispatch(
				Msg.ContentChanged(
					host = current.host,
					email = current.email,
					password = current.password,
					devEnabled = current.devEnabled,
				),
			)
		}

		private fun handleNavigateToHome() {
			publish(Label.NavigateToHome)
		}

		private fun handleNavigateToSignIn() {
			publish(Label.NavigateToSignIn)
		}

		private fun handleNavigateToNetworkSelection() {
			publish(Label.NavigateToNetworkSelection)
		}

		private fun handleNavigateBack() {
			publish(Label.NavigateBack)
		}
	}

	private object ReducerImpl : Reducer<State, Msg> {

		override fun State.reduce(msg: Msg): State =
			when (msg) {
				is Msg.ContentChanged -> State.Content(
					host = msg.host,
					email = msg.email,
					password = msg.password,
					devEnabled = msg.devEnabled,
					submitting = false,
				)

				is Msg.Loading        -> State.Loading(
					host = msg.host,
					email = msg.email,
					password = msg.password,
					devEnabled = msg.devEnabled,
				)

				is Msg.SignInFailed   -> State.Error(
					host = msg.host,
					email = msg.email,
					password = msg.password,
					devEnabled = msg.devEnabled,
					message = msg.message,
				)
			}
	}
}