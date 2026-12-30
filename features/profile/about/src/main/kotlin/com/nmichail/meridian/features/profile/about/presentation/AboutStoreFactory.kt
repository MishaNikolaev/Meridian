package com.nmichail.meridian.features.profile.about.presentation

import com.arkivanov.mvikotlin.core.store.Reducer
import com.arkivanov.mvikotlin.core.store.Store
import com.arkivanov.mvikotlin.core.store.StoreFactory
import com.arkivanov.mvikotlin.logging.store.LoggingStoreFactory
import com.nmichail.meridian.core.presentation.BaseExecutor
import com.nmichail.meridian.features.profile.about.presentation.AboutStore.Intent
import com.nmichail.meridian.features.profile.about.presentation.AboutStore.Label
import com.nmichail.meridian.features.profile.about.presentation.AboutStore.State
import javax.inject.Inject

class AboutStoreFactory @Inject constructor(
	private val storeFactory: StoreFactory,
) {

	internal fun create(): AboutStore =
		object : AboutStore, Store<Intent, State, Label> by LoggingStoreFactory(storeFactory).create(
			name = "AboutStore",
			initialState = State,
			executorFactory = {
				ExecutorImpl()
			},
			reducer = ReducerImpl,
		) {}

	private sealed interface Action

	private sealed interface Msg

	private class ExecutorImpl : BaseExecutor<Intent, Action, State, Msg, Label>() {

		override fun executeIntent(intent: Intent) {
			when (intent) {
				is Intent.Back           -> handleNavigateBack()
				is Intent.OpenRepository -> handleOpenRepository(intent.url)
			}
		}

		private fun handleNavigateBack() {
			publish(Label.NavigateBack)
		}

		private fun handleOpenRepository(url: String) {
			publish(Label.OpenRepository(url))
		}
	}

	private object ReducerImpl : Reducer<State, Msg> {

		override fun State.reduce(msg: Msg): State {
			return this
		}
	}
}