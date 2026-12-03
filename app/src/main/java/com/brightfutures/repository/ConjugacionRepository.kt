package com.brightfutures.repository

import com.brightfutures.model.Conjugacion
import kotlinx.coroutines.tasks.await

/**
 * Repositorio para la gestión de ejercicios de [Conjugacion] de tipo opción múltiple.
 *
 * @property firebaseRepository Repositorio base.
 */
class ConjugacionRepository(
    private val firebaseRepository: FirebaseRepository = FirebaseRepository()
) {

    /** Mapea un [DocumentSnapshot] a un objeto [Conjugacion]. */
    private fun mapDoc(doc: com.google.firebase.firestore.DocumentSnapshot): Conjugacion {
        return Conjugacion(
            id = doc.id,
            classcode = doc.getString("classcode") ?: "",
            lessonId = doc.getString("lessonId") ?: "",
            question = doc.getString("question") ?: "",
            option1 = doc.getString("option1") ?: "",
            option2 = doc.getString("option2") ?: "",
            option3 = doc.getString("option3") ?: "",
            option4 = doc.getString("option4") ?: "",
            correctAnswer = doc.getString("correctAnswer") ?: "",
            isVisible = doc.getBoolean("isVisible") ?: false // <--- NUEVO
        )
    }

    /** Añade un nuevo ejercicio de Conjugación. */
    suspend fun addConjugacion(item: Conjugacion) {
        val data = mapOf(
            "classcode" to item.classcode,
            "lessonId" to item.lessonId,
            "question" to item.question,
            "option1" to item.option1,
            "option2" to item.option2,
            "option3" to item.option3,
            "option4" to item.option4,
            "correctAnswer" to item.correctAnswer,
            "isVisible" to item.isVisible // <--- NUEVO
        )
        firebaseRepository.addDocument("conjugacion", data)
    }

    /** Actualiza un ejercicio existente. */
    suspend fun updateConjugacion(id: String, item: Conjugacion) {
        val data = mapOf(
            "question" to item.question,
            "option1" to item.option1,
            "option2" to item.option2,
            "option3" to item.option3,
            "option4" to item.option4,
            "correctAnswer" to item.correctAnswer,
            "lessonId" to item.lessonId,
            "isVisible" to item.isVisible // <--- NUEVO
        )
        firebaseRepository.updateDocument("conjugacion", id, data)
    }

    /** Elimina un ejercicio por su ID. */
    suspend fun deleteConjugacion(id: String) {
        firebaseRepository.deleteDocument("conjugacion", id)
    }

    /** Obtiene un ejercicio por su ID. */
    suspend fun getConjugacionById(id: String): Conjugacion? {
        val doc = firebaseRepository.db.collection("conjugacion").document(id).get().await()
        return if (doc.exists()) mapDoc(doc) else null
    }

    /** Obtiene todos los ejercicios de una clase (uso para profesor). */
    suspend fun getConjugacionesByClassCode(classCode: String): List<Conjugacion> {
        val snapshot = firebaseRepository.db.collection("conjugacion")
            .whereEqualTo("classcode", classCode)
            .get()
            .await()
        return snapshot.documents.map { mapDoc(it) }
    }

    /** Obtiene solo los ejercicios visibles de una clase (uso para alumno). */
    suspend fun getVisibleConjugacionesByClassCode(classCode: String): List<Conjugacion> {
        val snapshot = firebaseRepository.db.collection("conjugacion")
            .whereEqualTo("classcode", classCode)
            .whereEqualTo("isVisible", true)
            .get()
            .await()
        return snapshot.documents.map { mapDoc(it) }
    }

    /** Obtiene todos los ejercicios asociados a una lección. */
    suspend fun getAllByLessonId(lessonId: String): List<Conjugacion> {
        val snapshot = firebaseRepository.db.collection("conjugacion")
            .whereEqualTo("lessonId", lessonId)
            .get()
            .await()
        return snapshot.documents.map { mapDoc(it) }
    }
}