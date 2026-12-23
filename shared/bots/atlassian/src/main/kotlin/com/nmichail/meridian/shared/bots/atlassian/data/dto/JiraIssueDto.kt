package com.nmichail.meridian.shared.bots.atlassian.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class JiraIssueDto(
	val key: String,
	val summary: String,
	val status: String,
	val type: String,
	val assignee: String,
	val epicKey: String,
	val epicName: String,
	val start: String,
	val due: String,
	val url: String,
	val blockedBy: List<String>,
	val avatarUrl: String,
	val sprint: String,
	val sprintStart: String,
	val sprintEnd: String,
)