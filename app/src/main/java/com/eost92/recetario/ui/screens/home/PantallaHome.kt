package com.eost92.recetario.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.eost92.recetario.RecetaViewModel
import com.eost92.recetario.data.model.CategoriaReceta
import com.eost92.recetario.data.model.Receta
import com.eost92.recetario.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaHome(
    viewModel: RecetaViewModel,
    onVerDetalle: (Int) -> Unit,
    onNuevaReceta: () -> Unit,
    onVerFavoritos: () -> Unit
) {
    val recetas by viewModel.recetas.collectAsStateWithLifecycle()
    val busqueda by viewModel.busqueda.collectAsStateWithLifecycle()
    val categoriaFiltro by viewModel.categoriaFiltro.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = Crema,
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNuevaReceta,
                containerColor = Naranja500,
                contentColor = Color.White,
                shape = CircleShape
            ) {
                Icon(Icons.Default.Add, contentDescription = "Nueva receta")
            }
        }
    ) { padding ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(
                start = 16.dp, end = 16.dp,
                top = padding.calculateTopPadding() + 16.dp,
                bottom = padding.calculateBottomPadding() + 80.dp
            ),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            item(span = { GridItemSpan(2) }) {
                CabeceraHome(onVerFavoritos = onVerFavoritos)
            }

            // Buscador
            item(span = { GridItemSpan(2) }) {
                BuscadorRecetas(
                    busqueda = busqueda,
                    onBusquedaChange = viewModel::setBusqueda
                )
            }

            // Filtros por categoría
            item(span = { GridItemSpan(2) }) {
                FiltrosCategorias(
                    categoriaSeleccionada = categoriaFiltro,
                    onCategoriaClick = viewModel::setCategoria
                )
            }

            // Contador
            item(span = { GridItemSpan(2) }) {
                Text(
                    text = "${recetas.size} recetas",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Gris600,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }

            if (recetas.isEmpty()) {
                item(span = { GridItemSpan(2) }) {
                    EstadoVacio(onNuevaReceta = onNuevaReceta)
                }
            } else {
                items(recetas) { receta ->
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

@Composable
private fun CabeceraHome(onVerFavoritos: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "Recetario",
                style = MaterialTheme.typography.displayLarge,
                color = Naranja500
            )
            Text(
                text = "de Cocina",
                style = MaterialTheme.typography.headlineMedium,
                color = MarronOscuro
            )
        }
        IconButton(
            onClick = onVerFavoritos,
            modifier = Modifier
                .size(48.dp)
                .background(Naranja100, CircleShape)
        ) {
            Icon(
                imageVector = Icons.Default.Favorite,
                contentDescription = "Favoritas",
                tint = Naranja500
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BuscadorRecetas(
    busqueda: String,
    onBusquedaChange: (String) -> Unit
) {
    OutlinedTextField(
        value = busqueda,
        onValueChange = onBusquedaChange,
        placeholder = { Text("Buscar receta...") },
        leadingIcon = {
            Icon(Icons.Default.Search, contentDescription = null, tint = Gris400)
        },
        trailingIcon = {
            if (busqueda.isNotEmpty()) {
                IconButton(onClick = { onBusquedaChange("") }) {
                    Icon(Icons.Default.Close, contentDescription = "Limpiar", tint = Gris400)
                }
            }
        },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Naranja500,
            unfocusedBorderColor = Gris200,
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White
        ),
        singleLine = true
    )
}

@Composable
private fun FiltrosCategorias(
    categoriaSeleccionada: String?,
    onCategoriaClick: (String?) -> Unit
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(vertical = 4.dp)
    ) {
        item {
            ChipFiltro(
                texto = "Todas",
                seleccionado = categoriaSeleccionada == null,
                onClick = { onCategoriaClick(null) }
            )
        }
        items(CategoriaReceta.entries) { categoria ->
            ChipFiltro(
                texto = categoria.label,
                seleccionado = categoriaSeleccionada == categoria.name,
                color = colorCategoria(categoria),
                onClick = { onCategoriaClick(categoria.name) }
            )
        }
    }
}

@Composable
private fun ChipFiltro(
    texto: String,
    seleccionado: Boolean,
    color: Color = Naranja500,
    onClick: () -> Unit
) {
    val bgColor = if (seleccionado) color else Gris100
    val textColor = if (seleccionado) Color.White else Gris600

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = bgColor,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Text(
            text = texto,
            style = MaterialTheme.typography.labelLarge,
            color = textColor,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
        )
    }
}

@Composable
fun TarjetaReceta(
    receta: Receta,
    onClick: () -> Unit,
    onToggleFavorita: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Box {
            Column {
                // Imagen o placeholder
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                        .background(Naranja100),
                    contentAlignment = Alignment.Center
                ) {
                    if (receta.imagenUri.isNotEmpty()) {
                        AsyncImage(
                            model = receta.imagenUri,
                            contentDescription = receta.nombre,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Restaurant,
                            contentDescription = null,
                            tint = Naranja300,
                            modifier = Modifier.size(40.dp)
                        )
                    }
                }

                Column(modifier = Modifier.padding(10.dp)) {
                    // Categoría
                    val categoria = runCatching {
                        CategoriaReceta.valueOf(receta.categoria)
                    }.getOrNull()

                    if (categoria != null) {
                        Text(
                            text = categoria.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = colorCategoria(categoria)
                        )
                        Spacer(Modifier.height(2.dp))
                    }

                    // Nombre
                    Text(
                        text = receta.nombre,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(Modifier.height(6.dp))

                    // Tiempo y porciones
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Schedule,
                            contentDescription = null,
                            tint = Gris400,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "${receta.tiempoMinutos} min",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Icon(
                            Icons.Default.People,
                            contentDescription = null,
                            tint = Gris400,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "${receta.porciones}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            // Botón favorita
            IconButton(
                onClick = onToggleFavorita,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
                    .size(32.dp)
                    .background(Color.White.copy(alpha = 0.85f), CircleShape)
            ) {
                Icon(
                    imageVector = if (receta.esFavorita) Icons.Default.Favorite
                    else Icons.Default.FavoriteBorder,
                    contentDescription = "Favorita",
                    tint = if (receta.esFavorita) Naranja500 else Gris400,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun EstadoVacio(onNuevaReceta: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.MenuBook,
            contentDescription = null,
            tint = Naranja300,
            modifier = Modifier.size(72.dp)
        )
        Text(
            text = "Tu recetario está vacío",
            style = MaterialTheme.typography.headlineSmall,
            color = MarronMedio
        )
        Text(
            text = "Añade tu primera receta",
            style = MaterialTheme.typography.bodyMedium
        )
        Button(
            onClick = onNuevaReceta,
            colors = ButtonDefaults.buttonColors(containerColor = Naranja500)
        ) {
            Icon(Icons.Default.Add, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Nueva receta")
        }
    }
}

fun colorCategoria(categoria: CategoriaReceta): Color = when (categoria) {
    CategoriaReceta.DESAYUNO -> ColorDesayuno
    CategoriaReceta.COMIDA   -> ColorComida
    CategoriaReceta.CENA     -> ColorCena
    CategoriaReceta.POSTRE   -> ColorPostre
    CategoriaReceta.SNACK    -> ColorSnack
    CategoriaReceta.BEBIDA   -> ColorBebida
}