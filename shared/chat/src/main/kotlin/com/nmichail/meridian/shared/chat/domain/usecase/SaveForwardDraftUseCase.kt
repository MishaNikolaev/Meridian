package com.nmichail.meridian.shared.chat.domain.usecase

import com.nmichail.meridian.shared.chat.domain.entity.ForwardDraft
import com.nmichail.meridian.shared.chat.domain.repository.ForwardDraftRepository
import javax.inject.Inject

class SaveForwardDraftUseCase @Inject constructor(
	private val repository: ForwardDraftRepository,
) {

	operator fun invoke(draft: ForwardDraft) = repository.saveForwardDraft(draft)
}
