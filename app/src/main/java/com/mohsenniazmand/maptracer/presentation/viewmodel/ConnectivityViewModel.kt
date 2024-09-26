package com.mohsenniazmand.maptracer.presentation.viewmodel

import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mohsenniazmand.maptracer.util.ConnectivityObserver
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ConnectivityViewModel @Inject constructor(
    private val connectivityObserver: ConnectivityObserver,
    private val connectivityManager: ConnectivityManager
) : ViewModel() {

    // State flow to expose network connectivity status
    private val _isConnected = MutableStateFlow(getCurrentConnectivityStatus()) // Initialize with real status
    val isConnected = _isConnected.asStateFlow()

    init {
        // Start observing network changes
        viewModelScope.launch {
            connectivityObserver.observe().collect { isNetworkAvailable ->
                _isConnected.value = isNetworkAvailable
            }
        }
    }

    // Helper function to get current network status
    private fun getCurrentConnectivityStatus(): Boolean {
        val activeNetwork = connectivityManager.activeNetwork ?: return false
        val networkCapabilities = connectivityManager.getNetworkCapabilities(activeNetwork) ?: return false
        return networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }
}