package com.example.agenda

import android.app.Application
import androidx.room3.Room

// Esta clase se ejecuta lo PRIMERO al abrir la app (hay que ponerla en el AndroidManifest).
// Aquí creamos UNA sola vez la base de datos y las preferencias (patrón Singleton).
class AgendaApp : Application() {

    companion object {
        // companion object = como un "static" de Java: accesible desde cualquier sitio con AgendaApp.prefs
        lateinit var prefs: Prefs   // lateinit = "lo inicializo más tarde (en onCreate)"
    }

    // by lazy = la base de datos se crea la primera vez que se usa, no antes
    val database: AgendaDatabase by lazy {
        Room.databaseBuilder<AgendaDatabase>(applicationContext, "agenda.db").build()
    }

    override fun onCreate() {
        super.onCreate()
        prefs = Prefs(applicationContext)
    }
}
