package com.nico.misgastos.data

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface GastoDao {

    // Al devolver Flow, Room vuelve a emitir la lista cada vez que cambia la tabla.
    @Query(
        """
        SELECT * FROM gastos
        WHERE borrado = 0 AND fechaEpochDay BETWEEN :desde AND :hasta
        ORDER BY fechaEpochDay DESC, id DESC
        """
    )
    fun observarEntre(desde: Long, hasta: Long): Flow<List<Gasto>>

    @Query("SELECT * FROM gastos WHERE id = :id AND borrado = 0")
    suspend fun buscar(id: Long): Gasto?

    // Inserta si el id es 0 y actualiza si ya existe.
    @Upsert
    suspend fun guardar(gasto: Gasto)

    @Query("SELECT * FROM gastos WHERE uid = :uid")
    suspend fun buscarPorUid(uid: String): Gasto?

    @Query("SELECT * FROM gastos WHERE pendiente = 1")
    suspend fun pendientes(): List<Gasto>

    @Query("SELECT COUNT(*) FROM gastos WHERE pendiente = 1")
    fun contarPendientes(): Flow<Int>

    @Query("SELECT `cursor` FROM sync_estado WHERE id = 0")
    suspend fun cursor(): Long?

    @Upsert
    suspend fun guardarCursor(estado: SyncEstado)
}
