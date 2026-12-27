package com.nmichail.meridian.shared.bots.recordings.domain.repository

import com.nmichail.meridian.shared.bots.recordings.domain.entity.RecordingFile

interface RecordingRepository {
	suspend fun downloadRecord(id: String, format: String): RecordingFile
}