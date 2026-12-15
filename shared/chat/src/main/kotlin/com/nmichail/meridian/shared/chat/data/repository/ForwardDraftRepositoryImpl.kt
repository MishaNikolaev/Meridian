package com.nmichail.meridian.shared.chat.data.repository

import com.nmichail.meridian.core.di.ChatSessionScope
import com.nmichail.meridian.shared.chat.domain.entity.ForwardDraft
import com.nmichail.meridian.shared.chat.domain.repository.ForwardDraftRepository
import javax.inject.Inject

@ChatSessionScope
class ForwardDraftRepositoryImpl @Inject constructor() : ForwardDraftRepository {

	private var draft: ForwardDraft? = null

	override fun readForwardDraft(): ForwardDraft? = draft

	override fun saveForwardDraft(draft: ForwardDraft) {
		this.draft = draft
	}

	override fun clearForwardDraft() {
		draft = null
	}
}