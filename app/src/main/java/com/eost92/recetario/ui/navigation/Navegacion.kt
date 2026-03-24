package com.eost92.recetario.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.eost92.recetario.RecetaViewModel
import com.eost92.recetario.ui.screens.detalle.PantallaDetalle
import com.eost92.recetario.ui.screens.favoritos.PantallaFavoritos
import com.eost92.recetario.ui.screens.formulario.PantallaFormulario
import com.eost92.recetario.ui.screens.home.PantallaHome

/**
 * Rutas de navegación de la app.
 */
object Rutas {
    const val HOME        = "home"
    const val DETALLE     = "detalle/{recetaId}"
    const val FORMULARIO  = "formulario?recetaId={recetaId}"
    const val FAVORITOS   = "favoritos"

    fun detalleRuta(id: Int)     = "detalle/$id"
    fun formularioRuta(id: Int?) = if (id != null) "formulario?recetaId=$id" else "formulario"
}

@Composable
fun RecetarioNavHost(
    navController: NavHostController,
    viewModel: RecetaViewModel
) {
    NavHost(
        navController = navController,
        startDestination = Rutas.HOME
    ) {
        composable(Rutas.HOME) {
            PantallaHome(
                viewModel    = viewModel,
                onVerDetalle = { id -> navController.navigate(Rutas.detalleRuta(id)) },
                onNuevaReceta = { navController.navigate(Rutas.formularioRuta(null)) },
                onVerFavoritos = { navController.navigate(Rutas.FAVORITOS) }
            )
        }

        composable(
            route = Rutas.DETALLE,
            arguments = listOf(navArgument("recetaId") { type = NavType.IntType })
        ) { backStack ->
            val id = backStack.arguments?.getInt("recetaId") ?: return@composable
            PantallaDetalle(
                recetaId  = id,
                viewModel = viewModel,
                onVolver  = { navController.popBackStack() },
                onEditar  = { navController.navigate(Rutas.formularioRuta(id)) }
            )
        }

        composable(
            route = Rutas.FORMULARIO,
            arguments = listOf(
                navArgument("recetaId") {
                    type = NavType.IntType
                    defaultValue = -1
                }
            )
        ) { backStack ->
            val id = backStack.arguments?.getInt("recetaId")
                ?.takeIf { it != -1 }
            PantallaFormulario(
                recetaId  = id,
                viewModel = viewModel,
                onVolver  = { navController.popBackStack() }
            )
        }

        composable(Rutas.FAVORITOS) {
            PantallaFavoritos(
                viewModel    = viewModel,
                onVerDetalle = { id -> navController.navigate(Rutas.detalleRuta(id)) },
                onVolver     = { navController.popBackStack() }
            )
        }
    }
}