package com.nmichail.meridian.shared.bots.atlassian.domain.usecase

import com.nmichail.meridian.shared.bots.atlassian.domain.entity.JiraIssue
import com.nmichail.meridian.shared.bots.atlassian.domain.repository.JiraPlanRepository
import javax.inject.Inject

class LoadEpicPlanUseCase @Inject constructor(
	private val repository: JiraPlanRepository,
) {

	suspend operator fun invoke(epicKey: String): List<JiraIssue> = repository.getEpicPlan(epicKey)
}