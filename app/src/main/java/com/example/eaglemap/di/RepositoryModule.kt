package com.example.eaglemap.di

import com.example.eaglemap.data.remote.ApiService
import com.example.eaglemap.data.repository.AuthRepositoryImpl
import com.example.eaglemap.data.repository.PostRepositoryImpl
import com.example.eaglemap.domain.repository.AuthRepository
import com.example.eaglemap.domain.repository.PostRepository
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
    fun providePostRepository(apiService: ApiService): PostRepository {
        return PostRepositoryImpl(apiService)
    }

    @Provides
    @Singleton
    fun provideAuthRepository(apiService: ApiService): AuthRepository {
        return AuthRepositoryImpl(apiService)
    }
}