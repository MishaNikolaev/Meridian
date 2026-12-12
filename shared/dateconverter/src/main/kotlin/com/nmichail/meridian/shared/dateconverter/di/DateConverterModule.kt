package com.nmichail.meridian.shared.dateconverter.di

import com.nmichail.meridian.shared.dateconverter.DateConverter
import com.nmichail.meridian.shared.dateconverter.DateConverterImpl
import dagger.Binds
import dagger.Module

@Module
abstract class DateConverterModule {

	@Binds
	abstract fun bindDateConverter(impl: DateConverterImpl): DateConverter
}