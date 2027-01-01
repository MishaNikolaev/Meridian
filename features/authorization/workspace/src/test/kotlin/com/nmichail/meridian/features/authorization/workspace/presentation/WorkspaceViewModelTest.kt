package com.nmichail.meridian.features.authorization.workspace.presentation

import com.arkivanov.mvikotlin.main.store.DefaultStoreFactory
import com.nmichail.meridian.component.ui.R as UiR
import com.nmichail.meridian.core.network.R as NetworkR
import com.nmichail.meridian.core.network.config.NetworkConfig
import com.nmichail.meridian.core.network.error.NoConnectionException
import com.nmichail.meridian.core.network.error.PasswordMismatchException
import com.nmichail.meridian.core.network.session.AuthSession
import com.nmichail.meridian.features.authorization.workspace.R
import com.nmichail.meridian.testutils.TestCoroutineExtension
import com.nmichail.meridian.testutils.doThrowSafe
import com.nmichail.meridian.core.validation.DefaultValidationState
import com.nmichail.meridian.core.validation.email.EmailValidationItem
import com.nmichail.meridian.core.validation.email.ValidateEmailUseCase
import com.nmichail.meridian.core.validation.notEmpty.NotEmptyValidationItem
import com.nmichail.meridian.core.validation.notEmpty.NotEmptyValidationState
import com.nmichail.meridian.core.validation.notEmpty.ValidateNotEmptyUseCase
import com.nmichail.meridian.core.validation.password.PasswordInvalidState
import com.nmichail.meridian.core.validation.password.PasswordValidationItem
import com.nmichail.meridian.core.validation.password.ValidatePasswordUseCase
import com.nmichail.meridian.shared.session.domain.usecase.SignInWorkspaceUseCase
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@ExtendWith(TestCoroutineExtension::class)
class WorkspaceViewModelTest {

	private val signInWorkspaceUseCase: SignInWorkspaceUseCase = mock()
	private val validateNotEmptyUseCase: ValidateNotEmptyUseCase = mock()
	private val validateEmailUseCase: ValidateEmailUseCase = mock()
	private val validatePasswordUseCase: ValidatePasswordUseCase = mock()
	private val networkConfig: NetworkConfig = mock()
	private val router: WorkspaceRouter = mock()
	private val viewModel = WorkspaceViewModel(
		storeFactory = WorkspaceStoreFactory(
			storeFactory = DefaultStoreFactory(),
			signInWorkspaceUseCase = signInWorkspaceUseCase,
			validateNotEmptyUseCase = validateNotEmptyUseCase,
			validateEmailUseCase = validateEmailUseCase,
			validatePasswordUseCase = validatePasswordUseCase,
			networkConfig = networkConfig,
		),
		router = router,
	)
	private val session = AuthSession(
		userId = "user",
		deviceId = "device",
		accessToken = "access",
		refreshToken = "refresh",
		expiresIn = 3600,
	)

	@Test
	fun `change host EXPECT entered host`() = runTest {
		viewModel.accept(WorkspaceStore.Intent.ChangeHost(value = "meridian.name.ru"))

		assertEquals(
			WorkspaceStore.State.Content(
				host = "meridian.name.ru",
				email = "",
				password = "",
				devEnabled = false,
				submitting = false,
			),
			viewModel.state.value,
		)
	}

	@Test
	fun `empty host EXPECT not found`() = runTest {
		whenever(validateNotEmptyUseCase.invoke("")) doReturn NotEmptyValidationItem(
			data = "",
			validationState = NotEmptyValidationState.Invalid,
		)

		viewModel.accept(WorkspaceStore.Intent.Submit)

		assertEquals(
			WorkspaceStore.State.Error(
				host = "",
				email = "",
				password = "",
				devEnabled = false,
				message = R.string.workspace_not_found,
			),
			viewModel.state.value,
		)
	}

	@Test
	fun `short password EXPECT length message`() = runTest {
		whenever(validateNotEmptyUseCase.invoke("meridian.name.ru")) doReturn NotEmptyValidationItem(
			data = "meridian.name.ru",
			validationState = NotEmptyValidationState.Valid,
		)
		whenever(validateEmailUseCase.invoke("chief@name.ru")) doReturn EmailValidationItem(
			data = "chief@name.ru",
			validationState = DefaultValidationState.Valid,
		)
		whenever(validatePasswordUseCase.invoke("short")) doReturn PasswordValidationItem(
			data = "short",
			validationState = DefaultValidationState.Invalid(PasswordInvalidState.INVALID_LENGTH),
		)
		viewModel.accept(WorkspaceStore.Intent.ChangeHost(value = "meridian.name.ru"))
		viewModel.accept(WorkspaceStore.Intent.ChangeEmail(value = "chief@name.ru"))
		viewModel.accept(WorkspaceStore.Intent.ChangePassword(value = "short"))

		viewModel.accept(WorkspaceStore.Intent.Submit)

		assertEquals(
			WorkspaceStore.State.Error(
				host = "meridian.name.ru",
				email = "chief@name.ru",
				password = "short",
				devEnabled = false,
				message = UiR.string.validation_error_password_length,
			),
			viewModel.state.value,
		)
	}

	@Test
	fun `submit EXPECT open home`() = runTest {
		whenever(validateNotEmptyUseCase.invoke("meridian.name.ru")) doReturn NotEmptyValidationItem(
			data = "meridian.name.ru",
			validationState = NotEmptyValidationState.Valid,
		)
		whenever(validateEmailUseCase.invoke("chief@name.ru")) doReturn EmailValidationItem(
			data = "chief@name.ru",
			validationState = DefaultValidationState.Valid,
		)
		whenever(validatePasswordUseCase.invoke("meridian1")) doReturn PasswordValidationItem(
			data = "meridian1",
			validationState = DefaultValidationState.Valid,
		)
		whenever(signInWorkspaceUseCase.invoke("meridian.name.ru", "chief@name.ru", "meridian1")) doReturn session
		viewModel.accept(WorkspaceStore.Intent.ChangeHost(value = "meridian.name.ru"))
		viewModel.accept(WorkspaceStore.Intent.ChangeEmail(value = "chief@name.ru"))
		viewModel.accept(WorkspaceStore.Intent.ChangePassword(value = "meridian1"))

		viewModel.accept(WorkspaceStore.Intent.Submit)

		verify(router).navigateToHome()
	}

	@Test
	fun `password mismatch EXPECT wrong password`() = runTest {
		whenever(validateNotEmptyUseCase.invoke("meridian.name.ru")) doReturn NotEmptyValidationItem(
			data = "meridian.name.ru",
			validationState = NotEmptyValidationState.Valid,
		)
		whenever(validateEmailUseCase.invoke("chief@name.ru")) doReturn EmailValidationItem(
			data = "chief@name.ru",
			validationState = DefaultValidationState.Valid,
		)
		whenever(validatePasswordUseCase.invoke("meridian1")) doReturn PasswordValidationItem(
			data = "meridian1",
			validationState = DefaultValidationState.Valid,
		)
		whenever(signInWorkspaceUseCase.invoke("meridian.name.ru", "chief@name.ru", "meridian1")) doThrowSafe
			PasswordMismatchException(httpStatus = 401)
		viewModel.accept(WorkspaceStore.Intent.ChangeHost(value = "meridian.name.ru"))
		viewModel.accept(WorkspaceStore.Intent.ChangeEmail(value = "chief@name.ru"))
		viewModel.accept(WorkspaceStore.Intent.ChangePassword(value = "meridian1"))

		viewModel.accept(WorkspaceStore.Intent.Submit)

		assertEquals(
			WorkspaceStore.State.Error(
				host = "meridian.name.ru",
				email = "chief@name.ru",
				password = "meridian1",
				devEnabled = false,
				message = NetworkR.string.error_password_mismatch,
			),
			viewModel.state.value,
		)
	}

	@Test
	fun `submit without connection EXPECT connection message`() = runTest {
		whenever(validateNotEmptyUseCase.invoke("meridian.name.ru")) doReturn NotEmptyValidationItem(
			data = "meridian.name.ru",
			validationState = NotEmptyValidationState.Valid,
		)
		whenever(validateEmailUseCase.invoke("chief@name.ru")) doReturn EmailValidationItem(
			data = "chief@name.ru",
			validationState = DefaultValidationState.Valid,
		)
		whenever(validatePasswordUseCase.invoke("meridian1")) doReturn PasswordValidationItem(
			data = "meridian1",
			validationState = DefaultValidationState.Valid,
		)
		whenever(signInWorkspaceUseCase.invoke("meridian.name.ru", "chief@name.ru", "meridian1")) doThrowSafe NoConnectionException()
		viewModel.accept(WorkspaceStore.Intent.ChangeHost(value = "meridian.name.ru"))
		viewModel.accept(WorkspaceStore.Intent.ChangeEmail(value = "chief@name.ru"))
		viewModel.accept(WorkspaceStore.Intent.ChangePassword(value = "meridian1"))

		viewModel.accept(WorkspaceStore.Intent.Submit)

		assertEquals(
			WorkspaceStore.State.Error(
				host = "meridian.name.ru",
				email = "chief@name.ru",
				password = "meridian1",
				devEnabled = false,
				message = NetworkR.string.error_no_connection,
			),
			viewModel.state.value,
		)
	}

	@Test
	fun `open external sign in EXPECT sign in`() = runTest {
		viewModel.accept(WorkspaceStore.Intent.OpenExternalSignIn)

		verify(router).navigateToSignIn()
	}

	@Test
	fun `navigate back EXPECT router back`() = runTest {
		viewModel.accept(WorkspaceStore.Intent.NavigateBack)

		verify(router).navigateBack()
	}

	@Test
	fun `open network selection EXPECT network selection screen`() = runTest {
		viewModel.accept(WorkspaceStore.Intent.OpenNetworkSelection)

		verify(router).navigateToNetworkSelection()
	}
}