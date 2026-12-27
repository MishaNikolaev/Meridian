package com.nmichail.meridian.shared.bots.recordings.domain.usecase

import com.nmichail.meridian.shared.bots.recordings.domain.entity.RecordingFile
import com.nmichail.meridian.shared.bots.recordings.domain.repository.RecordingRepository
import javax.inject.Inject

class DownloadRecordUseCase @Inject constructor(
	private val repository: RecordingRepository,
) {

	suspend operator fun invoke(id: String, format: String): RecordingFile {
		return repository.downloadRecord(id, format)
	}
}