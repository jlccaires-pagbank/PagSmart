package com.jlccaires.pagsmart.di

import com.jlccaires.pagsmart.data.network.NetworkModule
import org.koin.core.annotation.ComponentScan
import org.koin.core.annotation.Module

@Module(includes = [NetworkModule::class])
@ComponentScan("com.jlccaires.pagsmart")
class AppModule
