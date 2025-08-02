package com.mohsen.niazmand.maptracer.domain.repository

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class SettingsRepository(context: Context) {

    private val sharedPreferences: SharedPreferences =
        context.getSharedPreferences("app_preferences", Context.MODE_PRIVATE)

    private val _currentLanguage = MutableStateFlow(getSavedLanguage())
    val currentLanguage: StateFlow<String> = _currentLanguage

    // Retrieve the saved language or default to "en"
    private fun getSavedLanguage(): String {
        return sharedPreferences.getString("selected_language", "en") ?: "en"
    }

    // Save the selected language in SharedPreferences
    fun setLanguage(language: String) {
        sharedPreferences.edit() { putString("selected_language", language) }
        _currentLanguage.value = language
    }
}