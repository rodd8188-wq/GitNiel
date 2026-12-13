package com.example.agenda

import androidx.room3.Embedded
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey
import androidx.room3.Relation

// ============================================================
// TABLA PRINCIPAL: contactos
// Cada @Entity es una tabla. Cada propiedad (val) es una columna.
// ============================================================
@Entity(tableName = "contactos")
data class Contacto(
    // autoGenerate = true -> Room pone el id solo (1, 2, 3...). Por eso lo iniciamos a 0.
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nombre: String,
    val apellidos: String,
    val empresa: String = "",   // opcional: si no se rellena queda vacío
    val notas: String = ""      // opcional
)

// ============================================================
// TABLAS DEPENDIENTES (relación 1:N -> un contacto, muchos teléfonos)
// La columna "contactoId" apunta al "id" del contacto (clave foránea).
// ============================================================
@Entity(
    tableName = "telefonos",
    foreignKeys = [
        ForeignKey(
            entity = Contacto::class,        // tabla "padre"
            parentColumns = ["id"],          // columna del padre
            childColumns = ["contactoId"],   // columna de ESTA tabla que la referencia
            onDelete = ForeignKey.CASCADE,   // si borro el contacto, se borran sus teléfonos
            onUpdate = ForeignKey.CASCADE
        )
    ],
    // El índice hace que las búsquedas por contactoId sean rápidas (Room lo recomienda)
    indices = [Index("contactoId")]
)
data class Telefono(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val contactoId: Long,
    val numero: String,
    val etiqueta: String   // Móvil, Trabajo, Casa...
)

@Entity(
    tableName = "correos",
    foreignKeys = [
        ForeignKey(
            entity = Contacto::class,
            parentColumns = ["id"],
            childColumns = ["contactoId"],
            onDelete = ForeignKey.CASCADE,
            onUpdate = ForeignKey.CASCADE
        )
    ],
    indices = [Index("contactoId")]
)
data class Correo(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val contactoId: Long,
    val email: String,
    val etiqueta: String
)

@Entity(
    tableName = "direcciones",
    foreignKeys = [
        ForeignKey(
            entity = Contacto::class,
            parentColumns = ["id"],
            childColumns = ["contactoId"],
            onDelete = ForeignKey.CASCADE,
            onUpdate = ForeignKey.CASCADE
        )
    ],
    indices = [Index("contactoId")]
)
data class Direccion(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val contactoId: Long,
    val calle: String,
    val ciudad: String,
    val codigoPostal: String,
    val etiqueta: String
)

// ============================================================
// CLASE PARA LEER UN CONTACTO CON TODO LO SUYO
// Esto NO es una tabla. Es una clase que Room rellena haciendo
// los "joins" por nosotros gracias a @Embedded y @Relation.
// ============================================================
data class ContactoCompleto(
    @Embedded val contacto: Contacto,   // @Embedded = "mete aquí las columnas del contacto"

    // @Relation = "busca en la tabla telefonos las filas cuyo contactoId == id del contacto"
    @Relation(parentColumn = "id", entityColumn = "contactoId")
    val telefonos: List<Telefono>,

    @Relation(parentColumn = "id", entityColumn = "contactoId")
    val correos: List<Correo>,

    @Relation(parentColumn = "id", entityColumn = "contactoId")
    val direcciones: List<Direccion>
)
