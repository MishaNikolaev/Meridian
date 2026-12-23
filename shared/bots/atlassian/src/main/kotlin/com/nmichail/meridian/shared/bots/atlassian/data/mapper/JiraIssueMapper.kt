package com.nmichail.meridian.shared.bots.atlassian.data.mapper

import com.nmichail.meridian.shared.bots.atlassian.data.dto.JiraIssueDto
import com.nmichail.meridian.shared.bots.atlassian.domain.entity.JiraIssue

internal fun JiraIssueDto.toIssue(): JiraIssue = JiraIssue(
	key = key,
	summary = summary,
	status = status,
	type = type,
	assignee = assignee,
	epicKey = epicKey,
	epicName = epicName,
	start = start,
	due = due,
	url = url,
	blockedBy = blockedBy,
	avatarUrl = avatarUrl,
	sprint = sprint,
	sprintStart = sprintStart,
	sprintEnd = sprintEnd,
)