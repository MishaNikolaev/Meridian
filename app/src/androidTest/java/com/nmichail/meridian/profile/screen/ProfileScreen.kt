package com.nmichail.meridian.profile.screen

import com.nmichail.meridian.features.profile.presentation.compose.ProfileTags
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

	val position: KNode = child { hasTestTag(ProfileTags.POSITION) }

	val email: KNode = child { hasTestTag(ProfileTags.EMAIL) }

	val logout: KNode = child { hasTestTag(ProfileTags.LOGOUT) }
}