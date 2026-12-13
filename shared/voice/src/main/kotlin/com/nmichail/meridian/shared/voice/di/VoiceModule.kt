package com.nmichail.meridian.shared.voice.di

import android.content.Context
import com.nmichail.meridian.core.di.ApplicationContext
import com.nmichail.meridian.core.di.PerFeature
import com.nmichail.meridian.shared.voice.data.api.VoiceApi
import com.nmichail.meridian.shared.voice.data.api.createVoiceApi
import com.nmichail.meridian.shared.voice.data.datasource.VoiceLoudnessDataSource
import com.nmichail.meridian.shared.voice.data.datasource.VoiceLoudnessDataSourceImpl
import com.nmichail.meridian.shared.voice.data.repository.VoiceRepositoryImpl
import com.nmichail.meridian.shared.voice.domain.repository.VoiceRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import de.jensklingenberg.ktorfit.Ktorfit

@Module
abstract class VoiceModule {
	companion object {
		@Provides
		@PerFeature
		@JvmStatic
		fun provideVoiceApi(ktorfit: Ktorfit): VoiceApi = ktorfit.createVoiceApi()

		@Provides
		@PerFeature
		@JvmStatic
		fun provideVoiceLoudnessDataSource(
			@ApplicationContext context: Context,
		): VoiceLoudnessDataSource = VoiceLoudnessDataSourceImpl(context)
	}

	@Binds
	abstract fun bindVoiceRepository(repository: VoiceRepositoryImpl): VoiceRepository
}
