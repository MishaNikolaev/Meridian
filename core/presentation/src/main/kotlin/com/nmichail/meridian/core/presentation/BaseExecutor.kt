package com.nmichail.meridian.core.presentation

import com.arkivanov.mvikotlin.extensions.coroutines.CoroutineExecutor
import kotlinx.coroutines.CoroutineScope

abstract class BaseExecutor<Intent : Any, Action : Any, State : Any, Message : Any, Label : Any> :
	CoroutineExecutor<Intent, Action, State, Message, Label>() {

	protected fun launchSafe(tryBlock: suspend CoroutineScope.() -> Unit): MeridianViewModel.LaunchBuilder {
		return MeridianViewModel.LaunchBuilder(tryBlock, scope)
	}
}