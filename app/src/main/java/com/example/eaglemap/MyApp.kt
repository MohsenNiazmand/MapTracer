package com.example.eaglemap

import android.app.Application
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ProcessLifecycleOwner
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class MyApp : Application(), DefaultLifecycleObserver {
    companion object {
        val appVisibility = MutableLiveData<Boolean>()
    }

    override fun onCreate() {
        super<Application>.onCreate()

        // Initializing libraries or other setup code...

        ProcessLifecycleOwner.get().lifecycle.addObserver(this)
    }

    override fun onStop(owner: LifecycleOwner) {
        super.onStop(owner)
        // App goes to background
        appVisibility.postValue(false)
    }

    override fun onStart(owner: LifecycleOwner) {
        super.onStart(owner)
        // App comes to foreground
        appVisibility.postValue(true)

    }
}