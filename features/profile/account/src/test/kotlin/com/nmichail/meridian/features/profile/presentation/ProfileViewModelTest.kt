package com.nmichail.meridian.features.profile.presentation

import com.arkivanov.mvikotlin.main.store.DefaultStoreFactory
import com.nmichail.meridian.component.photopicker.domain.usecase.InstallPhotoUseCase
import com.nmichail.meridian.component.photopicker.domain.usecase.SavePersonPhotoUseCase
import com.nmichail.meridian.core.network.R as NetworkR
import com.nmichail.meridian.core.network.error.GatewayCode
import com.nmichail.meridian.core.network.error.GatewayException
import com.nmichail.meridian.core.network.error.presentation.BlockingErrorProcessResult
import com.nmichail.meridian.core.network.error.presentation.ErrorDelegate
import com.nmichail.meridian.core.network.error.presentation.ErrorReactionOptions
import com.nmichail.meridian.testutils.TestCoroutineExtension
import com.nmichail.meridian.testutils.doThrowSafe
import com.nmichail.meridian.features.profile.domain.entity.ProfileAccount
import com.nmichail.meridian.features.profile.domain.usecase.LoadProfileUseCase
import com.nmichail.meridian.features.profile.domain.usecase.SaveStatusUseCase
import com.nmichail.meridian.shared.push.domain.usecase.GetPushSettingsUseCase
import com.nmichail.meridian.shared.push.domain.usecase.UpdatePushSettingsUseCase
import com.nmichail.meridian.shared.session.domain.usecase.LogoutUseCase
import java.io.IOException
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.kotlin.any
import org.mockito.kotlin.anyOrNull
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.mockito.kotlin.never
import org.mockito.kotlin.whenever

@ExtendWith(TestCoroutineExtension::class)
class ProfileViewModelTest {
	private val loadProfileUseCase: LoadProfileUseCase = mock()
	private val installPhotoUseCase: InstallPhotoUseCase = mock()
	private val savePersonPhotoUseCase: SavePersonPhotoUseCase = mock()
	private val saveStatusUseCase: SaveStatusUseCase = mock()
	private val logoutUseCase: LogoutUseCase = mock()
	private val getPushSettingsUseCase: GetPushSettingsUseCase = mock()
	private val updatePushSettingsUseCase: UpdatePushSettingsUseCase = mock()
	private val router: ProfileRouter = mock()
	private val errorDelegate: ErrorDelegate = mock()
	private val viewModel = ProfileViewModel(
		storeFactory = ProfileStoreFactory(
			storeFactory = DefaultStoreFactory(),
			loadProfileUseCase = loadProfileUseCase,
			installPhotoUseCase = installPhotoUseCase,
			savePersonPhotoUseCase = savePersonPhotoUseCase,
			saveStatusUseCase = saveStatusUseCase,
			logoutUseCase = logoutUseCase,
			getPushSettingsUseCase = getPushSettingsUseCase,
			updatePushSettingsUseCase = updatePushSettingsUseCase,
			errorDelegate = errorDelegate,
		),
		router = router,
	)
	private val account = ProfileAccount(
		name = "Волков Сергей Андреевич",
		email = "chief@name.ru",
		status = "",
		vacationUntil = "",
		position = "Стажёр-программист",
		department = "Группа перспективных проектов",
		division = "Департамент разработки",
		manager = "Новикова Анна Павловна",
		managerId = "manager",
		host = "meridian.mtc.ru",
		photo = "",
		userId = "chief",
		online = true,
		lastSeenAt = "",
	)

	@Test
	fun `load profile EXPECT profile`() = runTest {
		whenever(loadProfileUseCase.invoke()) doReturn account
		whenever(getPushSettingsUseCase.invoke()) doReturn emptyList()

		viewModel.accept(ProfileStore.Intent.LoadInitialData)

		assertEquals(
			ProfileStore.State.Content(
				name = account.name,
				email = account.email,
				status = account.status,
				vacationUntil = account.vacationUntil,
				statusDraft = null,
				position = account.position,
				department = account.department,
				division = account.division,
				manager = account.manager,
				managerId = account.managerId,
				host = account.host,
				photo = account.photo,
				userId = account.userId,
				online = account.online,
				lastSeenAt = account.lastSeenAt,
				installing = false,
				savingStatus = false,
				photoSaved = false,
				loggingOut = false,
				pushSettings = emptyList(),
				updatingPushId = null,
			),
			viewModel.state.value,
		)
	}

	@Test
	fun `load profile failure EXPECT error`() = runTest {
		whenever(loadProfileUseCase.invoke()) doThrowSafe IOException()
		whenever(
			errorDelegate.processBlockingError(any(), any<ProfileStore.Intent>(), anyOrNull()),
		) doReturn BlockingErrorProcessResult.NotHandled(
			recommended = ErrorReactionOptions.RetryOnly(ProfileStore.Intent.LoadInitialData),
		)

		viewModel.accept(ProfileStore.Intent.LoadInitialData)

		assertEquals(
			ProfileStore.State.Error(
				message = NetworkR.string.error_no_connection,
				loggingOut = false,
			),
			viewModel.state.value,
		)
	}

	@Test
	fun `load profile server failure EXPECT server error`() = runTest {
		whenever(loadProfileUseCase.invoke()) doThrowSafe GatewayException(
			code = GatewayCode.UNKNOWN,
			httpStatus = 500,
		)
		whenever(
			errorDelegate.processBlockingError(any(), any<ProfileStore.Intent>(), anyOrNull()),
		) doReturn BlockingErrorProcessResult.NotHandled(
			recommended = ErrorReactionOptions.RetryOnly(ProfileStore.Intent.LoadInitialData),
		)

		viewModel.accept(ProfileStore.Intent.LoadInitialData)

		assertEquals(
			ProfileStore.State.Error(
				message = NetworkR.string.error_server,
				loggingOut = false,
			),
			viewModel.state.value,
		)
	}

	@Test
	fun `install photo EXPECT uploaded photo`() = runTest {
		val photoId = "photo-1"
		whenever(loadProfileUseCase.invoke()) doReturn account
		whenever(getPushSettingsUseCase.invoke()) doReturn emptyList()
		whenever(installPhotoUseCase.invoke(any(), any())) doReturn photoId
		viewModel.accept(ProfileStore.Intent.LoadInitialData)

		viewModel.accept(ProfileStore.Intent.InstallPhoto(bytes = byteArrayOf(1), type = "image/jpeg"))

		assertEquals(photoId, (viewModel.state.value as ProfileStore.State.Content).photo)
	}

	@Test
	fun `install photo EXPECT photo saved`() = runTest {
		whenever(loadProfileUseCase.invoke()) doReturn account
		whenever(getPushSettingsUseCase.invoke()) doReturn emptyList()
		whenever(installPhotoUseCase.invoke(any(), any())) doReturn "photo-1"
		viewModel.accept(ProfileStore.Intent.LoadInitialData)

		viewModel.accept(ProfileStore.Intent.InstallPhoto(bytes = byteArrayOf(1), type = "image/jpeg"))

		assertEquals(true, (viewModel.state.value as ProfileStore.State.Content).photoSaved)
	}

	@Test
	fun `install photo failure EXPECT photo unchanged`() = runTest {
		whenever(loadProfileUseCase.invoke()) doReturn account
		whenever(getPushSettingsUseCase.invoke()) doReturn emptyList()
		whenever(installPhotoUseCase.invoke(any(), any())) doThrowSafe IOException()
		viewModel.accept(ProfileStore.Intent.LoadInitialData)

		viewModel.accept(ProfileStore.Intent.InstallPhoto(bytes = byteArrayOf(1), type = "image/jpeg"))

		assertEquals("", (viewModel.state.value as ProfileStore.State.Content).photo)
	}

	@Test
	fun `reload profile EXPECT updated vacation status`() = runTest {
		whenever(loadProfileUseCase.invoke()) doReturn account
		whenever(getPushSettingsUseCase.invoke()) doReturn emptyList()
		viewModel.accept(ProfileStore.Intent.LoadInitialData)

		whenever(loadProfileUseCase.invoke()) doReturn account.copy(vacationUntil = "14.01.2027")
		viewModel.accept(ProfileStore.Intent.LoadInitialData)

		assertEquals("14.01.2027", (viewModel.state.value as ProfileStore.State.Content).vacationUntil)
	}

	@Test
	fun `save status EXPECT status saved`() = runTest {
		val status = "На смене"
		whenever(loadProfileUseCase.invoke()) doReturn account
		whenever(getPushSettingsUseCase.invoke()) doReturn emptyList()
		whenever(saveStatusUseCase.invoke(status)) doReturn status
		viewModel.accept(ProfileStore.Intent.LoadInitialData)
		viewModel.accept(ProfileStore.Intent.StartStatus)
		viewModel.accept(ProfileStore.Intent.ChangeStatus(value = status))

		viewModel.accept(ProfileStore.Intent.SaveStatus)

		assertEquals(status, (viewModel.state.value as ProfileStore.State.Content).status)
	}

	@Test
	fun `navigate to about EXPECT router method invocation`() = runTest {
		viewModel.accept(ProfileStore.Intent.OpenAbout)

		verify(router).navigateToAbout()
	}

	@Test
	fun `navigate to busy EXPECT router method invocation`() = runTest {
		viewModel.accept(ProfileStore.Intent.OpenPlan)

		verify(router).navigateToBusy()
	}

	@Test
	fun `open network selection EXPECT network selection screen`() = runTest {
		viewModel.accept(ProfileStore.Intent.OpenNetworkSelection)

		verify(router).navigateToNetworkSelection()
	}

	@Test
	fun `open manager EXPECT person screen`() = runTest {
		whenever(loadProfileUseCase.invoke()) doReturn account
		whenever(getPushSettingsUseCase.invoke()) doReturn emptyList()
		viewModel.accept(ProfileStore.Intent.LoadInitialData)

		viewModel.accept(ProfileStore.Intent.OpenManager)

		verify(router).navigateToPerson(account.managerId)
	}

	@Test
	fun `open manager without id EXPECT stay`() = runTest {
		whenever(loadProfileUseCase.invoke()) doReturn account.copy(managerId = "")
		whenever(getPushSettingsUseCase.invoke()) doReturn emptyList()
		viewModel.accept(ProfileStore.Intent.LoadInitialData)

		viewModel.accept(ProfileStore.Intent.OpenManager)

		verify(router, never()).navigateToPerson(any())
	}

	@Test
	fun `log out EXPECT logout use case invocation`() = runTest {
		viewModel.accept(ProfileStore.Intent.Logout)

		verify(logoutUseCase).invoke()
	}

	@Test
	fun `log out EXPECT navigate to workspace`() = runTest {
		viewModel.accept(ProfileStore.Intent.Logout)

		verify(router).navigateToWorkspace()
	}

	@Test
	fun `second log out EXPECT single logout`() = runTest {
		viewModel.accept(ProfileStore.Intent.Logout)

		viewModel.accept(ProfileStore.Intent.Logout)

		verify(logoutUseCase, times(1)).invoke()
	}

	@Test
	fun `log out failure EXPECT navigate to workspace`() = runTest {
		whenever(logoutUseCase.invoke()) doThrowSafe IOException()

		viewModel.accept(ProfileStore.Intent.Logout)

		verify(router).navigateToWorkspace()
	}
}