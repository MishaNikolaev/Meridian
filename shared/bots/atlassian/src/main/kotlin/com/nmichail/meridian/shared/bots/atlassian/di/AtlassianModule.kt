package com.nmichail.meridian.shared.bots.atlassian.di

import com.nmichail.meridian.core.di.PerFeature
import com.nmichail.meridian.shared.bots.atlassian.data.api.JiraApi
import com.nmichail.meridian.shared.bots.atlassian.data.api.createJiraApi
import com.nmichail.meridian.shared.bots.atlassian.data.repository.JiraPlanRepositoryImpl
import com.nmichail.meridian.shared.bots.atlassian.domain.repository.JiraPlanRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import de.jensklingenberg.ktorfit.Ktorfit

@Module
abstract class AtlassianModule {

	companion object {

		@Provides
		@PerFeature
		@JvmStatic
		fun provideJiraApi(ktorfit: Ktorfit): JiraApi = ktorfit.createJiraApi()
	}

	@Binds
	abstract fun bindJiraPlanRepository(impl: JiraPlanRepositoryImpl): JiraPlanRepository
}