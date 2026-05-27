package com.example.sqlite

// Modelo de datos que representa una fila de la tabla "contactos".
data class Contacto(
    val id: Int = 0,
    val nombre: String,
    val telefono: String,
    val correo: String,
    val categoria: String = Categoria.PERSONAL.etiqueta,
    val favorito: Boolean = false
)

// Categorías disponibles para clasificar un contacto.
enum class Categoria(val etiqueta: String) {
    PERSONAL("Personal"),
    TRABAJO("Trabajo"),
    FAMILIA("Familia"),
    OTRO("Otro");

    companion object {
        fun desde(etiqueta: String): Categoria =
            entries.firstOrNull { it.etiqueta == etiqueta } ?: PERSONAL
    }
}
