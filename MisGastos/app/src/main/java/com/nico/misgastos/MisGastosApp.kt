package com.nico.misgastos

import android.app.Application
import androidx.room.Room
import com.nico.misgastos.data.GastosDatabase
import com.nico.misgastos.data.GastosRepository
import com.nico.misgastos.data.MIGRACION_1_2
import com.nico.misgastos.sync.GastosApi
import com.nico.misgastos.sync.Sincronizador
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.create

class MisGastosApp : Application() {

    // Vive tanto como la app, así una sincronización no se corta al cambiar de pantalla
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    // lazy: todo se crea una sola vez, la primera vez que se usa
    val repositorio: GastosRepository by lazy {
        val db = Room.databaseBuilder(this, GastosDatabase::class.java, "gastos.db")
            .addMigrations(MIGRACION_1_2)
            .build()
        GastosRepository(db, Sincronizador(db, crearApi(), scope))
    }

    private fun crearApi(): GastosApi {
        val json = Json { ignoreUnknownKeys = true }
        return Retrofit.Builder()
            .baseUrl(BuildConfig.API_URL)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create()
    }
}
