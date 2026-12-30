package com.nico.misgastos.sync

import android.util.Log
import androidx.room.withTransaction
import com.nico.misgastos.data.GastosDatabase
import com.nico.misgastos.data.SyncEstado
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.io.IOException

class Sincronizador(
    private val db: GastosDatabase,
    private val api: GastosApi,
    private val scope: CoroutineScope,
) {
    private val dao = db.gastoDao()
    private val turno = Mutex()
    private val _estado = MutableStateFlow(EstadoSync.SIN_INICIAR)
    val estado: StateFlow<EstadoSync> = _estado.asStateFlow()

    /** Vuelve enseguida: el trabajo corre en segundo plano, de a uno por vez. */
    fun pedir() {
        scope.launch {
            turno.withLock {
                _estado.value = EstadoSync.SINCRONIZANDO
                _estado.value = intentar()
            }
        }
    }

    private suspend fun intentar(): EstadoSync = try {
        intercambiar()
        EstadoSync.AL_DIA
    } catch (e: CancellationException) {
        throw e
    } catch (e: IOException) {
        EstadoSync.SIN_CONEXION
    } catch (e: Exception) {
        // Respuesta HTTP de error o con un formato inesperado: los datos locales quedan como estaban
        Log.w("Sincronizador", "Falló la sincronización", e)
        EstadoSync.ERROR
    }

    private suspend fun intercambiar() {
        val pedido = SyncPedido(
            desde = dao.cursor() ?: 0,
            cambios = dao.pendientes().map { it.aRemoto() },
        )
        val respuesta = api.sincronizar(pedido)

        // Los gastos y el cursor se guardan juntos: si algo falla, no se saltea ningún cambio.
        // El servidor devuelve también los gastos enviados, y al fusionarlos dejan de estar pendientes.
        db.withTransaction {
            respuesta.cambios.forEach { remoto ->
                fusionar(dao.buscarPorUid(remoto.uid), remoto)?.let { dao.guardar(it) }
            }
            dao.guardarCursor(SyncEstado(cursor = respuesta.cursor))
        }
    }
}
