package com.brightfutures.repository

import com.brightfutures.model.Frase
import kotlinx.coroutines.tasks.await

/**
 * Repositorio para la gestión de ejercicios de [Frase] de tipo opción múltiple.
 *
 * @property firebaseRepository Repositorio base.
 */
class FraseOpcionesRepository(
    private val firebaseRepository: FirebaseRepository = FirebaseRepository()
) {

    /** Mapea un [DocumentSnapshot] a un objeto [Frase]. */
    private fun mapDoc(doc: com.google.firebase.firestore.DocumentSnapshot): Frase {
        return Frase(
            id = doc.id,
            classcode = doc.getString("classcode") ?: "",
            lessonId = doc.getString("lessonId") ?: "",
            frase = doc.getString("frase") ?: "",
            option1 = doc.getString("option1") ?: "",
            option2 = doc.getString("option2") ?: "",
            option3 = doc.getString("option3") ?: "",
            option4 = doc.getString("option4") ?: "",
            correctAnswer = doc.getString("correctAnswer") ?: "",
            isVisible = doc.getBoolean("isVisible") ?: false // <--- NUEVO
        )
    }

    /** Añade una nueva frase (opción múltiple). */
    suspend fun addFrase(frase: Frase) {
        val data = mapOf(
            "classcode" to frase.classcode,
            "lessonId" to frase.lessonId,
            "frase" to frase.frase,
            "option1" to frase.option1,
            "option2" to frase.option2,
            "option3" to frase.option3,
            "option4" to frase.option4,
            "correctAnswer" to frase.correctAnswer,
            "isVisible" to frase.isVisible // <--- NUEVO
        )
        firebaseRepository.addDocument("frases", data)
    }

    /** Actualiza una frase existente. */
    suspend fun updateFrase(id: String, frase: Frase) {
        val data = mapOf(
            "lessonId" to frase.lessonId,
            "frase" to frase.frase,
            "option1" to frase.option1,
            "option2" to frase.option2,
            "option3" to frase.option3,
            "option4" to frase.option4,
            "correctAnswer" to frase.correctAnswer,
            "isVisible" to frase.isVisible // <--- NUEVO
        )
        firebaseRepository.updateDocument("frases", id, data)
    }

    /** Elimina una frase por su ID. */
    suspend fun deleteFrase(id: String) {
        firebaseRepository.deleteDocument("frases", id)
    }

    /** Obtiene una frase por su ID. */
    suspend fun getFraseById(id: String): Frase? {
        val doc = firebaseRepository.db.collection("frases").document(id).get().await()
        return if (doc.exists()) mapDoc(doc) else null
    }

    /** Obtiene todas las frases de una clase (uso para profesor). */
    suspend fun getFrasesByClassCode(classCode: String): List<Frase> {
        val snapshot = firebaseRepository.db.collection("frases")
            .whereEqualTo("classcode", classCode)
            .get()
            .await()
        return snapshot.documents.map { mapDoc(it) }
    }

    /** Obtiene solo las frases visibles de una clase (uso para alumno). */
    suspend fun getVisibleFrasesByClassCode(classCode: String): List<Frase> {
        val snapshot = firebaseRepository.db.collection("frases")
            .whereEqualTo("classcode", classCode)
            .whereEqualTo("isVisible", true)
            .get()
            .await()
        return snapshot.documents.map { mapDoc(it) }
    }

    /** Obtiene todas las frases asociadas a una lección. */
    suspend fun getAllByLessonId(lessonId: String): List<Frase> {
        val snapshot = firebaseRepository.db.collection("frases")
            .whereEqualTo("lessonId", lessonId)
            .get()
            .await()
        return snapshot.documents.map { mapDoc(it) }
    }
}