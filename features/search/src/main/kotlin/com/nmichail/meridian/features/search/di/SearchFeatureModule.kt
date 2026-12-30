package com.nmichail.meridian.features.search.di

import android.content.Context
import android.content.SharedPreferences
import androidx.lifecycle.ViewModel
import com.arkivanov.mvikotlin.core.store.StoreFactory
import com.arkivanov.mvikotlin.main.store.DefaultStoreFactory
import com.nmichail.meridian.core.di.ApplicationContext
import com.nmichail.meridian.core.presentation.di.ViewModelKey
import com.nmichail.meridian.shared.contacts.di.ContactsDataModule
import com.nmichail.meridian.features.search.data.datasource.SearchDataSource
import com.nmichail.meridian.features.search.data.datasource.SearchDataSourceImpl
import com.nmichail.meridian.features.search.data.repository.SearchRepositoryImpl
import com.nmichail.meridian.features.search.domain.repository.SearchRepository
import com.nmichail.meridian.features.search.presentation.SearchViewModel
import com.nmichail.meridian.shared.organization.di.OrganizationModule
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.multibindings.IntoMap

@Module(includes = [ContactsDataModule::class, OrganizationModule::class])
abstract class SearchFeatureModule {

	companion object {

		@Provides
		@JvmStatic
		fun provideSearchPreferences(
			@ApplicationContext context: Context,
		): SharedPreferences = context.getSharedPreferences(
			SearchDataSourceImpl.SEARCH_PREFERENCES,
			Context.MODE_PRIVATE,
		)

		@Provides
		@JvmStatic
		fun provideStoreFactory(): StoreFactory = DefaultStoreFactory()
	}

	@Binds
	abstract fun bindSearchDataSource(impl: SearchDataSourceImpl): SearchDataSource

	@Binds
	abstract fun bindSearchRepository(impl: SearchRepositoryImpl): SearchRepository

	@Binds
	@IntoMap
	@ViewModelKey(SearchViewModel::class)
	abstract fun bindSearchViewModel(viewModel: SearchViewModel): ViewModel
}