package com.brightfutures.repository

import com.brightfutures.model.ConjugacionCompletar
import kotlinx.coroutines.tasks.await

/**
 * Repositorio para la gestión de ejercicios de conjugación de tipo "Completar Espacios".
 *
 * @property firebaseRepository Repositorio base.
 */
class ConjugacionCompletarRepository(private val firebaseRepository: FirebaseRepository = FirebaseRepository()) {
    private val COLLECTION = "conjugacion_completar"

    /** Mapea un [DocumentSnapshot] a un objeto [ConjugacionCompletar]. */
    private fun mapDoc(doc: com.google.firebase.firestore.DocumentSnapshot) = ConjugacionCompletar(
        id = doc.id,
        classcode = doc.getString("classcode") ?: "",
        lessonId = doc.getString("lessonId") ?: "",
        question = doc.getString("question") ?: "",
        correctAnswer = doc.getString("correctAnswer") ?: "",
        isVisible = doc.getBoolean("isVisible") ?: false
    )

    /** Añade un nuevo ejercicio. */
    suspend fun add(item: ConjugacionCompletar) {
        val data = mapOf(
            "classcode" to item.classcode, "lessonId" to item.lessonId,
            "question" to item.question, "correctAnswer" to item.correctAnswer,
            "isVisible" to item.isVisible
        )
        firebaseRepository.addDocument(COLLECTION, data)
    }

    /** Actualiza un ejercicio existente. */
    suspend fun update(id: String, item: ConjugacionCompletar) {
        val data = mapOf(
            "question" to item.question, "correctAnswer" to item.correctAnswer,
            "lessonId" to item.lessonId, "isVisible" to item.isVisible
        )
        firebaseRepository.updateDocument(COLLECTION, id, data)
    }

    /** Elimina un ejercicio por su ID. */
    suspend fun delete(id: String) {
        firebaseRepository.deleteDocument(COLLECTION, id)
    }

    /** Obtiene un ejercicio por su ID. */
    suspend fun getById(id: String): ConjugacionCompletar? {
        val doc = firebaseRepository.db.collection(COLLECTION).document(id).get().await()
        return if (doc.exists()) doc.toObject(ConjugacionCompletar::class.java)?.copy(id = doc.id) else null
    }

    /** Obtiene todos los ejercicios de una clase (uso para profesor). */
    suspend fun getByClassCode(classCode: String): List<ConjugacionCompletar> {
        val s = firebaseRepository.db.collection(COLLECTION).whereEqualTo("classcode", classCode).get().await()
        return s.documents.map { mapDoc(it) }
    }

    /** Obtiene solo los ejercicios visibles de una clase (uso para alumno). */
    suspend fun getVisibleByClassCode(classCode: String): List<ConjugacionCompletar> {
        val s = firebaseRepository.db.collection(COLLECTION)
            .whereEqualTo("classcode", classCode).whereEqualTo("isVisible", true).get().await()
        return s.documents.map { mapDoc(it) }
    }

    /** Obtiene todos los ejercicios asociados a una lección. */
    suspend fun getByLessonId(lessonId: String): List<ConjugacionCompletar> {
        val s = firebaseRepository.db.collection(COLLECTION).whereEqualTo("lessonId", lessonId).get().await()
        return s.documents.map { mapDoc(it) }
    }
}