package com.mohsenniazmand.maptracer.service.activity_recognition

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

object SpeedBus {
    private val _speedKmh: MutableStateFlow<Double> = MutableStateFlow(0.0)
    val speedKmh: StateFlow<Double> = _speedKmh

    fun update(valueKmh: Double) {
        _speedKmh.value = valueKmh
    }
}


