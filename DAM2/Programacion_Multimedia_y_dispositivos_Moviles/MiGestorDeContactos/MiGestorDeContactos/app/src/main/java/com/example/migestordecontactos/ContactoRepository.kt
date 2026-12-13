package com.example.migestordecontactos

import kotlinx.coroutines.flow.Flow

// El repositorio es un "intermediario" entre el ViewModel y el DAO.
// Aquí ponemos la lógica de guardar un contacto con todos sus datos.
class ContactoRepository(private val dao: ContactoDao) {

    val todos: Flow<List<ContactoCompleto>> = dao.observarTodos()

    fun obtener(id: Long): Flow<ContactoCompleto?> = dao.observarPorId(id)

    // Sirve para CREAR y para EDITAR:
    //  - si contacto.id == 0 -> es nuevo -> insertar
    //  - si no -> ya existe -> actualizar
    // Al editar, borramos sus teléfonos/correos/direcciones antiguos y metemos los nuevos del formulario.
    // Es la forma más sencilla de permitir "añadir, modificar o eliminar" vías de contacto.
    suspend fun guardar(
        contacto: Contacto,
        telefonos: List<Telefono>,
        correos: List<Correo>,
        direcciones: List<Direccion>
    ) {
        val id: Long
        if (contacto.id == 0L) {
            id = dao.insertarContacto(contacto)
        } else {
            dao.actualizarContacto(contacto)
            id = contacto.id
            dao.borrarTelefonos(id)
            dao.borrarCorreos(id)
            dao.borrarDirecciones(id)
        }

        // .copy(contactoId = id) = crea una copia del objeto cambiando solo ese campo
        for (t in telefonos) dao.insertarTelefono(t.copy(contactoId = id))
        for (c in correos) dao.insertarCorreo(c.copy(contactoId = id))
        for (d in direcciones) dao.insertarDireccion(d.copy(contactoId = id))
    }

    // CASCADE, al borrar el contacto se borran solos sus teléfonos, correos y direcciones
    suspend fun eliminar(contacto: Contacto) {
        dao.eliminarContacto(contacto)
    }
}