package com.eost92.recetario.data

import com.eost92.recetario.data.local.RecetaDao
import com.eost92.recetario.data.model.Receta
import kotlinx.coroutines.flow.Flow

/**
 * Repositorio que actúa como única fuente de verdad para los datos de recetas.
 * El ViewModel solo habla con el repositorio, nunca directamente con el DAO.
 */
class RecetaRepository(private val dao: RecetaDao) {

    fun getTodasLasRecetas(): Flow<List<Receta>> =
        dao.getTodasLasRecetas()

    fun getFavoritas(): Flow<List<Receta>> =
        dao.getFavoritas()

    fun buscarRecetas(busqueda: String): Flow<List<Receta>> =
        dao.buscarRecetas(busqueda)

    fun getRecetasPorCategoria(categoria: String): Flow<List<Receta>> =
        dao.getRecetasPorCategoria(categoria)

    suspend fun getRecetaPorId(id: Int): Receta? =
        dao.getRecetaPorId(id)

    suspend fun insertarReceta(receta: Receta): Long =
        dao.insertarReceta(receta)

    suspend fun actualizarReceta(receta: Receta) =
        dao.actualizarReceta(receta)

    suspend fun eliminarReceta(receta: Receta) =
        dao.eliminarReceta(receta)

    suspend fun toggleFavorita(id: Int, esFavorita: Boolean) =
        dao.actualizarFavorita(id, esFavorita)
}