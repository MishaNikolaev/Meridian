package com.nmichail.meridian.features.profile.busy.presentation

import com.nmichail.meridian.core.network.error.presentation.ErrorDelegate
import com.nmichail.meridian.core.network.error.userMessage
import com.nmichail.meridian.core.presentation.BaseViewModel
import com.nmichail.meridian.features.profile.busy.presentation.compose.planSlotLabels
import com.nmichail.meridian.shared.busy.domain.usecase.LoadOwnBusyUseCase
import com.nmichail.meridian.shared.busy.domain.usecase.SaveBusySlotsUseCase
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive

class BusyViewModel @Inject constructor(
	private val loadOwnBusyUseCase: LoadOwnBusyUseCase,
	private val saveBusySlotsUseCase: SaveBusySlotsUseCase,
	private val errorDelegate: ErrorDelegate,
	private val router: BusyRouter,
) : BaseViewModel<BusyState, BusyIntent, Nothing>() {

	private var loadJob: Job? = null

	override fun initState(): BusyState = BusyState.Initial

	override fun applyIntent(intent: BusyIntent) {
		when (intent) {
			BusyIntent.Load       -> handleLoad(
				when (val current = state.value) {
					BusyState.Initial    -> LocalDate.now()
					is BusyState.Loading -> current.day
					is BusyState.Content -> current.day
					is BusyState.Error   -> current.day
				},
			)

			BusyIntent.Back       -> router.navigateBack()
			is BusyIntent.PickDay -> handlePickDay(intent.date)
			is BusyIntent.Toggle  -> handleToggle(intent.slot)
		}
	}

	private fun handlePickDay(date: LocalDate) {
		val current = state.value
		if (date < LocalDate.now() || (current is BusyState.Content && date == current.day)) {
			return
		}
		handleLoad(date)
	}

	private fun handleToggle(slot: Int) {
		val current = state.value as? BusyState.Content ?: return
		if (current.updating || slot !in planSlotLabels.indices) {
			return
		}

		val selected = if (slot in current.slots) current.slots - slot else current.slots + slot
		setState(current.copy(slots = selected, updating = true))
		launchTry {
			val saved = saveBusySlotsUseCase(current.day.toString(), selected.sorted())
			setState(current.copy(slots = saved.toSet()))
		} catch { error ->
			setState(current)
			errorDelegate.processNonBlockingError(error)
		}
	}

	private fun handleLoad(date: LocalDate) {
		val current = state.value
		if (current is BusyState.Content && current.updating) {
			return
		}

		loadJob?.cancel()
		setState(BusyState.Loading(day = date))
		loadJob = launchTry {
			val slots = loadOwnBusyUseCase(date.toString())
			ensureActive()
			setState(BusyState.Content(day = date, slots = slots.toSet(), updating = false))
		} catch { error ->
			setState(BusyState.Error(day = date, message = error.userMessage()))
		}
	}
}