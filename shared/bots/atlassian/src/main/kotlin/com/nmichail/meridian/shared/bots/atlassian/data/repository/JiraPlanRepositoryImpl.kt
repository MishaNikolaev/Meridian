package com.nmichail.meridian.shared.bots.atlassian.data.repository

import com.nmichail.meridian.shared.bots.atlassian.data.api.JiraApi
import com.nmichail.meridian.shared.bots.atlassian.data.mapper.toIssue
import com.nmichail.meridian.shared.bots.atlassian.domain.entity.JiraIssue
import com.nmichail.meridian.shared.bots.atlassian.domain.repository.JiraPlanRepository
import javax.inject.Inject

class JiraPlanRepositoryImpl @Inject constructor(
	private val api: JiraApi,
) : JiraPlanRepository {

	override suspend fun matchGroupEpic(title: String): JiraIssue? =
		api.matchGroupEpic(title).firstOrNull()?.toIssue()

	override suspend fun getEpicPlan(epicKey: String): List<JiraIssue> = api.getEpicPlan(epicKey).map { it.toIssue() }
}