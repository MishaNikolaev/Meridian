package com.nmichail.meridian.shared.bots.recordings.di

import com.nmichail.meridian.core.di.PerFeature
import com.nmichail.meridian.shared.bots.recordings.data.api.RecordingApi
import com.nmichail.meridian.shared.bots.recordings.data.api.createRecordingApi
import com.nmichail.meridian.shared.bots.recordings.data.repository.RecordingRepositoryImpl
import com.nmichail.meridian.shared.bots.recordings.domain.repository.RecordingRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import de.jensklingenberg.ktorfit.Ktorfit

@Module
abstract class RecordingsModule {

	companion object {

		@Provides
		@PerFeature
		@JvmStatic
		fun provideRecordingApi(ktorfit: Ktorfit): RecordingApi = ktorfit.createRecordingApi()
	}

	@Binds
	abstract fun bindRecordingRepository(impl: RecordingRepositoryImpl): RecordingRepository
}