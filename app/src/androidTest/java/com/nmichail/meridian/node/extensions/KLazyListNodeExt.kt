package com.nmichail.meridian.node.extensions

import io.github.kakaocup.compose.node.element.KNode
import io.github.kakaocup.compose.node.element.lazylist.KLazyListNode

fun KLazyListNode.childAtWithoutScroll(
	position: Int,
	function: KNode.() -> Unit,
) {
	val itemMatcher = positionMatcher(position)
	child<KNode> {
		addSemanticsMatcher(itemMatcher)
	}(function)
}