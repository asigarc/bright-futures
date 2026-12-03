package com.brightfutures.repository

import com.brightfutures.model.Quiz
import kotlinx.coroutines.tasks.await

/**
 * Repositorio dedicado a las operaciones CRUD y de consulta para el modelo [Quiz].
 *
 * @property firebaseRepository Repositorio base para la interacción con Firestore.
 */
class QuizRepository(
    private val firebaseRepository: FirebaseRepository = FirebaseRepository()
) {

    /** Mapea un [DocumentSnapshot] de Firestore a un objeto [Quiz] de Kotlin. */
    private fun mapDocumentToQuiz(doc: com.google.firebase.firestore.DocumentSnapshot): Quiz {
        return Quiz(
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

    /** Añade un nuevo Quiz a la base de datos. */
    suspend fun addQuiz(quiz: Quiz) {
        val data = mapOf(
            "classcode" to quiz.classcode,
            "lessonId" to quiz.lessonId,
            "question" to quiz.question,
            "option1" to quiz.option1,
            "option2" to quiz.option2,
            "option3" to quiz.option3,
            "option4" to quiz.option4,
            "correctAnswer" to quiz.correctAnswer,
            "isVisible" to quiz.isVisible // <--- NUEVO
        )
        firebaseRepository.addDocument("quiz", data)
    }

    /** Actualiza un Quiz existente por su ID. */
    suspend fun updateQuiz(id: String, quiz: Quiz) {
        val data = mapOf(
            "question" to quiz.question,
            "option1" to quiz.option1,
            "option2" to quiz.option2,
            "option3" to quiz.option3,
            "option4" to quiz.option4,
            "correctAnswer" to quiz.correctAnswer,
            "lessonId" to quiz.lessonId,
            "isVisible" to quiz.isVisible
        )
        firebaseRepository.updateDocument("quiz", id, data)
    }

    /** Elimina un Quiz por su ID. */
    suspend fun deleteQuiz(id: String) {
        firebaseRepository.deleteDocument("quiz", id)
    }

    /** Obtiene todos los Quizzes de la colección (uso para desarrollo/admin). */
    suspend fun getAllQuizzes(): List<Quiz> {
        val snapshot = firebaseRepository.db.collection("quiz").get().await()
        return snapshot.documents.map { mapDocumentToQuiz(it) }
    }

    /** Obtiene un Quiz por su ID. */
    suspend fun getQuizById(id: String): Quiz? {
        val doc = firebaseRepository.db.collection("quiz").document(id).get().await()
        return if (doc.exists()) mapDocumentToQuiz(doc) else null
    }

    /** Obtiene todos los Quizzes asociados a un código de clase. */
    suspend fun getQuizzesByClassCode(classCode: String): List<Quiz> {
        val snapshot = firebaseRepository.db.collection("quiz")
            .whereEqualTo("classcode", classCode)
            .get()
            .await()
        return snapshot.documents.map { mapDocumentToQuiz(it) }
    }

    /**
     * Obtiene los Quizzes asociados a un código de clase que están marcados como visibles.
     * Función utilizada por los alumnos.
     *
     * @param classCode Código de la clase.
     * @return Lista de [Quiz] con `isVisible = true`.
     */
    suspend fun getVisibleQuizzesByClassCode(classCode: String): List<Quiz> {
        val snapshot = firebaseRepository.db.collection("quiz")
            .whereEqualTo("classcode", classCode)
            .whereEqualTo("isVisible", true) // Filtro
            .get()
            .await()
        return snapshot.documents.map { mapDocumentToQuiz(it) }
    }

    /** Obtiene todos los Quizzes asociados a una lección específica. */
    suspend fun getAllQuizzesByLessonId(lessonId: String): List<Quiz> {
        val snapshot = firebaseRepository.db.collection("quiz")
            .whereEqualTo("lessonId", lessonId)
            .get()
            .await()
        return snapshot.documents.map { mapDocumentToQuiz(it) }
    }
}