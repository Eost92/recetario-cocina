package com.eost92.recetario.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entidad principal que representa una receta en la base de datos.
 */
@Entity(tableName = "recetas")
data class Receta(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val nombre: String,
    val descripcion: String,
    val categoria: String,
    val tiempoMinutos: Int,
    val porciones: Int,
    val ingredientes: String,   // JSON serializado como String
    val pasos: String,          // JSON serializado como String
    val imagenUri: String = "", // URI de imagen local
    val esFavorita: Boolean = false,
    val fechaCreacion: Long = System.currentTimeMillis()
)

/**
 * Categorías disponibles para clasificar recetas.
 */
enum class CategoriaReceta(val label: String) {
    DESAYUNO("Desayuno"),
    COMIDA("Comida"),
    CENA("Cena"),
    POSTRE("Postre"),
    SNACK("Snack"),
    BEBIDA("Bebida")
}