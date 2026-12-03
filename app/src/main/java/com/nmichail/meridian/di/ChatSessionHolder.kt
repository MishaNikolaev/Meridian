package com.nmichail.meridian.di

import com.nmichail.meridian.core.network.di.CoreApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

object ChatSessionHolder {

	private var core: CoreApi? = null
	private val component = MutableStateFlow<ChatSessionComponent?>(null)
	val session = component.asStateFlow()

	fun install(core: CoreApi) {
		this.core = core
	}

	fun current(): ChatSessionComponent? = component.value

	fun open(): ChatSessionComponent {
		val existing = component.value
		if (existing != null) {
			return existing
		}

		val created = DaggerChatSessionComponent.factory().create(checkNotNull(core))
		component.value = created
		return created
	}

	fun reset() {
		component.value = null
	}
}
