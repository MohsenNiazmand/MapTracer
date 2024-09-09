package com.example.eaglemap.util
import android.content.Context
import android.content.res.Configuration
import java.util.Locale

fun Context.updateLocale(language: String) {
    val locale = Locale(language)
    Locale.setDefault(locale)

    val config = Configuration(resources.configuration).apply {
        setLocale(locale)
        setLayoutDirection(locale) // Optional, set the layout direction based on locale
    }

    resources.updateConfiguration(config, resources.displayMetrics)
}
