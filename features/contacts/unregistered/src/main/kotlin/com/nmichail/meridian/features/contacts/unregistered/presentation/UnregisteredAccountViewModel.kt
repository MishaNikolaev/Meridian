package com.nmichail.meridian.features.contacts.unregistered.presentation

import com.nmichail.meridian.core.presentation.BaseViewModel
import javax.inject.Inject

class UnregisteredAccountViewModel @Inject constructor(
	private val router: UnregisteredAccountRouter,
) : BaseViewModel<Unit, UnregisteredAccountIntent, Nothing>() {

	override fun initState(): Unit = Unit

	override fun applyIntent(intent: UnregisteredAccountIntent) {
		when (intent) {
			UnregisteredAccountIntent.Back -> router.navigateBack()
		}
	}
}