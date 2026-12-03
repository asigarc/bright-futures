package com.brightfutures.repository

import com.brightfutures.model.Leccion
import kotlinx.coroutines.tasks.await

/**
 * Repositorio para la gestión de [Leccion]es (carpetas de ejercicios).
 *
 * @property firebaseRepository Repositorio base.
 */
class LeccionRepository(
    private val firebaseRepository: FirebaseRepository = FirebaseRepository()
) {
    /** Añade una nueva [Leccion]. */
    suspend fun addLeccion(leccion: Leccion) {
        val data = mapOf(
            "classCode" to leccion.classCode,
            "titulo" to leccion.titulo,
            "tipoJuego" to leccion.tipoJuego,
            "isVisible" to leccion.isVisible
        )
        firebaseRepository.addDocument("lecciones", data)
    }

    /**
     * Obtiene las lecciones asociadas a un código de clase y un tipo de juego específico.
     *
     * @param classCode Código de la clase.
     * @param tipoJuego El tipo de juego a filtrar (ej: "Quiz", "Flashcards").
     * @return Lista de [Leccion].
     */
    suspend fun getLeccionesByClassAndType(classCode: String, tipoJuego: String): List<Leccion> {
        val snapshot = firebaseRepository.db.collection("lecciones")
            .whereEqualTo("classCode", classCode)
            .whereEqualTo("tipoJuego", tipoJuego)
            .get()
            .await()

        return snapshot.documents.map { doc ->
            Leccion(
                id = doc.id,
                classCode = doc.getString("classCode") ?: "",
                titulo = doc.getString("titulo") ?: "",
                tipoJuego = doc.getString("tipoJuego") ?: "",
                isVisible = doc.getBoolean("isVisible") ?: true
            )
        }
    }

    /**
     * Elimina una lección por su ID.
     * Nota: El comentario indica la necesidad de borrar el contenido asociado (ejercicios) en un entorno real.
     */
    suspend fun deleteLeccion(id: String) {
        firebaseRepository.deleteDocument("lecciones", id)
    }

    /**
     * Actualiza el estado de visibilidad de una lección (activar/desactivar).
     * @param id ID de la lección.
     * @param isVisible Nuevo estado de visibilidad.
     */
    suspend fun updateLeccionVisibility(id: String, isVisible: Boolean) {
        val data = mapOf("isVisible" to isVisible)
        firebaseRepository.updateDocument("lecciones", id, data)
    }
}