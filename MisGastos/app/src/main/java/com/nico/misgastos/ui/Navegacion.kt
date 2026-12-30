package com.nico.misgastos.ui

import androidx.compose.runtime.Composable
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.nico.misgastos.MisGastosApp
import com.nico.misgastos.data.GastosRepository
import com.nico.misgastos.ui.editar.EditarScreen
import com.nico.misgastos.ui.editar.EditarViewModel
import com.nico.misgastos.ui.lista.ListaScreen
import com.nico.misgastos.ui.lista.ListaViewModel

private const val RUTA_LISTA = "lista"
private const val RUTA_EDITAR = "editar"

/** Inyección de dependencias a mano. En un proyecto más grande la reemplazarías por Hilt o Koin. */
private val Fabrica = viewModelFactory {
    initializer { ListaViewModel(repositorio()) }
    initializer { EditarViewModel(repositorio(), createSavedStateHandle()) }
}

private fun CreationExtras.repositorio(): GastosRepository =
    (this[APPLICATION_KEY] as MisGastosApp).repositorio

@Composable
fun Navegacion() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = RUTA_LISTA) {
        composable(RUTA_LISTA) {
            ListaScreen(
                viewModel = viewModel(factory = Fabrica),
                onNuevo = { navController.navigate("$RUTA_EDITAR/0") },
                onEditar = { id -> navController.navigate("$RUTA_EDITAR/$id") },
            )
        }
        composable(
            route = "$RUTA_EDITAR/{id}",
            arguments = listOf(navArgument("id") { type = NavType.LongType }),
        ) {
            EditarScreen(
                viewModel = viewModel(factory = Fabrica),
                // Vuelve siempre a la lista, aunque se toque "Volver" dos veces seguidas
                onVolver = { navController.popBackStack(RUTA_LISTA, inclusive = false) },
            )
        }
    }
}
