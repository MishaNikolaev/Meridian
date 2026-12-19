package com.nmichail.meridian.features.notifications.presentation

sealed interface NotificationsState {

	data object Initial : NotificationsState

	data object Loading : NotificationsState

	data class Content(
		val items: List<NotificationItem>,
	) : NotificationsState

	data class Error(
		val message: Int,
	) : NotificationsState
}