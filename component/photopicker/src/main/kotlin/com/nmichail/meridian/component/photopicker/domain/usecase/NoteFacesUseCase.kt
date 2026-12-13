package com.nmichail.meridian.component.photopicker.domain.usecase

import com.nmichail.meridian.component.photopicker.domain.repository.FaceRepository
import javax.inject.Inject

class NoteFacesUseCase @Inject constructor(
	private val repository: FaceRepository,
) {
	suspend operator fun invoke(ids: List<String>): Map<String, String> =
		ids.filter { id -> id.isNotEmpty() }.distinct().associateWith { id ->
			repository.loadPersonFace(id).photoId
		}
}