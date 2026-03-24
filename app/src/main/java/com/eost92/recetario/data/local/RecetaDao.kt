package com.eost92.recetario.data.local

import androidx.room.*
import com.eost92.recetario.data.model.Receta
import kotlinx.coroutines.flow.Flow

/**
 * DAO con todas las operaciones de base de datos para Receta.
 */
@Dao
interface RecetaDao {

    @Query("SELECT * FROM recetas ORDER BY fechaCreacion DESC")
    fun getTodasLasRecetas(): Flow<List<Receta>>

    @Query("SELECT * FROM recetas WHERE esFavorita = 1 ORDER BY fechaCreacion DESC")
    fun getFavoritas(): Flow<List<Receta>>

    @Query("SELECT * FROM recetas WHERE id = :id")
    suspend fun getRecetaPorId(id: Int): Receta?

    @Query("""
        SELECT * FROM recetas 
        WHERE nombre LIKE '%' || :busqueda || '%' 
        ORDER BY fechaCreacion DESC
    """)
    fun buscarRecetas(busqueda: String): Flow<List<Receta>>

    @Query("""
        SELECT * FROM recetas 
        WHERE categoria = :categoria 
        ORDER BY fechaCreacion DESC
    """)
    fun getRecetasPorCategoria(categoria: String): Flow<List<Receta>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarReceta(receta: Receta): Long

    @Update
    suspend fun actualizarReceta(receta: Receta)

    @Delete
    suspend fun eliminarReceta(receta: Receta)

    @Query("UPDATE recetas SET esFavorita = :esFavorita WHERE id = :id")
    suspend fun actualizarFavorita(id: Int, esFavorita: Boolean)
}