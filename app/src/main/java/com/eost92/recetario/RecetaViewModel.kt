package com.eost92.recetario

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.eost92.recetario.data.RecetaRepository
import com.eost92.recetario.data.local.RecetaDatabase
import com.eost92.recetario.data.model.Receta
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.ExperimentalCoroutinesApi

/**
 * ViewModel compartido por todas las pantallas de la app.
 * Gestiona el estado de la UI y las operaciones sobre recetas.
 */
class RecetaViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = RecetaRepository(
        RecetaDatabase.getDatabase(application).recetaDao()
    )

    // ─── Búsqueda y filtro ────────────────────────────────────────────────────
    private val _busqueda = MutableStateFlow("")
    val busqueda: StateFlow<String> = _busqueda.asStateFlow()

    private val _categoriaFiltro = MutableStateFlow<String?>(null)
    val categoriaFiltro: StateFlow<String?> = _categoriaFiltro.asStateFlow()

    // ─── Lista principal (con búsqueda y filtro aplicados) ────────────────────
    @OptIn(ExperimentalCoroutinesApi::class)
    val recetas: StateFlow<List<Receta>> = combine(
        _busqueda,
        _categoriaFiltro
    ) { busqueda, categoria ->
        Pair(busqueda, categoria)
    }.flatMapLatest { (busqueda, categoria) ->
        when {
            busqueda.isNotBlank() -> repository.buscarRecetas(busqueda)
            categoria != null     -> repository.getRecetasPorCategoria(categoria)
            else                  -> repository.getTodasLasRecetas()
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // ─── Favoritas ────────────────────────────────────────────────────────────
    val favoritas: StateFlow<List<Receta>> = repository.getFavoritas()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // ─── Acciones ─────────────────────────────────────────────────────────────

    fun setBusqueda(texto: String) {
        _busqueda.value = texto
    }

    fun setCategoria(categoria: String?) {
        _categoriaFiltro.value = categoria
        _busqueda.value = ""
    }

    fun guardarReceta(receta: Receta) {
        viewModelScope.launch {
            if (receta.id == 0) {
                repository.insertarReceta(receta)
            } else {
                repository.actualizarReceta(receta)
            }
        }
    }

    fun eliminarReceta(receta: Receta) {
        viewModelScope.launch {
            repository.eliminarReceta(receta)
        }
    }

    fun toggleFavorita(receta: Receta) {
        viewModelScope.launch {
            repository.toggleFavorita(receta.id, !receta.esFavorita)
        }
    }

    suspend fun getRecetaPorId(id: Int): Receta? =
        repository.getRecetaPorId(id)
}