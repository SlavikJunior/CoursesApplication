package com.github.slavikjunior.di

import javax.inject.Qualifier

@Qualifier
annotation class CallTimeout

@Qualifier
annotation class ReadTimeout

@Qualifier
annotation class WriteTimeout

@Qualifier
annotation class BaseUrl