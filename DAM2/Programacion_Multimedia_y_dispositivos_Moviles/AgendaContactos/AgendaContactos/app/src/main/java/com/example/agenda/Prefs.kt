package com.example.agenda

import android.content.Context
import android.content.SharedPreferences

// Igual que el ejemplo del profesor: una clase que guarda ajustes con SharedPreferences.
// Aquí guardamos UNA preferencia: si ordenamos la lista por apellidos (true) o por nombre (false).
class Prefs(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("agenda_prefs", Context.MODE_PRIVATE)

    // Propiedad con get y set personalizados: al leerla/escribirla, va directamente a SharedPreferences
    var ordenarPorApellido: Boolean
        get() = prefs.getBoolean("ordenar_apellido", false)   // false = valor por defecto
        set(value) = prefs.edit().putBoolean("ordenar_apellido", value).apply()
        // apply() guarda en segundo plano
}
