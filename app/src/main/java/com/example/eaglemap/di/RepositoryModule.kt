package com.example.eaglemap.di

import com.example.eaglemap.data.remote.ApiService
import com.example.eaglemap.data.repository.AuthRepositoryImpl
import com.example.eaglemap.domain.repository.AuthRepository
import com.example.eaglemap.util.SecureStorage
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {


    @Provides
    @Singleton
    fun provideAuthRepository(apiService: ApiService,secureStorage: SecureStorage): AuthRepository {
        return AuthRepositoryImpl(apiService,secureStorage)
    }
}