package com.nmichail.meridian.tool.application

import com.nmichail.meridian.tool.application.scope.ApplicationScope

fun application(block: ApplicationScope.() -> Unit) {
	ApplicationScope.block()
}