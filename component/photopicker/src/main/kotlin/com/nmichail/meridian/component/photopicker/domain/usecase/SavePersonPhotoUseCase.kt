package com.nmichail.meridian.component.photopicker.domain.usecase

import com.nmichail.meridian.component.photopicker.domain.repository.FaceRepository
import javax.inject.Inject

class SavePersonPhotoUseCase @Inject constructor(
	private val repository: FaceRepository,
) : (String, String) -> Unit by repository::savePersonPhoto
