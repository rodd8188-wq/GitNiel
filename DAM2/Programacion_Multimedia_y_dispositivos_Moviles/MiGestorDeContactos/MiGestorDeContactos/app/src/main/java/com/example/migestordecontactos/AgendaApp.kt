package com.example.migestordecontactos

import android.app.Application
import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver

// Esta clase se ejecuta lo primero al abrir la app y hay que ponerla en el AndroidManifest.
// Aquí creamos UNA sola vez la base de datos y las preferencias del patrón Singleton.
class AgendaApp : Application() {

    companion object {
        // companion object = como un "static" de Java: accesible desde cualquier sitio con AgendaApp.prefs
        lateinit var prefs: Prefs   // lateinit = "lo inicializo más tarde en onCreate"
    }

    // by lazy = la base de datos se crea la primera vez que se usa, no antes
    val database: AgendaDatabase by lazy {
        Room.databaseBuilder<AgendaDatabase>(applicationContext, "agenda.db")
            .setDriver(BundledSQLiteDriver()) // Room 3 mnecesita un driver, si no da error
            .build()                          // crea la base de datos
    }

    override fun onCreate() {
        super.onCreate()
        prefs = Prefs(applicationContext)
    }
}