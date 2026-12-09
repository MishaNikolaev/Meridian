package com.nmichail.meridian.features.contacts.unregistered.presentation

import com.nmichail.meridian.testutils.TestCoroutineExtension
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify

@ExtendWith(TestCoroutineExtension::class)
class UnregisteredAccountViewModelTest {

	private val router: UnregisteredAccountRouter = mock()
	private val viewModel = UnregisteredAccountViewModel(router)

	@Test
	fun `navigate back EXPECT previous screen`() = runTest {
		viewModel.applyIntent(UnregisteredAccountIntent.Back)

		verify(router).navigateBack()
	}
}