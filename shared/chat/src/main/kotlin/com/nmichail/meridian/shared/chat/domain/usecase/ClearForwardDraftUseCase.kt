package com.nmichail.meridian.shared.chat.domain.usecase

import com.nmichail.meridian.shared.chat.domain.repository.ForwardDraftRepository
import javax.inject.Inject

class ClearForwardDraftUseCase @Inject constructor(
	private val repository: ForwardDraftRepository,
) : () -> Unit by repository::clearForwardDraft