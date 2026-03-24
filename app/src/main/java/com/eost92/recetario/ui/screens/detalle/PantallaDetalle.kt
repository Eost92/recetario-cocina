package com.eost92.recetario.ui.screens.detalle

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.eost92.recetario.RecetaViewModel
import com.eost92.recetario.data.model.CategoriaReceta
import com.eost92.recetario.data.model.Receta
import com.eost92.recetario.ui.screens.home.colorCategoria
import com.eost92.recetario.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaDetalle(
    recetaId: Int,
    viewModel: RecetaViewModel,
    onVolver: () -> Unit,
    onEditar: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var receta by remember { mutableStateOf<Receta?>(null) }
    var mostrarDialogoEliminar by remember { mutableStateOf(false) }

    LaunchedEffect(recetaId) {
        receta = viewModel.getRecetaPorId(recetaId)
    }

    receta?.let { r ->
        val categoria = runCatching { CategoriaReceta.valueOf(r.categoria) }.getOrNull()
        val ingredientes = r.ingredientes
            .split("\n")
            .filter { it.isNotBlank() }
        val pasos = r.pasos
            .split("\n")
            .filter { it.isNotBlank() }

        Scaffold(
            containerColor = Crema,
            topBar = {
                TopAppBar(
                    title = {},
                    navigationIcon = {
                        IconButton(
                            onClick = onVolver,
                            modifier = Modifier
                                .background(Color.White.copy(alpha = 0.9f), CircleShape)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver", tint = MarronOscuro)
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = { viewModel.toggleFavorita(r) },
                            modifier = Modifier
                                .background(Color.White.copy(alpha = 0.9f), CircleShape)
                        ) {
                            Icon(
                                imageVector = if (r.esFavorita) Icons.Default.Favorite
                                else Icons.Default.FavoriteBorder,
                                contentDescription = "Favorita",
                                tint = if (r.esFavorita) Naranja500 else Gris400
                            )
                        }
                        Spacer(Modifier.width(4.dp))
                        IconButton(
                            onClick = onEditar,
                            modifier = Modifier
                                .background(Color.White.copy(alpha = 0.9f), CircleShape)
                        ) {
                            Icon(Icons.Default.Edit, "Editar", tint = MarronOscuro)
                        }
                        Spacer(Modifier.width(4.dp))
                        IconButton(
                            onClick = { mostrarDialogoEliminar = true },
                            modifier = Modifier
                                .background(Color.White.copy(alpha = 0.9f), CircleShape)
                        ) {
                            Icon(Icons.Default.Delete, "Eliminar", tint = MaterialTheme.colorScheme.error)
                        }
                        Spacer(Modifier.width(8.dp))
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                // Imagen cabecera
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp)
                        .background(Naranja100),
                    contentAlignment = Alignment.Center
                ) {
                    if (r.imagenUri.isNotEmpty()) {
                        AsyncImage(
                            model = r.imagenUri,
                            contentDescription = r.nombre,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Restaurant,
                            contentDescription = null,
                            tint = Naranja300,
                            modifier = Modifier.size(80.dp)
                        )
                    }
                }

                // Contenido
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    // Categoría + nombre
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (categoria != null) {
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = colorCategoria(categoria).copy(alpha = 0.15f)
                            ) {
                                Text(
                                    text = categoria.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colorCategoria(categoria),
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Text(
                            text = r.nombre,
                            style = MaterialTheme.typography.headlineMedium
                        )
                        if (r.descripcion.isNotBlank()) {
                            Text(
                                text = r.descripcion,
                                style = MaterialTheme.typography.bodyLarge,
                                color = Gris600
                            )
                        }
                    }

                    // Stats: tiempo y porciones
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        StatChip(
                            icono = Icons.Default.Schedule,
                            texto = "${r.tiempoMinutos} minutos",
                            modifier = Modifier.weight(1f)
                        )
                        StatChip(
                            icono = Icons.Default.People,
                            texto = "${r.porciones} porciones",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Ingredientes
                    if (ingredientes.isNotEmpty()) {
                        SeccionDetalle(titulo = "Ingredientes") {
                            ingredientes.forEach { ingrediente ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .padding(top = 6.dp)
                                            .size(7.dp)
                                            .background(Naranja500, CircleShape)
                                    )
                                    Text(
                                        text = ingrediente,
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                }
                            }
                        }
                    }

                    // Pasos
                    if (pasos.isNotEmpty()) {
                        SeccionDetalle(titulo = "Preparación") {
                            pasos.forEachIndexed { index, paso ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 6.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(26.dp)
                                            .background(Naranja500, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "${index + 1}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Text(
                                        text = paso,
                                        style = MaterialTheme.typography.bodyLarge,
                                        modifier = Modifier.padding(top = 2.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(20.dp))
                }
            }
        }

        // Diálogo confirmar eliminación
        if (mostrarDialogoEliminar) {
            AlertDialog(
                onDismissRequest = { mostrarDialogoEliminar = false },
                title = { Text("Eliminar receta") },
                text = { Text("¿Seguro que quieres eliminar \"${r.nombre}\"? Esta acción no se puede deshacer.") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            viewModel.eliminarReceta(r)
                            mostrarDialogoEliminar = false
                            onVolver()
                        }
                    ) {
                        Text("Eliminar", color = MaterialTheme.colorScheme.error)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { mostrarDialogoEliminar = false }) {
                        Text("Cancelar")
                    }
                }
            )
        }
    } ?: Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(color = Naranja500)
    }
}

@Composable
private fun StatChip(
    icono: androidx.compose.ui.graphics.vector.ImageVector,
    texto: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = Color.White,
        tonalElevation = 1.dp
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icono, contentDescription = null, tint = Naranja500, modifier = Modifier.size(18.dp))
            Text(text = texto, style = MaterialTheme.typography.bodyMedium, color = MarronOscuro)
        }
    }
}

@Composable
private fun SeccionDetalle(
    titulo: String,
    contenido: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White, RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = titulo,
            style = MaterialTheme.typography.headlineSmall,
            color = Naranja500
        )
        HorizontalDivider(color = Gris200)
        contenido()
    }
}