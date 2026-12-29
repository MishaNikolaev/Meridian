package com.nmichail.meridian.component.photopicker.di

import com.nmichail.meridian.component.photopicker.data.api.createPhotoApi
import com.nmichail.meridian.component.photopicker.data.datasource.PhotoLocalDataSource
import com.nmichail.meridian.component.photopicker.data.repository.FaceRepositoryImpl
import com.nmichail.meridian.component.photopicker.data.repository.PhotoRepositoryImpl
import com.nmichail.meridian.component.photopicker.domain.repository.FaceRepository
import com.nmichail.meridian.component.photopicker.domain.repository.PhotoRepository
import com.nmichail.meridian.core.di.PerFeature
import com.nmichail.meridian.core.network.config.NetworkConfig
import dagger.Module
import dagger.Provides
import de.jensklingenberg.ktorfit.Ktorfit

@Module(includes = [PhotoLocalModule::class])
object PhotoModule {
	@Provides
	@PerFeature
	@JvmStatic
	fun providePhotoRepository(
		ktorfit: Ktorfit,
		photoLocalDataSource: PhotoLocalDataSource,
		networkConfig: NetworkConfig,
	): PhotoRepository = PhotoRepositoryImpl(
		api = ktorfit.createPhotoApi(),
		client = ktorfit.httpClient,
		networkConfig = networkConfig,
		photoLocalDataSource = photoLocalDataSource,
	)

	@Provides
	@PerFeature
	@JvmStatic
	fun provideFaceRepository(
		ktorfit: Ktorfit,
		photoLocalDataSource: PhotoLocalDataSource,
	): FaceRepository = FaceRepositoryImpl(
		api = ktorfit.createPhotoApi(),
		photoLocalDataSource = photoLocalDataSource,
	)
}