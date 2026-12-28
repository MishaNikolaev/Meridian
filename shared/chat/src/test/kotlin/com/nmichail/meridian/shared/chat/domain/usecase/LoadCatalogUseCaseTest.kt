package com.nmichail.meridian.shared.chat.domain.usecase

import com.nmichail.meridian.shared.chat.domain.entity.CatalogChannel
import com.nmichail.meridian.shared.chat.domain.repository.ChatRepository
import com.nmichail.meridian.testutils.TestCoroutineExtension
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

@ExtendWith(TestCoroutineExtension::class)
class LoadCatalogUseCaseTest {

	private val repository: ChatRepository = mock()
	private val useCase = LoadCatalogUseCase(repository)
	private val catalog = listOf(
		CatalogChannel(
			id = "c1000001-0001-4000-8000-000000000001",
			title = "Информационный канал",
			preview = "Объявления",
			sentAt = "2026-12-21T08:15:00Z",
			unread = 0,
			joined = false,
		),
	)

	@Test
	fun `invoke EXPECT repository catalog`() = runTest {
		whenever(repository.loadCatalog()) doReturn catalog

		val actual = useCase()

		assertEquals(catalog, actual)
	}
}