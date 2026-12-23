package com.nmichail.meridian.shared.bots.atlassian.domain.usecase

import com.nmichail.meridian.shared.bots.atlassian.domain.entity.JiraIssue
import com.nmichail.meridian.shared.bots.atlassian.domain.repository.JiraPlanRepository
import javax.inject.Inject

class MatchGroupEpicUseCase @Inject constructor(
	private val repository: JiraPlanRepository,
) {

	suspend operator fun invoke(title: String): JiraIssue? = repository.matchGroupEpic(title)
}