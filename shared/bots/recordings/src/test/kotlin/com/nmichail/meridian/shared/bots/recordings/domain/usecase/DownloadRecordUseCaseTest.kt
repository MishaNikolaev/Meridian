package com.nmichail.meridian.shared.bots.recordings.domain.usecase

import com.nmichail.meridian.shared.bots.recordings.domain.entity.RecordingFile
import com.nmichail.meridian.shared.bots.recordings.domain.repository.RecordingRepository
import com.nmichail.meridian.testutils.TestCoroutineExtension
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

@ExtendWith(TestCoroutineExtension::class)
class DownloadRecordUseCaseTest {

	private val repository: RecordingRepository = mock()
	private val useCase = DownloadRecordUseCase(repository)
	private val file = RecordingFile(
		name = "rec-1-audio.ogg",
		type = "audio/ogg",
		bytes = byteArrayOf(1, 2, 3),
	)

	@Test
	fun `invoke EXPECT repository file`() = runTest {
		whenever(repository.downloadRecord("rec-1", "audio")) doReturn file

		val actual = useCase("rec-1", "audio")

		assertEquals(file, actual)
	}
}