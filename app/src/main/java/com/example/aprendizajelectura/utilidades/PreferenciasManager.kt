package com.example.aprendizajelectura.utilidades

import android.content.Context
import android.content.SharedPreferences

class PreferenciasManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)

    var audiosHabilitados: Boolean
        get() = prefs.getBoolean("audios_habilitados", true)
        set(value) = prefs.edit().putBoolean("audios_habilitados", value).apply()

    var restriccionNiveles: Boolean
        get() = prefs.getBoolean("restriccion_niveles", false)
        set(value) = prefs.edit().putBoolean("restriccion_niveles", value).apply()
}