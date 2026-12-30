package com.nico.misgastos.ui.lista

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nico.misgastos.data.Categoria
import com.nico.misgastos.data.Gasto
import com.nico.misgastos.sync.EstadoSync
import com.nico.misgastos.sync.mensajeSync
import com.nico.misgastos.util.formatearFecha
import com.nico.misgastos.util.formatearMes
import com.nico.misgastos.util.formatearMonto
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListaScreen(
    viewModel: ListaViewModel,
    onNuevo: () -> Unit,
    onEditar: (Long) -> Unit,
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    val estadoSync by viewModel.estadoSync.collectAsStateWithLifecycle()
    val pendientes by viewModel.pendientes.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Mis Gastos")
                        Text(
                            text = mensajeSync(estadoSync, pendientes),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                actions = {
                    BotonSincronizar(
                        sincronizando = estadoSync == EstadoSync.SINCRONIZANDO,
                        onClick = viewModel::sincronizar,
                    )
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onNuevo) {
                Icon(Icons.Default.Add, contentDescription = "Agregar gasto")
            }
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            Resumen(
                estado = estado,
                onMesAnterior = viewModel::mesAnterior,
                onMesSiguiente = viewModel::mesSiguiente,
            )
            Filtros(seleccionada = estado.filtro, onSeleccionar = viewModel::filtrarPor)

            when {
                estado.cargando -> Unit
                estado.gastos.isEmpty() -> ListaVacia(hayFiltro = estado.filtro != null)
                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    // Espacio final para que el botón no tape el último gasto
                    contentPadding = PaddingValues(bottom = 88.dp),
                ) {
                    items(estado.gastos, key = { it.id }) { gasto ->
                        FilaGasto(gasto = gasto, onClick = { onEditar(gasto.id) })
                        HorizontalDivider()
                    }
                }
            }
        }
    }
}

@Composable
private fun BotonSincronizar(sincronizando: Boolean, onClick: () -> Unit) {
    IconButton(onClick = onClick, enabled = !sincronizando) {
        if (sincronizando) {
            CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
        } else {
            Icon(Icons.Default.Refresh, contentDescription = "Sincronizar")
        }
    }
}

@Composable
private fun Resumen(
    estado: ListaEstado,
    onMesAnterior: () -> Unit,
    onMesSiguiente: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
        ),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onMesAnterior) {
                Icon(
                    Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = "Mes anterior",
                )
            }
            Text(
                text = formatearMes(estado.mes),
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.titleMedium,
            )
            IconButton(onClick = onMesSiguiente) {
                Icon(
                    Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Mes siguiente",
                )
            }
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = estado.filtro?.let { "Total en ${it.etiqueta}" } ?: "Total del mes",
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                text = formatearMonto(estado.totalCentavos),
                style = MaterialTheme.typography.headlineMedium,
            )
        }
    }
}

@Composable
private fun Filtros(seleccionada: Categoria?, onSeleccionar: (Categoria?) -> Unit) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item {
            FilterChip(
                selected = seleccionada == null,
                onClick = { onSeleccionar(null) },
                label = { Text("Todas") },
            )
        }
        items(Categoria.entries) { categoria ->
            FilterChip(
                selected = seleccionada == categoria,
                onClick = { onSeleccionar(categoria) },
                label = { Text("${categoria.emoji} ${categoria.etiqueta}") },
            )
        }
    }
}

@Composable
private fun FilaGasto(gasto: Gasto, onClick: () -> Unit) {
    ListItem(
        modifier = Modifier.clickable(onClick = onClick),
        leadingContent = {
            Text(gasto.categoria.emoji, style = MaterialTheme.typography.headlineSmall)
        },
        headlineContent = {
            Text(gasto.descripcion, maxLines = 1, overflow = TextOverflow.Ellipsis)
        },
        supportingContent = {
            val fecha = formatearFecha(LocalDate.ofEpochDay(gasto.fechaEpochDay))
            Text("${gasto.categoria.etiqueta} · $fecha")
        },
        trailingContent = {
            Text(
                formatearMonto(gasto.montoCentavos),
                style = MaterialTheme.typography.titleMedium,
            )
        },
    )
}

@Composable
private fun ListaVacia(hayFiltro: Boolean) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = if (hayFiltro) {
                "No hay gastos de esta categoría en el mes."
            } else {
                "Todavía no hay gastos en este mes.\nTocá + para cargar uno."
            },
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
