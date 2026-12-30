package com.nico.misgastos.ui.editar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.nico.misgastos.data.Categoria
import com.nico.misgastos.util.formatearFecha
import java.time.LocalDate

private const val MILIS_POR_DIA = 86_400_000L

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun EditarScreen(viewModel: EditarViewModel, onVolver: () -> Unit) {
    val estado = viewModel.estado
    var mostrarCalendario by rememberSaveable { mutableStateOf(false) }
    var confirmarBorrado by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(estado.terminado) {
        if (estado.terminado) onVolver()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (estado.esNuevo) "Nuevo gasto" else "Editar gasto") },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    if (!estado.esNuevo) {
                        IconButton(
                            onClick = { confirmarBorrado = true },
                            enabled = !estado.ocupado,
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = "Borrar gasto")
                        }
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .consumeWindowInsets(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            OutlinedTextField(
                value = estado.monto,
                onValueChange = viewModel::cambiarMonto,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Monto") },
                prefix = { Text("$ ") },
                singleLine = true,
                isError = estado.errorMonto,
                supportingText = if (estado.errorMonto) {
                    { Text("Ingresá un monto válido, por ejemplo 1500,50") }
                } else {
                    null
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            )

            OutlinedTextField(
                value = estado.descripcion,
                onValueChange = viewModel::cambiarDescripcion,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Descripción") },
                singleLine = true,
                isError = estado.errorDescripcion,
                supportingText = if (estado.errorDescripcion) {
                    { Text("Escribí una descripción") }
                } else {
                    null
                },
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                ),
            )

            Text("Categoría", style = MaterialTheme.typography.titleSmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Categoria.entries.forEach { categoria ->
                    FilterChip(
                        selected = estado.categoria == categoria,
                        onClick = { viewModel.cambiarCategoria(categoria) },
                        label = { Text("${categoria.emoji} ${categoria.etiqueta}") },
                    )
                }
            }

            OutlinedButton(
                onClick = { mostrarCalendario = true },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Default.DateRange, contentDescription = null)
                Text(
                    text = "Fecha: ${formatearFecha(estado.fecha)}",
                    modifier = Modifier.padding(start = 8.dp),
                )
            }

            Button(
                onClick = viewModel::guardar,
                enabled = !estado.ocupado,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Guardar")
            }
        }
    }

    if (mostrarCalendario) {
        SelectorFecha(
            fecha = estado.fecha,
            onElegir = {
                viewModel.cambiarFecha(it)
                mostrarCalendario = false
            },
            onCerrar = { mostrarCalendario = false },
        )
    }

    if (confirmarBorrado) {
        AlertDialog(
            onDismissRequest = { confirmarBorrado = false },
            title = { Text("¿Borrar este gasto?") },
            text = { Text("No se puede deshacer.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmarBorrado = false
                        viewModel.borrar()
                    },
                ) { Text("Borrar") }
            },
            dismissButton = {
                TextButton(onClick = { confirmarBorrado = false }) { Text("Cancelar") }
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SelectorFecha(
    fecha: LocalDate,
    onElegir: (LocalDate) -> Unit,
    onCerrar: () -> Unit,
) {
    // El DatePicker trabaja en milisegundos UTC, por eso alcanza con convertir desde epoch day.
    val pickerState = rememberDatePickerState(
        initialSelectedDateMillis = fecha.toEpochDay() * MILIS_POR_DIA,
    )
    DatePickerDialog(
        onDismissRequest = onCerrar,
        confirmButton = {
            TextButton(
                onClick = {
                    val milis = pickerState.selectedDateMillis
                    if (milis == null) {
                        onCerrar()
                    } else {
                        onElegir(LocalDate.ofEpochDay(Math.floorDiv(milis, MILIS_POR_DIA)))
                    }
                },
            ) { Text("Aceptar") }
        },
        dismissButton = {
            TextButton(onClick = onCerrar) { Text("Cancelar") }
        },
    ) {
        DatePicker(state = pickerState)
    }
}
