package com.example.migestordecontactos

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

// Pantalla principal: lista de contactos + buscador + botón de ordenar + botón de nuevo contacto
class MainActivity : AppCompatActivity() {

    // "by viewModels()" nos da el ViewModel (lo crea la primera vez y lo reutiliza después)
    private val viewModel: ContactoViewModel by viewModels()

    private lateinit var adapter: ContactoAdapter
    private lateinit var etBuscar: EditText
    private lateinit var btnOrden: Button

    // Aquí guardamos la lista completa tal como viene de la base de datos
    private var listaCompleta: List<ContactoCompleto> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        etBuscar = findViewById(R.id.etBuscar)
        btnOrden = findViewById(R.id.btnOrden)
        val btnNuevo = findViewById<Button>(R.id.btnNuevo)
        val recycler = findViewById<RecyclerView>(R.id.recyclerContactos)

        // Al pulsar un contacto abrimos la pantalla de detalle y le pasamos su id
        adapter = ContactoAdapter { cc ->
            val intent = Intent(this, DetalleActivity::class.java)
            intent.putExtra("contacto_id", cc.contacto.id)
            startActivity(intent)
        }
        recycler.layoutManager = LinearLayoutManager(this)   // lista vertical
        recycler.adapter = adapter

        // observe = "avísame cada vez que la lista cambie en la base de datos"
        viewModel.todos.observe(this) { lista ->
            listaCompleta = lista
            mostrarLista()
        }

        // doAfterTextChanged = se ejecuta cada vez que el usuario escribe en el buscador
        etBuscar.doAfterTextChanged { mostrarLista() }

        // Botón de orden: cambia la preferencia guardada y vuelve a ordenar
        btnOrden.setOnClickListener {
            AgendaApp.prefs.ordenarPorApellido = !AgendaApp.prefs.ordenarPorApellido
            mostrarLista()
        }

        // Para crear un contacto abrimos el formulario SIN id (se entiende que es nuevo)
        btnNuevo.setOnClickListener {
            startActivity(Intent(this, EditarActivity::class.java))
        }
    }

    // Filtra por lo escrito en el buscador y ordena según la preferencia
    private fun mostrarLista() {
        val texto = etBuscar.text.toString().trim().lowercase()
        val porApellido = AgendaApp.prefs.ordenarPorApellido

        // filter = se queda solo con los contactos que cumplen la condición
        // any = "algún elemento cumple": aquí, algún teléfono contiene el texto
        val filtrada = listaCompleta.filter { cc ->
            texto.isEmpty() ||
                    cc.contacto.nombre.lowercase().contains(texto) ||
                    cc.contacto.apellidos.lowercase().contains(texto) ||
                    cc.telefonos.any {
                        it.numero.contains(texto) || it.etiqueta.lowercase().contains(texto)
                    }
        }

        // sortedBy = ordena por el valor que le indicamos
        val ordenada = if (porApellido) {
            filtrada.sortedBy { it.contacto.apellidos.lowercase() }
        } else {
            filtrada.sortedBy { it.contacto.nombre.lowercase() }
        }

        btnOrden.text = if (porApellido) "Orden: Apellido" else "Orden: Nombre"
        adapter.actualizar(ordenada)
    }
}
