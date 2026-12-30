package com.nmichail.meridian.profile.screen

import com.nmichail.meridian.features.person.presentation.compose.PersonTags
import io.github.kakaocup.compose.node.element.ComposeScreen
import io.github.kakaocup.compose.node.element.KNode

object PersonScreen : ComposeScreen<PersonScreen>(
	viewBuilderAction = { hasTestTag(PersonTags.ROOT) },
) {

	val name: KNode = child { hasTestTag(PersonTags.NAME) }
}