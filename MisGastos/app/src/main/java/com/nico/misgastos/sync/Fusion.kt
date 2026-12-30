package com.nico.misgastos.sync

import com.nico.misgastos.data.Categoria
import com.nico.misgastos.data.Gasto
import java.time.LocalDate

fun Gasto.aRemoto() = GastoRemoto(
    uid = uid,
    descripcion = descripcion,
    montoCentavos = montoCentavos,
    categoria = categoria.name,
    fecha = LocalDate.ofEpochDay(fechaEpochDay).toString(),
    actualizadoEn = actualizadoEn,
    borrado = borrado,
)

/**
 * Decide qué guardar cuando llega un gasto del servidor. Devuelve null si hay que conservar el local,
 * que es el caso de un gasto editado de nuevo mientras se sincronizaba: queda pendiente para la próxima.
 */
fun fusionar(local: Gasto?, remoto: GastoRemoto): Gasto? {
    if (local != null && local.pendiente && local.actualizadoEn > remoto.actualizadoEn) return null
    return Gasto(
        id = local?.id ?: 0,
        descripcion = remoto.descripcion,
        montoCentavos = remoto.montoCentavos,
        // Si otra versión de la app sumó una categoría que esta no conoce, va a Otros
        categoria = Categoria.entries.find { it.name == remoto.categoria } ?: Categoria.OTROS,
        fechaEpochDay = LocalDate.parse(remoto.fecha).toEpochDay(),
        uid = remoto.uid,
        actualizadoEn = remoto.actualizadoEn,
        borrado = remoto.borrado,
        pendiente = false,
    )
}

enum class EstadoSync { SIN_INICIAR, SINCRONIZANDO, AL_DIA, SIN_CONEXION, ERROR }

fun mensajeSync(estado: EstadoSync, pendientes: Int): String {
    val sinSubir = when (pendientes) {
        0 -> ""
        1 -> " · 1 cambio sin subir"
        else -> " · $pendientes cambios sin subir"
    }
    return when (estado) {
        EstadoSync.SIN_INICIAR, EstadoSync.SINCRONIZANDO -> "Sincronizando…"
        EstadoSync.AL_DIA -> if (pendientes == 0) "Todo sincronizado" else "Sincronizando…"
        EstadoSync.SIN_CONEXION -> "Sin conexión con el servidor$sinSubir"
        EstadoSync.ERROR -> "El servidor respondió con un error$sinSubir"
    }
}
