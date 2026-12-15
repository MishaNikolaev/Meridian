package com.nmichail.meridian.shared.chat.domain.usecase

import com.nmichail.meridian.shared.chat.domain.entity.ForwardDraft
import com.nmichail.meridian.shared.chat.domain.repository.ForwardDraftRepository
import javax.inject.Inject

class ReadForwardDraftUseCase @Inject constructor(
	private val repository: ForwardDraftRepository,
) : () -> ForwardDraft? by repository::readForwardDraft
