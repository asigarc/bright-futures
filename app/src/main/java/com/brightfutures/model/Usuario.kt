package com.brightfutures.model

/**
 * Define el perfil y la información esencial de cualquier usuario de la aplicación.
 * Este modelo es crucial para la autenticación, autorización (roles) y el sistema de gamificación.
 *
 * @property id Identificador único del usuario (UID de Firebase Auth).
 * @property nombre Nombre visible del usuario.
 * @property contraseña Contraseña del usuario (usualmente encriptada o ignorada si se usa Auth).
 * @property puntos Puntos totales acumulados para el ranking global.
 * @property monedas Monedas virtuales que el usuario puede gastar en pistas o items.
 * @property puntosPorClase Mapa que almacena los puntos del usuario en diferentes clases o grupos (ej: Map<"CLASE_A", 1500>).
 * @property classCode Código de la clase principal a la que está asignado el usuario.
 * @property rol Rol de autorización ("alumno", "profesor", "admin").
 * @property esProfesor Flag redundante para chequeo rápido de si tiene permisos de profesor/admin.
 * @property isApproved Para nuevos profesores: indica si un admin ha aprobado su cuenta.
 */
data class Usuario(
    val id: String = "",
    val nombre: String = "",
    val contraseña : String = "",
    val puntos : Int = 0,
    val monedas: Int = 0,
    val puntosPorClase: Map<String, Int> = emptyMap(),
    val classCode: String = "",
    val rol: String = "alumno",
    val esProfesor: Boolean = false,
    val isApproved: Boolean = false
)