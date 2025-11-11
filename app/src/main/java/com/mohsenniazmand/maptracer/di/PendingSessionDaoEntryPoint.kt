package com.mohsenniazmand.maptracer.di

import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import com.mohsenniazmand.maptracer.data.dao.PendingSessionDao

@EntryPoint
@InstallIn(SingletonComponent::class)
interface PendingSessionDaoEntryPoint {
    fun pendingSessionDao(): PendingSessionDao
}
