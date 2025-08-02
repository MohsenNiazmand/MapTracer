package com.mohsen.niazmand.maptracer.di

import android.content.Context
import com.mohsen.niazmand.maptracer.data.dao.UserDao
import com.mohsen.niazmand.maptracer.data.remote.ApiService
import com.mohsen.niazmand.maptracer.data.repository.AuthRepositoryImpl
import com.mohsen.niazmand.maptracer.data.repository.SpaceRepositoryImpl
import com.mohsen.niazmand.maptracer.data.repository.UserRepositoryImpl
import com.mohsen.niazmand.maptracer.domain.repository.AuthRepository
import com.mohsen.niazmand.maptracer.domain.repository.SettingsRepository
import com.mohsen.niazmand.maptracer.domain.repository.SpaceRepository
import com.mohsen.niazmand.maptracer.domain.repository.UserRepository
import com.mohsen.niazmand.maptracer.util.SecureStorage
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
    fun provideSpaceRepository(apiService: ApiService,secureStorage: SecureStorage,) : SpaceRepository{
        return SpaceRepositoryImpl(apiService,secureStorage)
    }

    @Provides
    @Singleton
    fun provideLanguageRepository(@ApplicationContext context: Context): SettingsRepository {
        return SettingsRepository(context)
    }
}