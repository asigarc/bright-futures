package com.brightfutures.repository

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

/**
 * Repositorio base que encapsula las operaciones fundamentales de la base de datos Firestore (CRUD).
 * Todas las demás clases de repositorio utilizan esta clase para interactuar con Firebase.
 *
 * @property db Instancia de FirebaseFirestore.
 */
class FirebaseRepository(
    val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    /**
     * Añade un nuevo documento a una colección específica.
     * Utiliza la función add() de Firestore, generando un ID automáticamente.
     *
     * @param collection Nombre de la colección de destino (ej: "user", "quiz").
     * @param data Objeto de datos (Data Class o Map) a almacenar.
     * @throws Exception Si la operación de base de datos falla.
     */
    suspend fun <T> addDocument(collection: String, data: T) {
        db.collection(collection).add(data!!).await()
    }

    /**
     * Actualiza campos específicos de un documento ya existente.
     *
     * @param collection Nombre de la colección.
     * @param id ID del documento a actualizar.
     * @param data Mapa que contiene los pares clave-valor (campo: valor) a modificar.
     * @throws Exception Si el documento no existe o la operación falla.
     */
    suspend fun updateDocument(collection: String, id: String, data: Map<String, Any>) {
        db.collection(collection).document(id).update(data).await()
    }

    /**
     * Borra un documento de una colección específica utilizando su ID.
     *
     * @param collection Nombre de la colección.
     * @param id ID del documento a borrar.
     * @throws Exception Si la operación de borrado falla.
     */
    suspend fun deleteDocument(collection: String, id: String) {
        db.collection(collection).document(id).delete().await()
    }
}