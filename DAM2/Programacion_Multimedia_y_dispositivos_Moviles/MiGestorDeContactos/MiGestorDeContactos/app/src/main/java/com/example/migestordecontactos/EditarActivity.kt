package com.example.migestordecontactos

import android.os.Bundle
import android.text.InputType
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity

// Formulario para CREAR un contacto nuevo o EDITAR uno existente.
// Si recibe "contacto_id" distinto de 0, editar. Si no, crear.
class EditarActivity : AppCompatActivity() {

    private val viewModel: ContactoViewModel by viewModels()

    private lateinit var etNombre: EditText
    private lateinit var etApellidos: EditText
    private lateinit var etEmpresa: EditText
    private lateinit var etNotas: EditText
    private lateinit var llTelefonos: LinearLayout
    private lateinit var llCorreos: LinearLayout
    private lateinit var llDirecciones: LinearLayout

    private var contactoId = 0L
    private var datosCargados = false   // para rellenar el formulario solo la primera vez

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_editar)

        etNombre = findViewById(R.id.etNombre)
        etApellidos = findViewById(R.id.etApellidos)
        etEmpresa = findViewById(R.id.etEmpresa)
        etNotas = findViewById(R.id.etNotas)
        llTelefonos = findViewById(R.id.llTelefonos)
        llCorreos = findViewById(R.id.llCorreos)
        llDirecciones = findViewById(R.id.llDirecciones)

        contactoId = intent.getLongExtra("contacto_id", 0)

        if (contactoId != 0L) {
            title = "Editar contacto"
            viewModel.obtener(contactoId).observe(this) { cc ->
                // Si ya rellenamos el formulario no lo volvemos a hacer (borraría lo que el usuario escribe)
                if (cc == null || datosCargados) return@observe
                datosCargados = true
                rellenarFormulario(cc)
            }
        } else {
            title = "Nuevo contacto"
        }

        // Cada botón "+" añade una fila nueva vacía al contenedor correspondiente
        findViewById<Button>(R.id.btnAddTelefono).setOnClickListener {
            agregarFilaSimple(llTelefonos, "", "Móvil", "Número", InputType.TYPE_CLASS_PHONE)
        }
        findViewById<Button>(R.id.btnAddCorreo).setOnClickListener {
            agregarFilaSimple(
                llCorreos, "", "Personal", "Correo",
                InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
            )
        }
        findViewById<Button>(R.id.btnAddDireccion).setOnClickListener {
            agregarFilaDireccion("", "", "", "Casa")
        }

        findViewById<Button>(R.id.btnGuardar).setOnClickListener { guardar() }
    }

    // Pone en el formulario los datos del contacto que estamos editando
    private fun rellenarFormulario(cc: ContactoCompleto) {
        etNombre.setText(cc.contacto.nombre)
        etApellidos.setText(cc.contacto.apellidos)
        etEmpresa.setText(cc.contacto.empresa)
        etNotas.setText(cc.contacto.notas)

        for (t in cc.telefonos) {
            agregarFilaSimple(llTelefonos, t.numero, t.etiqueta, "Número", InputType.TYPE_CLASS_PHONE)
        }
        for (e in cc.correos) {
            agregarFilaSimple(
                llCorreos, e.email, e.etiqueta, "Correo",
                InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
            )
        }
        for (d in cc.direcciones) {
            agregarFilaDireccion(d.calle, d.ciudad, d.codigoPostal, d.etiqueta)
        }
    }

    // Añade una fila (etiqueta + valor + botón quitar). Sirve para teléfonos y correos.
    private fun agregarFilaSimple(
        contenedor: LinearLayout, valor: String, etiqueta: String, pista: String, tipoTeclado: Int
    ) {
        // inflate = convierte el XML fila_simple en una vista real que podemos añadir
        val fila = layoutInflater.inflate(R.layout.fila_simple, contenedor, false)
        val etEtiqueta = fila.findViewById<EditText>(R.id.etEtiqueta)
        val etValor = fila.findViewById<EditText>(R.id.etValor)

        etValor.hint = pista
        etValor.inputType = tipoTeclado      // teclado numérico para teléfonos, con @ para correos...
        etEtiqueta.setText(etiqueta)
        etValor.setText(valor)

        fila.findViewById<Button>(R.id.btnQuitar).setOnClickListener {
            contenedor.removeView(fila)      // quita la fila del formulario
        }
        contenedor.addView(fila)
    }

    private fun agregarFilaDireccion(calle: String, ciudad: String, cp: String, etiqueta: String) {
        val fila = layoutInflater.inflate(R.layout.fila_direccion, llDirecciones, false)
        fila.findViewById<EditText>(R.id.etEtiqueta).setText(etiqueta)
        fila.findViewById<EditText>(R.id.etCalle).setText(calle)
        fila.findViewById<EditText>(R.id.etCiudad).setText(ciudad)
        fila.findViewById<EditText>(R.id.etCp).setText(cp)
        fila.findViewById<Button>(R.id.btnQuitar).setOnClickListener {
            llDirecciones.removeView(fila)
        }
        llDirecciones.addView(fila)
    }

    // Lee todo el formulario, crea los objetos y se los pasa al ViewModel
    private fun guardar() {
        val nombre = etNombre.text.toString().trim()
        if (nombre.isEmpty()) {
            etNombre.error = "El nombre es obligatorio"   // muestra el aviso en rojo en el campo
            return                                         // salimos sin guardar
        }

        val contacto = Contacto(
            id = contactoId,
            nombre = nombre,
            apellidos = etApellidos.text.toString().trim(),
            empresa = etEmpresa.text.toString().trim(),
            notas = etNotas.text.toString().trim()
        )

        // Recorremos las filas del contenedor una a una
        // (contactoId = 0 es provisional: el repositorio pone el bueno)
        val telefonos = ArrayList<Telefono>()
        for (i in 0 until llTelefonos.childCount) {
            val fila = llTelefonos.getChildAt(i)
            val numero = fila.findViewById<EditText>(R.id.etValor).text.toString().trim()
            val etiqueta = fila.findViewById<EditText>(R.id.etEtiqueta).text.toString().trim()
            if (numero.isNotEmpty()) telefonos.add(Telefono(contactoId = 0, numero = numero, etiqueta = etiqueta))
        }

        val correos = ArrayList<Correo>()
        for (i in 0 until llCorreos.childCount) {
            val fila = llCorreos.getChildAt(i)
            val email = fila.findViewById<EditText>(R.id.etValor).text.toString().trim()
            val etiqueta = fila.findViewById<EditText>(R.id.etEtiqueta).text.toString().trim()
            if (email.isNotEmpty()) correos.add(Correo(contactoId = 0, email = email, etiqueta = etiqueta))
        }

        val direcciones = ArrayList<Direccion>()
        for (i in 0 until llDirecciones.childCount) {
            val fila = llDirecciones.getChildAt(i)
            val calle = fila.findViewById<EditText>(R.id.etCalle).text.toString().trim()
            val ciudad = fila.findViewById<EditText>(R.id.etCiudad).text.toString().trim()
            val cp = fila.findViewById<EditText>(R.id.etCp).text.toString().trim()
            val etiqueta = fila.findViewById<EditText>(R.id.etEtiqueta).text.toString().trim()
            if (calle.isNotEmpty()) {
                direcciones.add(Direccion(contactoId = 0, calle = calle, ciudad = ciudad, codigoPostal = cp, etiqueta = etiqueta))
            }
        }

        viewModel.guardar(contacto, telefonos, correos, direcciones)
        finish()   // cerramos el formulario y volvemos a la pantalla anterior
    }
}