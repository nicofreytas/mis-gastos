package com.nico.misgastos

import com.nico.misgastos.data.Categoria
import com.nico.misgastos.data.Gasto
import com.nico.misgastos.sync.EstadoSync
import com.nico.misgastos.sync.aRemoto
import com.nico.misgastos.sync.fusionar
import com.nico.misgastos.sync.mensajeSync
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class SyncTest {

    private val local = Gasto(
        id = 7,
        descripcion = "Pan",
        montoCentavos = 150050,
        categoria = Categoria.COMIDA,
        fechaEpochDay = LocalDate.of(2026, 12, 15).toEpochDay(),
        actualizadoEn = 10,
    )

    @Test
    fun `la confirmacion del servidor deja el gasto sin pendientes`() {
        assertEquals("2026-12-15", local.aRemoto().fecha)
        assertEquals(local.copy(pendiente = false), fusionar(local, local.aRemoto()))
    }

    @Test
    fun `un gasto de otro dispositivo se crea con id nuevo`() {
        assertEquals(local.copy(id = 0, pendiente = false), fusionar(null, local.aRemoto()))
    }

    @Test
    fun `conserva una edicion local mas nueva`() {
        assertNull(fusionar(local.copy(actualizadoEn = 11), local.aRemoto()))
    }

    @Test
    fun `aplica una edicion o un borrado remoto mas nuevo`() {
        val remoto = local.aRemoto().copy(actualizadoEn = 20, borrado = true)
        assertEquals(
            local.copy(actualizadoEn = 20, borrado = true, pendiente = false),
            fusionar(local, remoto),
        )
    }

    @Test
    fun `una categoria desconocida va a Otros`() {
        val remoto = local.aRemoto().copy(categoria = "MASCOTAS")
        assertEquals(Categoria.OTROS, fusionar(null, remoto)?.categoria)
    }

    @Test
    fun `avisa cuantos cambios faltan subir`() {
        assertEquals("Todo sincronizado", mensajeSync(EstadoSync.AL_DIA, 0))
        assertEquals("Sin conexión con el servidor · 1 cambio sin subir", mensajeSync(EstadoSync.SIN_CONEXION, 1))
    }
}
