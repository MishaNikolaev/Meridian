package com.nmichail.meridian.features.profile.about.presentation

import com.arkivanov.mvikotlin.main.store.DefaultStoreFactory
import com.nmichail.meridian.testutils.TestCoroutineExtension
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify

@OptIn(ExperimentalCoroutinesApi::class)
@ExtendWith(TestCoroutineExtension::class)
class AboutViewModelTest {

	private val router: AboutRouter = mock()
	private val viewModel = AboutViewModel(
		storeFactory = AboutStoreFactory(
			storeFactory = DefaultStoreFactory(),
		),
		router = router,
	)

	@Test
	fun `back EXPECT previous screen`() = runTest {
		viewModel.accept(AboutStore.Intent.Back)

		verify(router).navigateBack()
	}

	@Test
	fun `repository EXPECT link`() = runTest {
		val url = "https://github.com/MishaNikolaev/Meridian"

		viewModel.accept(AboutStore.Intent.OpenRepository(url))

		verify(router).openLink(url)
	}
}