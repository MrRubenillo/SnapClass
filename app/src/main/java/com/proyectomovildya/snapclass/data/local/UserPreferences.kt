package com.proyectomovildya.snapclass.data.local

import android.content.Context
import android.content.SharedPreferences

class UserPreferences(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("snapclass_prefs", Context.MODE_PRIVATE)

    // Guardar y Leer Modo Oscuro
    fun saveDarkMode(isDark: Boolean) {
        prefs.edit().putBoolean("dark_mode", isDark).apply()
    }

    fun isDarkMode(): Boolean {
        // Por defecto false (Modo Claro)
        return prefs.getBoolean("dark_mode", false)
    }

    // Guardar y Leer "Guardar en Galería"
    fun saveGalleryPreference(save: Boolean) {
        prefs.edit().putBoolean("save_gallery", save).apply()
    }

    fun isGalleryEnabled(): Boolean {
        return prefs.getBoolean("save_gallery", true)
    }
}