package com.nmichail.meridian.authorization.screen

import com.nmichail.meridian.features.authorization.workspace.presentation.compose.WorkspaceTags
import io.github.kakaocup.compose.node.element.ComposeScreen
import io.github.kakaocup.compose.node.element.KNode

object WorkspaceScreen : ComposeScreen<WorkspaceScreen>(
	viewBuilderAction = { hasTestTag(WorkspaceTags.ROOT) },
) {

	val title: KNode = child { hasTestTag(WorkspaceTags.TITLE) }
}