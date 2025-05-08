package com.mohsenniazmand.maptracer.util
import android.content.Context
import android.content.res.Configuration
import android.view.View
import androidx.core.view.ViewCompat
import java.util.Locale

fun Context.updateLocale(language: String) {
//    val locale = Locale(language)
//    Locale.setDefault(locale)
//
//    val config = resources.configuration
//    config.setLocale(locale)
//
//    // Update configuration for the current resources
//    resources.updateConfiguration(config, resources.displayMetrics)
    val locale = Locale(language)
    Locale.setDefault(locale)

    val config = Configuration(resources.configuration)
    config.setLocale(locale)

    applicationContext.createConfigurationContext(config)
}

fun forceLayoutDirection(rootView: View, language: String) {
    // Force LTR or RTL direction based on the selected language
    val layoutDirection = if (isRTLLanguage(language)) {
        View.LAYOUT_DIRECTION_RTL
    } else {
        View.LAYOUT_DIRECTION_LTR
    }

    // Set the layout direction on the root view
    rootView.layoutDirection=layoutDirection
}

fun isRTLLanguage(language: String): Boolean {
    return when (language) {
        "ar", "fa", "he", "ur" -> true  // RTL languages
        else -> false  // LTR languages
    }
}