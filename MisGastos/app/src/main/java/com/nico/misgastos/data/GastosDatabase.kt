package com.nico.misgastos.data

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [Gasto::class, SyncEstado::class], version = 2, exportSchema = false)
abstract class GastosDatabase : RoomDatabase() {
    abstract fun gastoDao(): GastoDao
}

/** Agrega los datos de sincronización sin perder los gastos cargados con la versión 1. */
val MIGRACION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE gastos ADD COLUMN uid TEXT NOT NULL DEFAULT ''")
        db.execSQL("ALTER TABLE gastos ADD COLUMN actualizadoEn INTEGER NOT NULL DEFAULT 1")
        db.execSQL("ALTER TABLE gastos ADD COLUMN borrado INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE gastos ADD COLUMN pendiente INTEGER NOT NULL DEFAULT 1")
        // Un UUID al azar para cada gasto existente
        db.execSQL(
            """
            UPDATE gastos SET uid = lower(
                hex(randomblob(4)) || '-' || hex(randomblob(2)) || '-4' ||
                substr(hex(randomblob(2)), 2) || '-a' || substr(hex(randomblob(2)), 2) ||
                '-' || hex(randomblob(6))
            )
            """.trimIndent()
        )
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_gastos_uid` ON `gastos` (`uid`)")
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `sync_estado` " +
                "(`id` INTEGER NOT NULL, `cursor` INTEGER NOT NULL, PRIMARY KEY(`id`))"
        )
    }
}
