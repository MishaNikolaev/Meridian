package com.nmichail.meridian.component.photopicker.di

import android.content.Context
import com.nmichail.meridian.component.photopicker.data.datasource.PhotoLocalDataSource
import com.nmichail.meridian.component.photopicker.data.datasource.PhotoLocalDataSourceImpl
import com.nmichail.meridian.core.di.ApplicationContext
import dagger.Module
import dagger.Provides

@Module
object PhotoLocalModule {
	@Provides
	@JvmStatic
	fun providePhotoLocalDataSource(
		@ApplicationContext context: Context,
	): PhotoLocalDataSource = PhotoLocalDataSourceImpl(context)
}