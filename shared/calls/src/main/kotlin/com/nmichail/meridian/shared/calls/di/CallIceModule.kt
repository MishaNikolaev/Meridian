package com.nmichail.meridian.shared.calls.di

import com.nmichail.meridian.shared.calls.data.api.CallIceApi
import com.nmichail.meridian.shared.calls.data.api.createCallIceApi
import com.nmichail.meridian.shared.calls.data.repository.CallIceRepositoryImpl
import com.nmichail.meridian.shared.calls.domain.repository.CallIceRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import de.jensklingenberg.ktorfit.Ktorfit

@Module
abstract class CallIceModule {
	companion object {
		@Provides
		@JvmStatic
		fun provideCallIceApi(ktorfit: Ktorfit): CallIceApi = ktorfit.createCallIceApi()
	}

	@Binds
	abstract fun bindCallIceRepository(impl: CallIceRepositoryImpl): CallIceRepository
}
