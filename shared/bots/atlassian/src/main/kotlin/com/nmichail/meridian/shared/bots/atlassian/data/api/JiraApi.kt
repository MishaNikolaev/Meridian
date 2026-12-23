package com.nmichail.meridian.shared.bots.atlassian.data.api

import com.nmichail.meridian.shared.bots.atlassian.data.dto.JiraIssueDto
import de.jensklingenberg.ktorfit.http.GET
import de.jensklingenberg.ktorfit.http.Path
import de.jensklingenberg.ktorfit.http.Query

interface JiraApi {

	@GET("api/gateway/jira/epics/match")
	suspend fun matchGroupEpic(@Query("title") title: String): List<JiraIssueDto>

	@GET("api/gateway/jira/epics/{epicKey}/plan")
	suspend fun getEpicPlan(@Path("epicKey") epicKey: String): List<JiraIssueDto>
}