package com.example.migestordecontactos

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

// El ViewModel guarda los datos de la pantalla y NO se pierde al girar el móvil.
// Las Activities hablan con el ViewModel, y el ViewModel con el Repositorio.
// AndroidViewModel es un ViewModel que recibe la Application (la necesitamos para llegar a la base de datos).
class ContactoViewModel(app: Application) : AndroidViewModel(app) {

    private val repositorio = ContactoRepository(
        (app as AgendaApp).database.contactoDao()   // "as AgendaApp" = convertimos Application en nuestra clase
    )

    // asLiveData() convierte el Flow de Room en LiveData, que la Activity puede "observar"
    val todos: LiveData<List<ContactoCompleto>> = repositorio.todos.asLiveData()

    fun obtener(id: Long): LiveData<ContactoCompleto?> = repositorio.obtener(id).asLiveData()

    // viewModelScope.launch { } = ejecuta el código en segundo plano (corrutina)
    // para no congelar la pantalla mientras se escribe en la base de datos.
    fun guardar(
        contacto: Contacto,
        telefonos: List<Telefono>,
        correos: List<Correo>,
        direcciones: List<Direccion>
    ) {
        viewModelScope.launch {
            repositorio.guardar(contacto, telefonos, correos, direcciones)
        }
    }

    fun eliminar(contacto: Contacto) {
        viewModelScope.launch {
            repositorio.eliminar(contacto)
        }
    }
}