package com.nico.misgastos.util

import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

private val ES_AR: Locale = Locale.forLanguageTag("es-AR")
private val FORMATO_MES = DateTimeFormatter.ofPattern("MMMM yyyy", ES_AR)
private val FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy", ES_AR)

private val CON_MILES = Regex("""\d{1,3}(\.\d{3})+(,\d{1,2})?""")
private val CON_COMA = Regex("""\d+(,\d{1,2})?""")
private val CON_PUNTO = Regex("""\d+\.\d{1,2}""")
private const val MAX_DIGITOS_ENTEROS = 12

/**
 * Convierte lo que escribe el usuario a centavos. Acepta "1500", "1500,5", "1500.50" y "1.500,50".
 * Devuelve null si el texto no es un monto válido mayor a cero.
 */
fun parsearMonto(texto: String): Long? {
    val limpio = texto.trim()
    val normalizado = when {
        CON_MILES.matches(limpio) -> limpio.replace(".", "").replace(',', '.')
        CON_COMA.matches(limpio) -> limpio.replace(',', '.')
        CON_PUNTO.matches(limpio) -> limpio
        else -> return null
    }
    val enteros = normalizado.substringBefore('.')
    if (enteros.length > MAX_DIGITOS_ENTEROS) return null
    val decimales = normalizado.substringAfter('.', "").padEnd(2, '0')
    return (enteros.toLong() * 100 + decimales.toLong()).takeIf { it > 0 }
}

/** 150050 -> "$ 1.500,50" */
fun formatearMonto(centavos: Long): String {
    val enteros = (centavos / 100).toString()
        .reversed().chunked(3).joinToString(".").reversed()
    return "$ $enteros,${dosDigitos(centavos % 100)}"
}

/** 150050 -> "1500,50", para precargar el campo al editar. */
fun montoParaEditar(centavos: Long): String =
    "${centavos / 100},${dosDigitos(centavos % 100)}"

fun formatearMes(mes: YearMonth): String =
    mes.format(FORMATO_MES).replaceFirstChar { it.titlecase(ES_AR) }

fun formatearFecha(fecha: LocalDate): String = fecha.format(FORMATO_FECHA)

private fun dosDigitos(valor: Long): String = valor.toString().padStart(2, '0')
