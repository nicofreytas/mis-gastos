package com.nico.misgastos.data

import androidx.room.withTransaction
import com.nico.misgastos.sync.Sincronizador
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.time.YearMonth

/**
 * Única puerta de entrada a los datos. Las pantallas siempre leen y escriben en Room;
 * la sincronización con el servidor corre aparte, así la app funciona sin conexión.
 */
class GastosRepository(
    private val db: GastosDatabase,
    private val sincronizador: Sincronizador,
) {
    private val dao = db.gastoDao()

    val estadoSync = sincronizador.estado
    val pendientes: Flow<Int> = dao.contarPendientes()

    fun observarMes(mes: YearMonth): Flow<List<Gasto>> =
        dao.observarEntre(
            desde = mes.atDay(1).toEpochDay(),
            hasta = mes.atEndOfMonth().toEpochDay(),
        )

    suspend fun buscar(id: Long): Gasto? = dao.buscar(id)

    /** Con id 0 crea un gasto nuevo. */
    suspend fun guardar(
        id: Long,
        descripcion: String,
        montoCentavos: Long,
        categoria: Categoria,
        fecha: LocalDate,
    ) {
        db.withTransaction {
            val previo = dao.buscar(id)
            val gasto = previo?.copy(
                descripcion = descripcion,
                montoCentavos = montoCentavos,
                categoria = categoria,
                fechaEpochDay = fecha.toEpochDay(),
            ) ?: Gasto(
                descripcion = descripcion,
                montoCentavos = montoCentavos,
                categoria = categoria,
                fechaEpochDay = fecha.toEpochDay(),
            )
            dao.guardar(gasto.marcarCambio())
        }
        sincronizador.pedir()
    }

    suspend fun borrar(id: Long) {
        db.withTransaction {
            dao.buscar(id)?.let { dao.guardar(it.copy(borrado = true).marcarCambio()) }
        }
        sincronizador.pedir()
    }

    fun sincronizar() = sincronizador.pedir()

    // Siempre avanza respecto de la versión anterior, aunque el reloj del teléfono esté atrasado.
    private fun Gasto.marcarCambio() = copy(
        actualizadoEn = maxOf(System.currentTimeMillis(), actualizadoEn + 1),
        pendiente = true,
    )
}
