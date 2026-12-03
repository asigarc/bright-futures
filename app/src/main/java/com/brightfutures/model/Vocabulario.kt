package com.brightfutures.model

/**
 * Representa una entrada de vocabulario, asociando una palabra en dos idiomas a un tema específico.
 * Este modelo es usado potencialmente para diccionarios, glosarios o listas de referencia.
 *
 * @property id Identificador único del término de vocabulario.
 * @property classcode Código de la clase a la que pertenece esta entrada.
 * @property ingles La palabra o frase en inglés.
 * @property espanol La palabra o frase en español (o idioma nativo).
 * @property tema El tema o categoría al que pertenece el vocabulario (ej: "Animales", "Comida").
 */
data class Vocabulario(
    val id: String = "",
    val classcode: String = "",
    val ingles: String = "",
    val espanol: String = "",
    val tema: String= ""
)