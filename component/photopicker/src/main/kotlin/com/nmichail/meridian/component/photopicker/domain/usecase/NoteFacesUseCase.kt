package com.nmichail.meridian.component.photopicker.domain.usecase

import com.nmichail.meridian.component.photopicker.domain.repository.FaceRepository
import javax.inject.Inject

class NoteFacesUseCase @Inject constructor(
	private val repository: FaceRepository,
) {
	suspend operator fun invoke(personIds: List<String>): Map<String, String> =
		personIds.filter { personId -> personId.isNotEmpty() }.distinct().associateWith { personId ->
			repository.loadPersonFace(personId).photoId
		}
}