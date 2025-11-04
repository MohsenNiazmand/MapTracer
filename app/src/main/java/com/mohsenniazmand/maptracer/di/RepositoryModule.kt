package com.mohsenniazmand.maptracer.di

import android.content.Context
import com.mohsenniazmand.maptracer.data.dao.PendingSessionDao
import com.mohsenniazmand.maptracer.data.dao.UserDao
import com.mohsenniazmand.maptracer.data.remote.ApiService
import com.mohsenniazmand.maptracer.data.repository.AuthRepositoryImpl
import com.mohsenniazmand.maptracer.data.repository.SpaceRepositoryImpl
import com.mohsenniazmand.maptracer.data.repository.UserRepositoryImpl
import com.mohsenniazmand.maptracer.domain.repository.AuthRepository
import com.mohsenniazmand.maptracer.domain.repository.SettingsRepository
import com.mohsenniazmand.maptracer.domain.repository.SpaceRepository
import com.mohsenniazmand.maptracer.domain.repository.UserRepository
import com.mohsenniazmand.maptracer.util.SecureStorage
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
        return AuthRepositoryImpl(apiService,secureStorage,userDao)
    }

    @Provides
    @Singleton
    fun provideUserRepository(apiService: ApiService,userDao: UserDao) : UserRepository{
        return UserRepositoryImpl(apiService,userDao)
    }

    @Provides
    @Singleton
    fun provideSpaceRepository(
        apiService: ApiService,
        secureStorage: SecureStorage,
        pendingSessionDao: PendingSessionDao
    ) : SpaceRepository{
        return SpaceRepositoryImpl(apiService, secureStorage, pendingSessionDao)
    }

    @Provides
    @Singleton
    fun provideLanguageRepository(@ApplicationContext context: Context): SettingsRepository {
        return SettingsRepository(context)
    }
}