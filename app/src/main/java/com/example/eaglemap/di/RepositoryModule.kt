package com.example.eaglemap.di

import android.content.Context
import com.example.eaglemap.data.dao.UserDao
import com.example.eaglemap.data.remote.ApiService
import com.example.eaglemap.data.repository.AuthRepositoryImpl
import com.example.eaglemap.data.repository.SpaceRepositoryImpl
import com.example.eaglemap.data.repository.UserRepositoryImpl
import com.example.eaglemap.domain.repository.AuthRepository
import com.example.eaglemap.domain.repository.SettingsRepository
import com.example.eaglemap.domain.repository.SpaceRepository
import com.example.eaglemap.domain.repository.UserRepository
import com.example.eaglemap.util.SecureStorage
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {


    @Provides
    @Singleton
    fun provideAuthRepository(apiService: ApiService,secureStorage: SecureStorage,userDao: UserDao): AuthRepository {
        return AuthRepositoryImpl(apiService,secureStorage,)
    }

    @Provides
    @Singleton
    fun provideUserRepository(apiService: ApiService,userDao: UserDao) : UserRepository{
        return UserRepositoryImpl(apiService,userDao)
    }

    @Provides
    @Singleton
    fun provideSpaceRepository(apiService: ApiService) : SpaceRepository{
        return SpaceRepositoryImpl(apiService)
    }

    @Provides
    @Singleton
    fun provideLanguageRepository(@ApplicationContext context: Context): SettingsRepository {
        return SettingsRepository(context)
    }
}