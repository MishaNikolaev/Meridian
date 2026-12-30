package com.nmichail.meridian.core.presentation

import androidx.lifecycle.ViewModel
import com.arkivanov.mvikotlin.core.store.Store
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

abstract class MeridianViewModel : ViewModel() {

	protected abstract val store: Store<*, *, *>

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

	override fun onCleared() {
		store.dispose()
		super.onCleared()
	}
}