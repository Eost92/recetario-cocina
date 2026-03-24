package com.eost92.recetario.ui.screens.favoritos

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.eost92.recetario.RecetaViewModel
import com.eost92.recetario.ui.screens.home.TarjetaReceta
import com.eost92.recetario.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaFavoritos(
    viewModel: RecetaViewModel,
    onVerDetalle: (Int) -> Unit,
    onVolver: () -> Unit
) {
    val favoritas by viewModel.favoritas.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = Crema,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Favoritas",
                        style = MaterialTheme.typography.headlineSmall
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver", tint = MarronOscuro)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Crema)
            )
        }
    ) { padding ->
        if (favoritas.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.FavoriteBorder,
                        contentDescription = null,
                        tint = Naranja300,
                        modifier = Modifier.size(72.dp)
                    )
                    Text(
                        text = "Sin recetas favoritas",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MarronMedio
                    )
                    Text(
                        text = "Marca recetas con ♥ para verlas aquí",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(
                    start = 16.dp, end = 16.dp,
                    top = padding.calculateTopPadding() + 8.dp,
                    bottom = padding.calculateBottomPadding() + 16.dp
                ),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item(span = { GridItemSpan(2) }) {
                    Text(
                        text = "${favoritas.size} recetas favoritas",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Gris600,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }
                items(favoritas) { receta ->
                    TarjetaReceta(
                        receta = receta,
                        onClick = { onVerDetalle(receta.id) },
                        onToggleFavorita = { viewModel.toggleFavorita(receta) }
                    )
                }
            }
        }
    }
}