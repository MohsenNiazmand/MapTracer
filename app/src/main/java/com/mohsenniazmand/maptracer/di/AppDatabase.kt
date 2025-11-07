package com.mohsenniazmand.maptracer.di

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.mohsenniazmand.maptracer.data.IS_DEVELOPMENT_MODE
import com.mohsenniazmand.maptracer.data.dao.PendingSessionDao
import com.mohsenniazmand.maptracer.data.dao.UserDao
import com.mohsenniazmand.maptracer.data.model.Converters
import com.mohsenniazmand.maptracer.data.model.PendingSession
import com.mohsenniazmand.maptracer.data.model.User
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Database(entities = [User::class, PendingSession::class], version = 3, exportSchema = false)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun pendingSessionDao(): PendingSessionDao

    companion object {
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE user ADD COLUMN points TEXT DEFAULT NULL")
                db.execSQL("ALTER TABLE user ADD COLUMN averageSpeed REAL DEFAULT NULL")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Update user table
                db.execSQL("ALTER TABLE user ADD COLUMN sessions TEXT DEFAULT NULL")
                try {
                    db.execSQL("ALTER TABLE user DROP COLUMN points")
                } catch (e: Exception) {
                    // Column might not exist
                }
                try {
                    db.execSQL("ALTER TABLE user DROP COLUMN averageSpeed")
                } catch (e: Exception) {
                    // Column might not exist
                }

                // Create pending_sessions table
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS pending_sessions (
                        id TEXT NOT NULL PRIMARY KEY,
                        session TEXT NOT NULL,
                        createdAt INTEGER NOT NULL,
                        isCurrent INTEGER NOT NULL DEFAULT 0
                    )
                """.trimIndent())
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
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3)


            if (IS_DEVELOPMENT_MODE) {
                builder.fallbackToDestructiveMigration(false)
            }

            return builder.build()
        }

        @Provides
        fun provideUserDao(database: AppDatabase): UserDao {
            return database.userDao()
        }

        @Provides
        fun providePendingSessionDao(database: AppDatabase): PendingSessionDao {
            return database.pendingSessionDao()
        }
    }
}