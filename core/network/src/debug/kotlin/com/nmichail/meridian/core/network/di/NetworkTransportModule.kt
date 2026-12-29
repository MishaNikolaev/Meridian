package com.nmichail.meridian.core.network.di

import com.nmichail.meridian.core.fakenetwork.di.FakeNetworkModule
import dagger.Module

@Module(includes = [FakeNetworkModule::class])
object NetworkTransportModule