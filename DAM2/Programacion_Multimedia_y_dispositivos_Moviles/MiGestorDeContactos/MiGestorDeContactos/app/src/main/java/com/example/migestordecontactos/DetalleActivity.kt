package com.example.migestordecontactos

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

// Pantalla de detalle: muestra toda la información de un contacto
class DetalleActivity : AppCompatActivity() {

    private val viewModel: ContactoViewModel by viewModels()

    private lateinit var tvNombre: TextView
    private lateinit var tvEmpresa: TextView
    private lateinit var tvNotas: TextView
    private lateinit var llTelefonos: LinearLayout
    private lateinit var llCorreos: LinearLayout
    private lateinit var llDirecciones: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detalle)
        title = "Detalle"

        tvNombre = findViewById(R.id.tvNombreCompleto)
        tvEmpresa = findViewById(R.id.tvEmpresa)
        tvNotas = findViewById(R.id.tvNotas)
        llTelefonos = findViewById(R.id.llTelefonos)
        llCorreos = findViewById(R.id.llCorreos)
        llDirecciones = findViewById(R.id.llDirecciones)
        val btnEditar = findViewById<Button>(R.id.btnEditar)
        val btnEliminar = findViewById<Button>(R.id.btnEliminar)

        // Recogemos el id que nos mandó la MainActivity (0 si no llega nada)
        val id = intent.getLongExtra("contacto_id", 0)

        // Si el contacto cambia (o se borra), este bloque se vuelve a ejecutar
        viewModel.obtener(id).observe(this) { cc ->
            if (cc == null) {
                finish()          // el contacto ya no existe (lo hemos borrado) -> cerramos la pantalla
                return@observe    // salimos de este bloque
            }
            mostrar(cc)

            btnEditar.setOnClickListener {
                val intent = Intent(this, EditarActivity::class.java)
                intent.putExtra("contacto_id", id)
                startActivity(intent)
            }

            btnEliminar.setOnClickListener { confirmarBorrado(cc) }
        }
    }

    // Rellena la pantalla con los datos del contacto
    private fun mostrar(cc: ContactoCompleto) {
        val c = cc.contacto
        tvNombre.text = "${c.nombre} ${c.apellidos}"
        tvEmpresa.text = if (c.empresa.isEmpty()) "" else "Empresa: ${c.empresa}"
        tvNotas.text = if (c.notas.isEmpty()) "" else "Notas: ${c.notas}"

        // removeAllViews() vacía el contenedor para no duplicar líneas si los datos se refrescan
        llTelefonos.removeAllViews()
        llCorreos.removeAllViews()
        llDirecciones.removeAllViews()

        // INTENTS IMPLÍCITOS
        // Un Intent implícito pide al sistema que abrea una app que sepa hacer lo que pide.

        for (t in cc.telefonos) {
            llTelefonos.addView(crearLinea("${t.etiqueta}: ${t.numero}") {
                // ACTION_DIAL abre el marcador con el número escrito sin hacer falta ningún permiso
                abrir(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${t.numero}")))
            })
        }

        for (e in cc.correos) {
            llCorreos.addView(crearLinea("${e.etiqueta}: ${e.email}") {
                // mailto: hace que se abra una app de correo
                abrir(Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:${e.email}")))
            })
        }

        for (d in cc.direcciones) {
            val texto = "${d.calle}, ${d.codigoPostal} ${d.ciudad}"
            llDirecciones.addView(crearLinea("${d.etiqueta}: $texto") {
                // "geo:0,0?q=" busca la dirección en la app de mapas
                // Uri.encode cambia espacios y símbolos raros
                abrir(Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=" + Uri.encode(texto))))
            })
        }
    }

    // Crea un TextView por código, porque no sabemos cuántos teléfonos o correos habrá
    // El segundo parámetro es una función, lo que hacer al pulsar la línea
    private fun crearLinea(texto: String, alPulsar: () -> Unit): TextView {
        val tv = TextView(this)
        tv.text = texto
        tv.textSize = 18f
        tv.setPadding(0, 16, 0, 16)
        tv.setOnClickListener { alPulsar() }
        return tv
    }

    // Lanza el intent, si el móvil o emulador no tiene app para eso, avisamos en vez de cerrar la app
    private fun abrir(intent: Intent) {
        try {
            startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, "No hay ninguna app para hacer esto", Toast.LENGTH_SHORT).show()
        }
    }

    // Diálogo de confirmación antes de borrar
    private fun confirmarBorrado(cc: ContactoCompleto) {
        AlertDialog.Builder(this)
            .setTitle("Eliminar contacto")
            .setMessage("¿Seguro que quieres eliminar a ${cc.contacto.nombre}? No se puede deshacer.")
            .setPositiveButton("Eliminar") { _, _ ->
                viewModel.eliminar(cc.contacto)
            }

            // null = no hace nada, solo cierra el diálogo
            .setNegativeButton("Cancelar", null)
            .show()
    }
}
