package com.nico.misgastos.ui.editar

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nico.misgastos.data.Categoria
import com.nico.misgastos.data.GastosRepository
import com.nico.misgastos.util.montoParaEditar
import com.nico.misgastos.util.parsearMonto
import kotlinx.coroutines.launch
import java.time.LocalDate

private const val MAX_DESCRIPCION = 200

data class EditarEstado(
    val esNuevo: Boolean,
    val descripcion: String = "",
    val monto: String = "",
    val categoria: Categoria = Categoria.COMIDA,
    val fecha: LocalDate = LocalDate.now(),
    val errorDescripcion: Boolean = false,
    val errorMonto: Boolean = false,
    /** True mientras se lee o escribe en la base: evita guardar dos veces. */
    val ocupado: Boolean = false,
    /** True cuando ya se guardó o borró y hay que volver a la lista. */
    val terminado: Boolean = false,
)

class EditarViewModel(
    private val repository: GastosRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    // 0 significa gasto nuevo
    private val id: Long = savedStateHandle["id"] ?: 0L

    // Para formularios conviene el estado de Compose: con un Flow el cursor puede saltar.
    var estado by mutableStateOf(EditarEstado(esNuevo = id == 0L, ocupado = id != 0L))
        private set

    init {
        if (id != 0L) cargar()
    }

    private fun cargar() {
        viewModelScope.launch {
            val gasto = repository.buscar(id)
            estado = if (gasto == null) {
                estado.copy(terminado = true)
            } else {
                estado.copy(
                    descripcion = gasto.descripcion,
                    monto = montoParaEditar(gasto.montoCentavos),
                    categoria = gasto.categoria,
                    fecha = LocalDate.ofEpochDay(gasto.fechaEpochDay),
                    ocupado = false,
                )
            }
        }
    }

    fun cambiarDescripcion(valor: String) {
        estado = estado.copy(descripcion = valor.take(MAX_DESCRIPCION), errorDescripcion = false)
    }

    fun cambiarMonto(valor: String) {
        estado = estado.copy(monto = valor, errorMonto = false)
    }

    fun cambiarCategoria(valor: Categoria) {
        estado = estado.copy(categoria = valor)
    }

    fun cambiarFecha(valor: LocalDate) {
        estado = estado.copy(fecha = valor)
    }

    fun guardar() {
        if (estado.ocupado) return
        val descripcion = estado.descripcion.trim()
        val centavos = parsearMonto(estado.monto)
        if (descripcion.isEmpty() || centavos == null) {
            estado = estado.copy(
                errorDescripcion = descripcion.isEmpty(),
                errorMonto = centavos == null,
            )
            return
        }

        estado = estado.copy(ocupado = true)
        viewModelScope.launch {
            repository.guardar(
                id = id,
                descripcion = descripcion,
                montoCentavos = centavos,
                categoria = estado.categoria,
                fecha = estado.fecha,
            )
            estado = estado.copy(terminado = true)
        }
    }

    fun borrar() {
        if (estado.ocupado || id == 0L) return
        estado = estado.copy(ocupado = true)
        viewModelScope.launch {
            repository.borrar(id)
            estado = estado.copy(terminado = true)
        }
    }
}
