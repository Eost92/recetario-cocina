package com.eost92.recetario.ui.screens.formulario

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.eost92.recetario.RecetaViewModel
import com.eost92.recetario.data.model.CategoriaReceta
import com.eost92.recetario.data.model.Receta
import com.eost92.recetario.ui.screens.home.colorCategoria
import com.eost92.recetario.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaFormulario(
    recetaId: Int?,
    viewModel: RecetaViewModel,
    onVolver: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var recetaOriginal by remember { mutableStateOf<Receta?>(null) }

    // Campos del formulario
    var nombre        by remember { mutableStateOf("") }
    var descripcion   by remember { mutableStateOf("") }
    var categoria     by remember { mutableStateOf(CategoriaReceta.COMIDA) }
    var tiempoMinutos by remember { mutableStateOf("30") }
    var porciones     by remember { mutableStateOf("2") }
    var ingredientes  by remember { mutableStateOf("") }
    var pasos         by remember { mutableStateOf("") }
    var imagenUri     by remember { mutableStateOf("") }

    var expandirCategoria by remember { mutableStateOf(false) }
    var errores by remember { mutableStateOf(mapOf<String, String>()) }

    // Cargar receta existente si es edición
    LaunchedEffect(recetaId) {
        if (recetaId != null) {
            viewModel.getRecetaPorId(recetaId)?.let { r ->
                recetaOriginal = r
                nombre        = r.nombre
                descripcion   = r.descripcion
                categoria     = runCatching { CategoriaReceta.valueOf(r.categoria) }
                    .getOrDefault(CategoriaReceta.COMIDA)
                tiempoMinutos = r.tiempoMinutos.toString()
                porciones     = r.porciones.toString()
                ingredientes  = r.ingredientes
                pasos         = r.pasos
                imagenUri     = r.imagenUri
            }
        }
    }

    // Selector de imagen
    val imagenLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri -> uri?.let { imagenUri = it.toString() } }

    // Validación
    fun validar(): Boolean {
        val nuevosErrores = mutableMapOf<String, String>()
        if (nombre.isBlank()) nuevosErrores["nombre"] = "El nombre es obligatorio"
        if (tiempoMinutos.toIntOrNull() == null || tiempoMinutos.toInt() <= 0)
            nuevosErrores["tiempo"] = "Introduce un tiempo válido"
        if (porciones.toIntOrNull() == null || porciones.toInt() <= 0)
            nuevosErrores["porciones"] = "Introduce las porciones"
        if (ingredientes.isBlank()) nuevosErrores["ingredientes"] = "Añade al menos un ingrediente"
        if (pasos.isBlank()) nuevosErrores["pasos"] = "Añade al menos un paso"
        errores = nuevosErrores
        return nuevosErrores.isEmpty()
    }

    fun guardar() {
        if (!validar()) return
        val receta = Receta(
            id            = recetaOriginal?.id ?: 0,
            nombre        = nombre.trim(),
            descripcion   = descripcion.trim(),
            categoria     = categoria.name,
            tiempoMinutos = tiempoMinutos.toInt(),
            porciones     = porciones.toInt(),
            ingredientes  = ingredientes.trim(),
            pasos         = pasos.trim(),
            imagenUri     = imagenUri,
            esFavorita    = recetaOriginal?.esFavorita ?: false
        )
        viewModel.guardarReceta(receta)
        onVolver()
    }

    Scaffold(
        containerColor = Crema,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (recetaId == null) "Nueva receta" else "Editar receta",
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Selector de imagen
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Naranja100)
                    .clickable { imagenLauncher.launch("image/*") },
                contentAlignment = Alignment.Center
            ) {
                if (imagenUri.isNotEmpty()) {
                    AsyncImage(
                        model = imagenUri,
                        contentDescription = "Imagen receta",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.25f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.CameraAlt, contentDescription = null,
                            tint = Color.White, modifier = Modifier.size(32.dp))
                    }
                } else {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.AddPhotoAlternate, contentDescription = null,
                            tint = Naranja500, modifier = Modifier.size(40.dp))
                        Text("Añadir foto", style = MaterialTheme.typography.bodyMedium,
                            color = Naranja500)
                    }
                }
            }

            // Nombre
            CampoTexto(
                valor = nombre,
                onCambio = { nombre = it },
                etiqueta = "Nombre de la receta *",
                error = errores["nombre"],
                placeholder = "Ej: Paella valenciana"
            )

            // Descripción
            CampoTexto(
                valor = descripcion,
                onCambio = { descripcion = it },
                etiqueta = "Descripción (opcional)",
                placeholder = "Breve descripción de la receta...",
                lineas = 2
            )

            // Categoría
            ExposedDropdownMenuBox(
                expanded = expandirCategoria,
                onExpandedChange = { expandirCategoria = it }
            ) {
                OutlinedTextField(
                    value = categoria.label,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Categoría") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandirCategoria) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable),
                    shape = RoundedCornerShape(12.dp),
                    colors = campoColores()
                )
                ExposedDropdownMenu(
                    expanded = expandirCategoria,
                    onDismissRequest = { expandirCategoria = false }
                ) {
                    CategoriaReceta.entries.forEach { cat ->
                        DropdownMenuItem(
                            text = {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        Modifier
                                            .size(10.dp)
                                            .background(colorCategoria(cat), shape = RoundedCornerShape(50))
                                    )
                                    Text(cat.label)
                                }
                            },
                            onClick = {
                                categoria = cat
                                expandirCategoria = false
                            }
                        )
                    }
                }
            }

            // Tiempo y porciones
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                CampoTexto(
                    valor = tiempoMinutos,
                    onCambio = { tiempoMinutos = it },
                    etiqueta = "Tiempo (min) *",
                    error = errores["tiempo"],
                    placeholder = "30",
                    modifier = Modifier.weight(1f),
                    soloNumeros = true
                )
                CampoTexto(
                    valor = porciones,
                    onCambio = { porciones = it },
                    etiqueta = "Porciones *",
                    error = errores["porciones"],
                    placeholder = "2",
                    modifier = Modifier.weight(1f),
                    soloNumeros = true
                )
            }

            // Ingredientes
            CampoTexto(
                valor = ingredientes,
                onCambio = { ingredientes = it },
                etiqueta = "Ingredientes *",
                error = errores["ingredientes"],
                placeholder = "Un ingrediente por línea:\n200g de arroz\n1 litro de caldo...",
                lineas = 5
            )

            // Pasos
            CampoTexto(
                valor = pasos,
                onCambio = { pasos = it },
                etiqueta = "Pasos de preparación *",
                error = errores["pasos"],
                placeholder = "Un paso por línea:\nCalentar el aceite en la sartén\nAñadir el ajo picado...",
                lineas = 6
            )

            // Botón guardar
            Button(
                onClick = ::guardar,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Naranja500)
            ) {
                Icon(Icons.Default.Save, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (recetaId == null) "Guardar receta" else "Actualizar receta",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White
                )
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CampoTexto(
    valor: String,
    onCambio: (String) -> Unit,
    etiqueta: String,
    placeholder: String = "",
    error: String? = null,
    lineas: Int = 1,
    soloNumeros: Boolean = false,
    modifier: Modifier = Modifier.fillMaxWidth()
) {
    OutlinedTextField(
        value = valor,
        onValueChange = { if (soloNumeros) { if (it.all { c -> c.isDigit() }) onCambio(it) } else onCambio(it) },
        label = { Text(etiqueta) },
        placeholder = { Text(placeholder, color = Gris400) },
        isError = error != null,
        supportingText = error?.let { { Text(it, color = MaterialTheme.colorScheme.error) } },
        modifier = modifier,
        minLines = lineas,
        maxLines = if (lineas == 1) 1 else lineas + 2,
        shape = RoundedCornerShape(12.dp),
        colors = campoColores()
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun campoColores() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = Naranja500,
    unfocusedBorderColor = Gris200,
    focusedLabelColor = Naranja500,
    focusedContainerColor = Color.White,
    unfocusedContainerColor = Color.White
)