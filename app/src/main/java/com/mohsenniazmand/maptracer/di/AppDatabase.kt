package com.mohsenniazmand.maptracer.di

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.mohsenniazmand.maptracer.data.IS_DEVELOPMENT_MODE
import com.mohsenniazmand.maptracer.data.dao.UserDao
import com.mohsenniazmand.maptracer.data.model.Converters
import com.mohsenniazmand.maptracer.data.model.User
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Database(entities = [User::class], version = 2, exportSchema = false)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao

    companion object {
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE user ADD COLUMN points TEXT DEFAULT NULL")
                db.execSQL("ALTER TABLE user ADD COLUMN averageSpeed REAL DEFAULT NULL")
            }
        }
    }

    @Module
    @InstallIn(SingletonComponent::class)
    object DatabaseModule {
        @Provides
        @Singleton
        fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
            val builder = Room.databaseBuilder(
                context,
                AppDatabase::class.java,
                "app_database"
            )
                .addMigrations(MIGRATION_1_2)

            if (IS_DEVELOPMENT_MODE) {
                builder.fallbackToDestructiveMigration(false)
            }

            return builder.build()
        }

        @Provides
        fun provideUserDao(database: AppDatabase): UserDao {
            return database.userDao()
        }
    }
}