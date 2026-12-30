package com.nico.misgastos.ui.lista

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nico.misgastos.data.Categoria
import com.nico.misgastos.data.GastosRepository
import com.nico.misgastos.sync.EstadoSync
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import java.time.YearMonth

@OptIn(ExperimentalCoroutinesApi::class)
class ListaViewModel(private val repository: GastosRepository) : ViewModel() {

    private val mes = MutableStateFlow(YearMonth.now())
    private val filtro = MutableStateFlow<Categoria?>(null)

    // Al cambiar de mes, flatMapLatest cancela la consulta anterior y arranca la nueva.
    private val gastosPorMes = mes.flatMapLatest { m ->
        repository.observarMes(m).map { gastos -> m to gastos }
    }

    val estado: StateFlow<ListaEstado> =
        combine(gastosPorMes, filtro) { (m, gastos), f -> armarEstado(m, f, gastos) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = ListaEstado(mes = mes.value),
            )

    val estadoSync: StateFlow<EstadoSync> = repository.estadoSync

    val pendientes: StateFlow<Int> =
        repository.pendientes.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    init {
        sincronizar()
    }

    fun sincronizar() = repository.sincronizar()

    fun mesAnterior() = mes.update { it.minusMonths(1) }

    fun mesSiguiente() = mes.update { it.plusMonths(1) }

    fun filtrarPor(categoria: Categoria?) {
        filtro.value = categoria
    }
}
