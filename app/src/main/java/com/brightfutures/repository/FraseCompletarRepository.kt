package com.brightfutures.repository

import com.brightfutures.model.FraseCompletar
import kotlinx.coroutines.tasks.await

/**
 * Repositorio dedicado a las operaciones CRUD y de consulta para el modelo [FraseCompletar].
 * Se utiliza para ejercicios donde el alumno debe rellenar el hueco en una frase.
 *
 * @property firebaseRepository Repositorio base.
 */
class FraseCompletarRepository(
    private val firebaseRepository: FirebaseRepository = FirebaseRepository()
) {
    private val COLLECTION = "frases_completar"

    /** Mapea un [DocumentSnapshot] de Firestore a un objeto [FraseCompletar]. */
    private fun mapDoc(doc: com.google.firebase.firestore.DocumentSnapshot) = FraseCompletar(
        id = doc.id,
        classcode = doc.getString("classcode") ?: "",
        lessonId = doc.getString("lessonId") ?: "",
        question = doc.getString("question") ?: "",
        correctAnswer = doc.getString("correctAnswer") ?: "",
        isVisible = doc.getBoolean("isVisible") ?: false // <--- NUEVO
    )

    /** Añade un nuevo ejercicio de FraseCompletar. */
    suspend fun add(item: FraseCompletar) {
        val data = mapOf(
            "classcode" to item.classcode,
            "lessonId" to item.lessonId,
            "question" to item.question,
            "correctAnswer" to item.correctAnswer,
            "isVisible" to item.isVisible // <--- NUEVO
        )
        firebaseRepository.addDocument(COLLECTION, data)
    }

    /** Actualiza un ejercicio existente por su ID. */
    suspend fun update(id: String, item: FraseCompletar) {
        val data = mapOf(
            "question" to item.question,
            "correctAnswer" to item.correctAnswer,
            "lessonId" to item.lessonId,
            "classcode" to item.classcode,
            "isVisible" to item.isVisible // <--- NUEVO
        )
        firebaseRepository.updateDocument(COLLECTION, id, data)
    }

    /** Elimina un ejercicio por su ID. */
    suspend fun delete(id: String) {
        firebaseRepository.deleteDocument(COLLECTION, id)
    }

    /** Obtiene un ejercicio por su ID. */
    suspend fun getById(id: String): FraseCompletar? {
        val doc = firebaseRepository.db.collection(COLLECTION).document(id).get().await()
        return if (doc.exists()) mapDoc(doc) else null
    }

    /** Obtiene todos los ejercicios asociados a un código de clase (uso para profesor). */
    suspend fun getByClassCode(classCode: String): List<FraseCompletar> {
        val snapshot = firebaseRepository.db.collection(COLLECTION)
            .whereEqualTo("classcode", classCode)
            .get()
            .await()
        return snapshot.documents.map { mapDoc(it) }
    }

    /** Obtiene solo los ejercicios visibles asociados a un código de clase (uso para alumno). */
    suspend fun getVisibleByClassCode(classCode: String): List<FraseCompletar> {
        val snapshot = firebaseRepository.db.collection(COLLECTION)
            .whereEqualTo("classcode", classCode)
            .whereEqualTo("isVisible", true)
            .get()
            .await()
        return snapshot.documents.map { mapDoc(it) }
    }

    /** Obtiene todos los ejercicios asociados a una lección. */
    suspend fun getByLessonId(lessonId: String): List<FraseCompletar> {
        val snapshot = firebaseRepository.db.collection(COLLECTION)
            .whereEqualTo("lessonId", lessonId)
            .get()
            .await()
        return snapshot.documents.map { mapDoc(it) }
    }
}