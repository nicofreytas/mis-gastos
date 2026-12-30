package com.nico.misgastos.sync

import kotlinx.serialization.Serializable
import retrofit2.http.Body
import retrofit2.http.POST

@Serializable
data class GastoRemoto(
    val uid: String,
    val descripcion: String,
    val montoCentavos: Long,
    val categoria: String,
    /** Formato ISO: 2026-12-15 */
    val fecha: String,
    val actualizadoEn: Long,
    val borrado: Boolean,
)

@Serializable
data class SyncPedido(val desde: Long, val cambios: List<GastoRemoto>)

@Serializable
data class SyncRespuesta(val cursor: Long, val cambios: List<GastoRemoto>)

interface GastosApi {
    @POST("api/sync")
    suspend fun sincronizar(@Body pedido: SyncPedido): SyncRespuesta
}
