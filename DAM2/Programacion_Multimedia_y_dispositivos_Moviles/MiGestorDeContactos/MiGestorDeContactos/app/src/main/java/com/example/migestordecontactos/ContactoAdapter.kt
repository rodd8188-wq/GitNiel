package com.example.migestordecontactos

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

// El Adapter conecta la lista de contactos con el RecyclerView.
// El RecyclerView solo crea las filas que se ven en pantalla y las reutiliza al hacer scroll lo que lo hace eficiente.
// "alPulsar" es una función que nos pasa la Activity: se llama cuando el usuario toca un contacto.
class ContactoAdapter(
    private val alPulsar: (ContactoCompleto) -> Unit
) : RecyclerView.Adapter<ContactoAdapter.ViewHolder>() {

    private var lista: List<ContactoCompleto> = emptyList()

    // Cambia la lista y le dice al RecyclerView que se redibuje
    fun actualizar(nuevaLista: List<ContactoCompleto>) {
        lista = nuevaLista
        notifyDataSetChanged()
    }

    // ViewHolder = guarda las vistas de UNA fila para no buscarlas cada vez
    class ViewHolder(vista: View) : RecyclerView.ViewHolder(vista) {
        val tvNombre: TextView = vista.findViewById(R.id.tvNombre)
        val tvTelefono: TextView = vista.findViewById(R.id.tvTelefono)
    }

    // Se llama cuando hace falta crear una fila nueva: "inflamos" el XML item_contacto
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val vista = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_contacto, parent, false)
        return ViewHolder(vista)
    }

    // Se llama para rellenar una fila con los datos del contacto en la posición "position"
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val cc = lista[position]
        holder.tvNombre.text = "${cc.contacto.nombre} ${cc.contacto.apellidos}"
        // firstOrNull() devuelve el primer teléfono o null si no hay ninguno
        holder.tvTelefono.text = cc.telefonos.firstOrNull()?.numero ?: "Sin teléfono"
        holder.itemView.setOnClickListener { alPulsar(cc) }
    }

    override fun getItemCount(): Int = lista.size
}