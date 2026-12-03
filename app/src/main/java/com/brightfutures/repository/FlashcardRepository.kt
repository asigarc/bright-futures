package com.brightfutures.repository

import android.net.Uri
import com.brightfutures.model.Flashcard
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.tasks.await
import java.util.UUID

/**
 * Repositorio para la gestión de [Flashcard]s, incluyendo la subida de imágenes a Firebase Storage.
 *
 * @property firebaseRepository Repositorio base para Firestore.
 */
class FlashcardRepository(
    private val firebaseRepository: FirebaseRepository = FirebaseRepository()
) {
    private val storageRef = FirebaseStorage.getInstance().reference

    /**
     * Sube una imagen a Firebase Storage y devuelve su URL de descarga pública.
     * @param imageUri URI local de la imagen a subir.
     * @return URL pública de la imagen subida.
     * @throws Exception Si la subida falla.
     */
    suspend fun uploadImage(imageUri: Uri): String {
        // Crear nombre único para la foto
        val filename = "images/${UUID.randomUUID()}.jpg"
        val fileRef = storageRef.child(filename)

        // Subir archivo
        fileRef.putFile(imageUri).await()

        // Obtener la URL pública
        val downloadUrl = fileRef.downloadUrl.await()
        return downloadUrl.toString()
    }

    /** Mapea un [DocumentSnapshot] a un objeto [Flashcard]. */
    private fun mapDocumentToFlashcard(doc: com.google.firebase.firestore.DocumentSnapshot): Flashcard {
        return Flashcard(
            id = doc.id,
            classcode = doc.getString("classcode") ?: "",
            lessonId = doc.getString("lessonId") ?: "", // NUEVO
            native = doc.getString("native") ?: "",
            flashcard = doc.getString("flashcard") ?: "",
            imageUrl = doc.getString("imageUrl") ?: "",
            isVisible = doc.getBoolean("isVisible") ?: false // NUEVO
        )
    }

    /** Añade una nueva Flashcard a la colección. */
    suspend fun addFlashcard(flashcard: Flashcard) {
        val data = mapOf(
            "classcode" to flashcard.classcode,
            "lessonId" to flashcard.lessonId,
            "native" to flashcard.native,
            "flashcard" to flashcard.flashcard,
            "imageUrl" to flashcard.imageUrl,
            "isVisible" to flashcard.isVisible
        )
        firebaseRepository.addDocument("flashcard", data)
    }

    /** Actualiza los datos de una Flashcard existente. */
    suspend fun updateFlashcard(id: String, flashcard: Flashcard) {
        val data = mapOf(
            "native" to flashcard.native,
            "flashcard" to flashcard.flashcard,
            "imageUrl" to flashcard.imageUrl,
            "isVisible" to flashcard.isVisible,
            "lessonId" to flashcard.lessonId
        )
        firebaseRepository.updateDocument("flashcard", id, data)
    }

    /** Elimina una Flashcard por su ID. */
    suspend fun deleteFlashcard(id: String) {
        firebaseRepository.deleteDocument("flashcard", id)
    }

    /** Obtiene una Flashcard por su ID. */
    suspend fun getFlashcardById(id: String): Flashcard? {
        val doc = firebaseRepository.db.collection("flashcard").document(id).get().await()
        return if (doc.exists()) mapDocumentToFlashcard(doc) else null
    }

    // --- PARA EL PROFESOR (Ve todas las cartas de una lección) ---
    /**
     * Obtiene todas las Flashcards asociadas a una lección específica (uso típico para el profesor).
     */
    suspend fun getAllFlashcardsByLessonId(lessonId: String): List<Flashcard> {
        val snapshot = firebaseRepository.db.collection("flashcard")
            .whereEqualTo("lessonId", lessonId)
            .get()
            .await()
        return snapshot.documents.map { mapDocumentToFlashcard(it) }
    }

    // --- PARA EL ALUMNO (Ve solo las VISIBLES de una lección) ---
    /**
     * Obtiene solo las Flashcards marcadas como visibles de una lección (uso típico para el alumno).
     */
    suspend fun getVisibleFlashcardsByLessonId(lessonId: String): List<Flashcard> {
        val snapshot = firebaseRepository.db.collection("flashcard")
            .whereEqualTo("lessonId", lessonId)
            .whereEqualTo("isVisible", true) // Filtro de visibilidad
            .get()
            .await()
        return snapshot.documents.map { mapDocumentToFlashcard(it) }
    }

    // Para el PROFESOR (Ve todo el contenido de la clase para gestionarlo)
    /** Obtiene todas las Flashcards de una clase (incluyendo invisibles, para gestión del profesor). */
    suspend fun getAllFlashcardsByClassCode(classCode: String): List<Flashcard> {
        val snapshot = firebaseRepository.db.collection("flashcard")
            .whereEqualTo("classcode", classCode) // Nota: revisa si en tu DB es 'classcode' o 'classCode'
            .get()
            .await()
        return snapshot.documents.map { mapDocumentToFlashcard(it) }
    }

    // Para el ALUMNO (Ve todo lo VISIBLE de la clase para elegir lección)
    /** Obtiene todas las Flashcards visibles de una clase (para que el alumno elija lección). */
    suspend fun getVisibleFlashcardsByClassCode(classCode: String): List<Flashcard> {
        val snapshot = firebaseRepository.db.collection("flashcard")
            .whereEqualTo("classcode", classCode)
            .whereEqualTo("isVisible", true)
            .get()
            .await()
        return snapshot.documents.map { mapDocumentToFlashcard(it) }
    }
}