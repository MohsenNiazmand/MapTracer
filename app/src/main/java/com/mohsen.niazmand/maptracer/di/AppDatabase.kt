package com.mohsen.niazmand.maptracer.di

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.mohsen.niazmand.maptracer.data.dao.UserDao
import com.mohsen.niazmand.maptracer.data.model.Converters
import com.mohsen.niazmand.maptracer.data.model.User
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Database(entities = [User::class], version = 1, exportSchema = false)
@TypeConverters(Converters::class)  // Register the converters here
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao

    @Module
    @InstallIn(SingletonComponent::class)
    object DatabaseModule {
        @Provides
        @Singleton
        fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
            return Room.databaseBuilder(
                context,
                AppDatabase::class.java,
                "app_database"
            ).build()
        }

        @Provides
        fun provideUserDao(database: AppDatabase): UserDao {
            return database.userDao()
        }
    }
}