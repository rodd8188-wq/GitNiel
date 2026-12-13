package com.example.agenda

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Update
import kotlinx.coroutines.flow.Flow

// El DAO es la lista de operaciones que podemos hacer en la base de datos.
// Solo escribimos la interfaz: Room genera el código real (gracias a KSP).
//
// En Room 3 las funciones que escriben/leen una vez deben ser "suspend"
// (se ejecutan en segundo plano sin bloquear la pantalla).
@Dao
interface ContactoDao {

    // ---------- CONTACTO ----------
    // @Insert devuelve el id que se le ha asignado al nuevo contacto
    @Insert
    suspend fun insertarContacto(contacto: Contacto): Long

    @Update
    suspend fun actualizarContacto(contacto: Contacto)

    @Delete
    suspend fun eliminarContacto(contacto: Contacto)

    // ---------- TELÉFONOS ----------
    @Insert
    suspend fun insertarTelefono(telefono: Telefono)

    @Query("DELETE FROM telefonos WHERE contactoId = :contactoId")
    suspend fun borrarTelefonos(contactoId: Long)

    // ---------- CORREOS ----------
    @Insert
    suspend fun insertarCorreo(correo: Correo)

    @Query("DELETE FROM correos WHERE contactoId = :contactoId")
    suspend fun borrarCorreos(contactoId: Long)

    // ---------- DIRECCIONES ----------
    @Insert
    suspend fun insertarDireccion(direccion: Direccion)

    @Query("DELETE FROM direcciones WHERE contactoId = :contactoId")
    suspend fun borrarDirecciones(contactoId: Long)

    // ---------- CONSULTAS ----------
    // @Transaction: como ContactoCompleto hace varias consultas por dentro
    //               (contacto + teléfonos + correos + direcciones), esto asegura que
    //               se hacen todas juntas y los datos son coherentes.
    // Flow: es un "chorro" de datos. Cada vez que cambia la tabla, Room envía la lista nueva.
    //       Así la pantalla se actualiza sola.
    @Transaction
    @Query("SELECT * FROM contactos")
    fun observarTodos(): Flow<List<ContactoCompleto>>

    // ":id" es un parámetro: se sustituye por el id que le pasamos a la función
    @Transaction
    @Query("SELECT * FROM contactos WHERE id = :id")
    fun observarPorId(id: Long): Flow<ContactoCompleto?>   // el "?" es porque puede no existir
}
