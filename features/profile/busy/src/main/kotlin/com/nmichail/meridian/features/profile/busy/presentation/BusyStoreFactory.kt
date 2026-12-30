package com.nmichail.meridian.features.profile.busy.presentation

import com.arkivanov.mvikotlin.core.store.Reducer
import com.arkivanov.mvikotlin.core.store.SimpleBootstrapper
import com.arkivanov.mvikotlin.core.store.Store
import com.arkivanov.mvikotlin.core.store.StoreFactory
import com.arkivanov.mvikotlin.logging.store.LoggingStoreFactory
import com.nmichail.meridian.core.network.error.presentation.BlockingErrorProcessResult
import com.nmichail.meridian.core.network.error.presentation.ErrorDelegate
import com.nmichail.meridian.core.network.error.userMessage
import com.nmichail.meridian.core.presentation.BaseExecutor
import com.nmichail.meridian.features.profile.busy.presentation.BusyStore.Intent
import com.nmichail.meridian.features.profile.busy.presentation.BusyStore.Label
import com.nmichail.meridian.features.profile.busy.presentation.BusyStore.State
import com.nmichail.meridian.features.profile.busy.presentation.compose.planSlotLabels
import com.nmichail.meridian.shared.busy.domain.usecase.LoadOwnBusyUseCase
import com.nmichail.meridian.shared.busy.domain.usecase.SaveBusySlotsUseCase
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive

class BusyStoreFactory @Inject constructor(
	private val storeFactory: StoreFactory,
	private val loadOwnBusyUseCase: LoadOwnBusyUseCase,
	private val saveBusySlotsUseCase: SaveBusySlotsUseCase,
	private val errorDelegate: ErrorDelegate,
) {

	internal fun create(): BusyStore =
		object : BusyStore, Store<Intent, State, Label> by LoggingStoreFactory(storeFactory).create(
			name = "BusyStore",
			initialState = State.Initial,
			bootstrapper = SimpleBootstrapper(Action.Load),
			executorFactory = {
				ExecutorImpl(
					loadOwnBusyUseCase = loadOwnBusyUseCase,
					saveBusySlotsUseCase = saveBusySlotsUseCase,
					errorDelegate = errorDelegate,
				)
			},
			reducer = ReducerImpl,
		) {}

	private sealed interface Action {
		data object Load : Action
	}

	private sealed interface Msg {
		data class Loading(
			val day: LocalDate,
		) : Msg

		data class Loaded(
			val day: LocalDate,
			val slots: Set<Int>,
		) : Msg

		data class LoadFailed(
			val day: LocalDate,
			val message: Int,
		) : Msg

		data class SlotsChanged(
			val slots: Set<Int>,
			val updating: Boolean,
		) : Msg
	}

	private class ExecutorImpl(
		private val loadOwnBusyUseCase: LoadOwnBusyUseCase,
		private val saveBusySlotsUseCase: SaveBusySlotsUseCase,
		private val errorDelegate: ErrorDelegate,
	) : BaseExecutor<Intent, Action, State, Msg, Label>() {

		private var loadJob: Job? = null
		private var day: LocalDate = LocalDate.now()

		override fun executeAction(action: Action) {
			when (action) {
				Action.Load -> handleLoad(day)
			}
		}

		override fun executeIntent(intent: Intent) {
			when (intent) {
				is Intent.Load    -> handleLoad(day)
				is Intent.Back    -> handleNavigateBack()
				is Intent.PickDay -> handlePickDay(intent.date)
				is Intent.Toggle  -> handleToggle(intent.slot)
			}
		}

		private fun handleNavigateBack() {
			publish(Label.NavigateBack)
		}

		private fun handlePickDay(date: LocalDate) {
			val current = state()
			if (date < LocalDate.now() || (current is State.Content && date == current.day)) {
				return
			}

			handleLoad(date)
		}

		private fun handleToggle(slot: Int) {
			val current = state() as? State.Content ?: return
			if (current.updating || slot !in planSlotLabels.indices) {
				return
			}

			val selected = if (slot in current.slots) {
				current.slots - slot
			} else {
				current.slots + slot
			}

			dispatch(
				Msg.SlotsChanged(
					slots = selected,
					updating = true,
				),
			)

			launchSafe {
				val slots = saveBusySlotsUseCase(
					current.day.toString(),
					selected.sorted()
				)

				dispatch(
					Msg.SlotsChanged(
						slots = slots.toSet(),
						updating = false,
					),
				)
			} catch { error ->
				dispatch(
					Msg.SlotsChanged(
						slots = current.slots,
						updating = false,
					),
				)

				errorDelegate.processNonBlockingError(error)
			}
		}

		private fun handleLoad(date: LocalDate) {
			val current = state()
			if (current is State.Content && current.updating) {
				return
			}

			day = date
			loadJob?.cancel()

			dispatch(Msg.Loading(day = date))

			loadJob = launchSafe {
				val slots = loadOwnBusyUseCase(date.toString())
				ensureActive()

				dispatch(
					Msg.Loaded(
						day = date,
						slots = slots.toSet(),
					),
				)
			} catch { error ->
				handleLoadFailure(error, date)
			}
		}

		private fun handleLoadFailure(error: Exception, date: LocalDate) {
			val result = errorDelegate.processBlockingError(
				exception = error,
				retryIntent = Intent.Load,
				backIntent = Intent.Back,
			)

			if (result is BlockingErrorProcessResult.NotHandled<*>) {
				dispatch(
					Msg.LoadFailed(
						day = date,
						message = error.userMessage(),
					),
				)
			}
		}
	}

	private object ReducerImpl : Reducer<State, Msg> {

		override fun State.reduce(msg: Msg): State =
			when (msg) {
				is Msg.Loading      -> State.Loading(day = msg.day)

				is Msg.Loaded       -> State.Content(
					day = msg.day,
					slots = msg.slots,
					updating = false,
				)

				is Msg.LoadFailed   -> State.Error(
					day = msg.day,
					message = msg.message,
				)

				is Msg.SlotsChanged -> {
					val content = this as? State.Content ?: return this

					content.copy(
						slots = msg.slots,
						updating = msg.updating,
					)
				}
			}
	}
}