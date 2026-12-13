package com.example.agenda

import androidx.room3.Database
import androidx.room3.RoomDatabase

// Esta clase es "la base de datos". Solo hay que decirle:
//  - entities: qué tablas tiene
//  - version: número de versión (si cambias las tablas hay que subirlo)
// exportSchema = false -> no guardamos el esquema en un archivo (así evitamos un aviso)
@Database(
    entities = [Contacto::class, Telefono::class, Correo::class, Direccion::class],
    version = 1,
    exportSchema = false
)
abstract class AgendaDatabase : RoomDatabase() {
    // Room escribe el cuerpo de esta función por nosotros
    abstract fun contactoDao(): ContactoDao
}
