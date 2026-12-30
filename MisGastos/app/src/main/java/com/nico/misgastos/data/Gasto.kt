package com.nico.misgastos.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

enum class Categoria(val etiqueta: String, val emoji: String) {
    COMIDA("Comida", "🍔"),
    TRANSPORTE("Transporte", "🚌"),
    CASA("Casa", "🏠"),
    SERVICIOS("Servicios", "💡"),
    SALUD("Salud", "💊"),
    OCIO("Ocio", "🎮"),
    OTROS("Otros", "📦"),
}

/**
 * El monto va en centavos (Long) para no perder precisión como pasaría con Double.
 * La fecha se guarda como "epoch day": días desde 1970-01-01.
 * Room guarda el enum por su nombre: si renombrás una categoría, hace falta una migración.
 */
@Entity(tableName = "gastos", indices = [Index(value = ["uid"], unique = true)])
data class Gasto(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val descripcion: String,
    val montoCentavos: Long,
    val categoria: Categoria,
    val fechaEpochDay: Long,

    // Datos para sincronizar
    /** Identifica al gasto en todos los dispositivos. El id es solo de este teléfono. */
    val uid: String = UUID.randomUUID().toString(),
    /** Momento de la última edición, en milisegundos. Si hay conflicto gana el más alto. */
    val actualizadoEn: Long = 0,
    /** Un gasto borrado se oculta pero no se elimina, para poder avisarle al servidor. */
    val borrado: Boolean = false,
    /** True si tiene cambios que el servidor todavía no confirmó. */
    val pendiente: Boolean = true,
)

/** Una sola fila, con el cursor de la última respuesta del servidor. */
@Entity(tableName = "sync_estado")
data class SyncEstado(
    @PrimaryKey val id: Int = 0,
    val cursor: Long,
)
