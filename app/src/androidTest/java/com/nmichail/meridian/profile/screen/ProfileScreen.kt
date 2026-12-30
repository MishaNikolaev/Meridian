package com.nmichail.meridian.profile.screen

import com.nmichail.meridian.features.profile.presentation.compose.ProfileTags
import com.nmichail.meridian.node.TextInputFieldNode
import io.github.kakaocup.compose.node.element.ComposeScreen
import io.github.kakaocup.compose.node.element.KNode

object ProfileScreen : ComposeScreen<ProfileScreen>(
	viewBuilderAction = { hasTestTag(ProfileTags.ROOT) },
) {

	val title: KNode = child { hasTestTag(ProfileTags.TITLE) }

	val name: KNode = child { hasTestTag(ProfileTags.NAME) }

	val status: KNode = child {
		hasTestTag(ProfileTags.STATUS)
		useUnmergedTree = true
	}

	val statusField: TextInputFieldNode = child { hasTestTag(ProfileTags.STATUS_FIELD) }

	val statusSave: KNode = child { hasTestTag(ProfileTags.STATUS_SAVE) }

	val vacation: KNode = child { hasTestTag(ProfileTags.VACATION) }

	val host: KNode = child { hasTestTag(ProfileTags.HOST) }

	val division: KNode = child { hasTestTag(ProfileTags.DIVISION) }

	val department: KNode = child { hasTestTag(ProfileTags.DEPARTMENT) }

	val position: KNode = child { hasTestTag(ProfileTags.POSITION) }

	val manager: KNode = child {
		hasTestTag(ProfileTags.MANAGER)
		useUnmergedTree = true
	}

	val email: KNode = child { hasTestTag(ProfileTags.EMAIL) }

	val appearance: KNode = child { hasTestTag(ProfileTags.APPEARANCE) }

	val plan: KNode = child { hasTestTag(ProfileTags.PLAN) }

	val about: KNode = child { hasTestTag(ProfileTags.ABOUT) }

	val logout: KNode = child { hasTestTag(ProfileTags.LOGOUT) }

	val error: KNode = child { hasTestTag(ProfileTags.ERROR) }
}