package com.mnz.maptracer.di

import android.content.Context
import com.mnz.maptracer.data.dao.UserDao
import com.mnz.maptracer.data.remote.ApiService
import com.mnz.maptracer.data.repository.AuthRepositoryImpl
import com.mnz.maptracer.data.repository.SpaceRepositoryImpl
import com.mnz.maptracer.data.repository.UserRepositoryImpl
import com.mnz.maptracer.domain.repository.AuthRepository
import com.mnz.maptracer.domain.repository.SettingsRepository
import com.mnz.maptracer.domain.repository.SpaceRepository
import com.mnz.maptracer.domain.repository.UserRepository
import com.mnz.maptracer.util.SecureStorage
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