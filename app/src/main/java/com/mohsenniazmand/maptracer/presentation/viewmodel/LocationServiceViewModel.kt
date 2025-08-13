package com.mohsenniazmand.maptracer.presentation.viewmodel

import android.location.LocationManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mohsenniazmand.maptracer.util.LocationServiceObserver
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LocationServiceViewModel @Inject constructor(
    private val locationServiceObserver: LocationServiceObserver,
    private val locationManager: LocationManager
) : ViewModel() {

    // State flow to expose location service status
    private val _isLocationEnabled = MutableStateFlow(getCurrentLocationStatus())
    val isLocationEnabled = _isLocationEnabled.asStateFlow()

    init {
        // Start observing location service changes
        viewModelScope.launch {
            locationServiceObserver.observe().collect { isLocationAvailable ->
                _isLocationEnabled.value = isLocationAvailable
            }
        }
    }

    // Helper function to get current location service status
    private fun getCurrentLocationStatus(): Boolean {
        return locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
               locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
    }
} 