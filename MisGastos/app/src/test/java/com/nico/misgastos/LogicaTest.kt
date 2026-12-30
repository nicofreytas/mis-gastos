package com.nico.misgastos

import com.nico.misgastos.data.Categoria
import com.nico.misgastos.data.Gasto
import com.nico.misgastos.ui.lista.armarEstado
import com.nico.misgastos.util.formatearFecha
import com.nico.misgastos.util.formatearMes
import com.nico.misgastos.util.formatearMonto
import com.nico.misgastos.util.montoParaEditar
import com.nico.misgastos.util.parsearMonto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class LogicaTest {

    @Test
    fun `parsea los formatos de monto habituales`() {
        assertEquals(150000L, parsearMonto("1500"))
        assertEquals(150050L, parsearMonto("1500,5"))
        assertEquals(150050L, parsearMonto("1500.50"))
        assertEquals(150050L, parsearMonto(" 1.500,50 "))
        assertEquals(150000L, parsearMonto("1.500"))
        assertEquals(123456789L, parsearMonto("1.234.567,89"))
        assertEquals(5L, parsearMonto("0,05"))
    }

    @Test
    fun `rechaza montos invalidos`() {
        listOf("", "0", "0,00", "abc", "-10", "1,2,3", "1.50.0", "10,999", "1".repeat(30))
            .forEach { assertNull("Debería rechazar '$it'", parsearMonto(it)) }
    }

    @Test
    fun `formatea montos y fechas`() {
        assertEquals("$ 0,00", formatearMonto(0))
        assertEquals("$ 999,05", formatearMonto(99905))
        assertEquals("$ 1.234.567,89", formatearMonto(123456789))
        assertEquals("Diciembre 2026", formatearMes(YearMonth.of(2026, 12)))
        assertEquals("05/01/2027", formatearFecha(LocalDate.of(2027, 1, 5)))
    }

    @Test
    fun `el monto precargado al editar conserva el valor`() {
        listOf(1L, 99L, 100L, 150050L, 123456789L).forEach {
            assertEquals(it, parsearMonto(montoParaEditar(it)))
        }
    }

    @Test
    fun `filtra por categoria y suma el total`() {
        val mes = YearMonth.of(2026, 12)
        val gastos = listOf(
            gasto(1, 1000, Categoria.COMIDA),
            gasto(2, 2500, Categoria.CASA),
            gasto(3, 500, Categoria.COMIDA),
        )

        assertEquals(4000L, armarEstado(mes, null, gastos).totalCentavos)

        val filtrado = armarEstado(mes, Categoria.COMIDA, gastos)
        assertEquals(listOf(1L, 3L), filtrado.gastos.map { it.id })
        assertEquals(1500L, filtrado.totalCentavos)
    }

    private fun gasto(id: Long, centavos: Long, categoria: Categoria) = Gasto(
        id = id,
        descripcion = "Gasto $id",
        montoCentavos = centavos,
        categoria = categoria,
        fechaEpochDay = LocalDate.of(2026, 12, 1).toEpochDay(),
    )
}
