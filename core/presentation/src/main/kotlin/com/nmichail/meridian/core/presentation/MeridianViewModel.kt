package com.nmichail.meridian.core.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

abstract class MeridianViewModel : ViewModel() {

	protected fun launchSafe(tryBlock: suspend CoroutineScope.() -> Unit): LaunchBuilder =
		LaunchBuilder(tryBlock, viewModelScope)

	class LaunchBuilder(
		internal val tryBlock: suspend CoroutineScope.() -> Unit,
		private val scope: CoroutineScope,
	) {

		infix fun catch(catchBlock: (Exception) -> Unit): Job =
			scope.launch {
				try {
					tryBlock()
				} catch (exception: CancellationException) {
					throw exception
				} catch (exception: Exception) {
					catchBlock(exception)
				}
			}
	}
}