package com.brightfutures.repository

import com.brightfutures.model.Conjugacion
import com.brightfutures.model.Vocabulario
import kotlinx.coroutines.tasks.await

/**
 * Repositorio para la gestión del modelo [Vocabulario].
 * Utilizado para la gestión de listas de palabras por tema.
 *
 * @property firebaseRepository Repositorio base.
 */
class VocabRepository(
    private val firebaseRepository: FirebaseRepository = FirebaseRepository()
) {
    /** Añade una nueva entrada de Vocabulario. */
    suspend fun addVocab(vocab: Vocabulario) {
        firebaseRepository.addDocument("vocabulario", vocab)
    }

    /** Actualiza una entrada de Vocabulario existente. */
    suspend fun updateVocab(id: String, vocab: Vocabulario) {
        val data = mapOf(
            "ingles" to vocab.ingles,
            "espanol" to vocab.espanol,
            "tema" to vocab.tema
        )
        firebaseRepository.updateDocument("vocabulario", id, data)
    }

    /** Elimina una entrada de Vocabulario. */
    suspend fun deleteVocab(id: String) {
        firebaseRepository.deleteDocument("vocabulario", id)
    }

    /** Obtiene todas las entradas de Vocabulario de la base de datos (uso de administrador). */
    suspend fun getAllVocabs(): List<Vocabulario> {
        val snapshot = firebaseRepository.db.collection("vocabulario").get().await()
        return snapshot.documents.map { doc ->
            Vocabulario(
                id = doc.id,
                ingles = doc.getString("ingles") ?: "",
                espanol = doc.getString("espanol") ?: "",
                tema = doc.getString("tema") ?: ""
            )
        }
    }

    /** Obtiene una entrada de Vocabulario por su ID. */
    suspend fun getVocabById(id: String): Vocabulario? {
        val doc = firebaseRepository.db.collection("vocabulario").document(id).get().await()
        return if (doc.exists()) {
            Vocabulario(
                id = doc.id,
                ingles = doc.getString("ingles") ?: "",
                espanol = doc.getString("espanol") ?: "",
                tema = doc.getString("tema") ?: ""
            )
        } else null
    }

    /** Obtiene todas las entradas de Vocabulario asociadas a un código de clase. */
    suspend fun getVocabByClassCode(classCode: String): List<Vocabulario> {
        val snapshot = firebaseRepository.db.collection("vocabulario")
            .whereEqualTo("classcode", classCode)
            .get()
            .await()

        return snapshot.documents.map { doc ->
            Vocabulario(
                id = doc.id,
                classcode = doc.getString("classcode") ?: "",
                ingles = doc.getString("ingles") ?: "",
                espanol = doc.getString("espanol") ?: "",
                tema = doc.getString("tema") ?: ""
            )
        }
    }

    /**
     * Obtiene una lista de todos los temas únicos de Vocabulario dentro de una clase,
     * útil para generar desplegables de filtros.
     *
     * @param classCode Código de la clase.
     * @return Lista ordenada de nombres de temas únicos.
     */
    suspend fun getUniqueTemasByClassCode(classCode: String): List<String> {
        val snapshot = firebaseRepository.db.collection("vocabulario")
            .whereEqualTo("classcode", classCode)
            .get()
            .await()

        // Extrae todos los 'tema' y se queda con los valores únicos y ordenados.
        return snapshot.documents
            .mapNotNull { it.getString("tema") }
            .distinct()
            .sorted()
    }

    /**
     * Obtiene el Vocabulario filtrado por código de clase y tema.
     * @param classCode Código de la clase.
     * @param tema Nombre del tema.
     * @return Lista de [Vocabulario] que coinciden con ambos filtros.
     */
    suspend fun getVocabByClassCodeAndTema(classCode: String, tema: String): List<Vocabulario> {
        val snapshot = firebaseRepository.db.collection("vocabulario")
            .whereEqualTo("classcode", classCode)
            .whereEqualTo("tema", tema) // <-- FILTRO ADICIONAL
            .get()
            .await()

        return snapshot.documents.map { doc ->
            // ... (Tu código de mapeo existente)
            Vocabulario(
                id = doc.id,
                classcode = doc.getString("classcode") ?: "",
                ingles = doc.getString("ingles") ?: "",
                espanol = doc.getString("espanol") ?: "",
                tema = doc.getString("tema") ?: ""
            )
        }
    }
}