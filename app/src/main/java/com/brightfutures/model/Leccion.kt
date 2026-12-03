package com.brightfutures.model

/**
 * Define una carpeta o unidad de aprendizaje que agrupa diferentes tipos de ejercicios.
 * Este modelo es esencial para la organización curricular del profesorado.
 *
 * @property id Identificador único de la lección (este ID se usa como [lessonId] en los ejercicios).
 * @property classCode Código de la clase asociada a esta lección.
 * @property titulo Nombre visible de la lección (ej: "Verbos Irregulares - Nivel 1").
 * @property tipoJuego Tipo de juego predominante en la lección (ej: "Quiz", "Conjugacion", "Flashcards").
 * @property isVisible Control de liberación: si la lección es visible para los alumnos.
 */
data class Leccion(
    val id: String = "",
    val classCode: String = "",
    val titulo: String = "",
    val tipoJuego: String = "",
    val isVisible: Boolean = true
)