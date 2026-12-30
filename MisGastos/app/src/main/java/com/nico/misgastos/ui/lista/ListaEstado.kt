package com.nico.misgastos.ui.lista

import com.nico.misgastos.data.Categoria
import com.nico.misgastos.data.Gasto
import java.time.YearMonth

data class ListaEstado(
    val mes: YearMonth,
    val filtro: Categoria? = null,
    val gastos: List<Gasto> = emptyList(),
    val totalCentavos: Long = 0,
    val cargando: Boolean = true,
)

/** Función pura (sin Android), así se puede testear sola. */
fun armarEstado(mes: YearMonth, filtro: Categoria?, gastosDelMes: List<Gasto>): ListaEstado {
    val visibles = gastosDelMes.filter { filtro == null || it.categoria == filtro }
    return ListaEstado(
        mes = mes,
        filtro = filtro,
        gastos = visibles,
        totalCentavos = visibles.sumOf { it.montoCentavos },
        cargando = false,
    )
}
