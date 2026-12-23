package com.nmichail.meridian.shared.bots.atlassian.domain.repository

import com.nmichail.meridian.shared.bots.atlassian.domain.entity.JiraIssue

interface JiraPlanRepository {

	suspend fun matchGroupEpic(title: String): JiraIssue?

	suspend fun getEpicPlan(epicKey: String): List<JiraIssue>
}