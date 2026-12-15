package com.nmichail.meridian.shared.chat.domain.repository

import com.nmichail.meridian.shared.chat.domain.entity.ForwardDraft

interface ForwardDraftRepository {

	fun readForwardDraft(): ForwardDraft?

	fun saveForwardDraft(draft: ForwardDraft)

	fun clearForwardDraft()
}