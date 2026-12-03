package com.brightfutures.repository

import com.brightfutures.model.GameRecord
import com.brightfutures.model.Usuario
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

/**
 * Repositorio encargado de todas las operaciones relacionadas con la gestión de usuarios,
 * autenticación, puntos, monedas y administración de profesores.
 *
 * @property firebaseRepository Repositorio base para operaciones CRUD genéricas.
 */
class UserRepositoy(
    private val firebaseRepository: FirebaseRepository = FirebaseRepository()
) {
    private val db = FirebaseFirestore.getInstance()

    // -----------------------------------------------------------
    // GESTIÓN DE USUARIOS BÁSICA
    // -----------------------------------------------------------

    /** Añade un nuevo usuario a la colección "user". */
    suspend fun addUser(user: Usuario) {
        firebaseRepository.addDocument("user", user)
    }

    /**
     * Verifica si un nombre de usuario ya existe en la base de datos.
     * @param username El nombre de usuario a buscar.
     * @return `true` si el usuario existe, `false` en caso contrario.
     */
    suspend fun userExists(username: String): Boolean {
        val querySnapshot = db.collection("user").whereEqualTo("nombre", username).get().await()
        return !querySnapshot.isEmpty
    }

    /**
     * Valida el inicio de sesión de un alumno usando su nombre y código de clase.
     * Si el código es válido, actualiza el campo `classCode` del usuario.
     *
     * @param username Nombre del alumno.
     * @param classCode Código de la clase.
     * @return El objeto [Usuario] si el login es exitoso y el código es válido, o `null` si falla.
     */
    suspend fun validateAlumnoUserLogin(username: String, classCode: String): Usuario? {
        val codeQuery = db.collection("codigos").whereEqualTo("codigo", classCode).get().await()
        if (codeQuery.isEmpty) return null

        val userQuery = db.collection("user").whereEqualTo("nombre", username).get().await()
        if (userQuery.isEmpty) return null

        val userDoc = userQuery.documents.first()
        db.collection("user").document(userDoc.id).update("classCode", classCode).await()

        val usuarioObj = userDoc.toObject(Usuario::class.java)
        return usuarioObj?.copy(classCode = classCode, id = userDoc.id)
    }

    /**
     * Obtiene el objeto [Usuario] completo a partir de un nombre de usuario.
     * Se realiza una lectura manual del campo `isApproved` para asegurar la correcta deserialización.
     *
     * @param username El nombre de usuario.
     * @return El objeto [Usuario] con el ID del documento, o `null` si no se encuentra.
     */
    suspend fun getUserByUsername(username: String): Usuario? {
        return try {
            val querySnapshot = db.collection("user").whereEqualTo("nombre", username).get().await()
            if (querySnapshot.isEmpty) null
            else {
                val doc = querySnapshot.documents.first()
                val usuario = doc.toObject(Usuario::class.java)

                // LEEMOS MANUALMENTE EL BOOLEANO PARA EVITAR ERRORES DE MAPEO
                val aprobadoReal = doc.getBoolean("isApproved") ?: false

                usuario?.copy(id = doc.id, isApproved = aprobadoReal)
            }
        } catch (e: Exception) { null }
    }

    // -----------------------------------------------------------
    // FUNCIONES DE ADMIN (CORREGIDAS)
    // -----------------------------------------------------------

    // 1. Obtener solicitudes pendientes
    /**
     * Obtiene una lista de profesores que han solicitado acceso pero aún no han sido aprobados
     * (donde `rol` es "profesor" e `isApproved` es `false`).
     */
    suspend fun getPendingProfessors(): List<Usuario> {
        val snapshot = db.collection("user")
            .whereEqualTo("rol", "profesor")
            .get()
            .await()

        return snapshot.documents.mapNotNull { doc ->
            val user = doc.toObject(Usuario::class.java)
            // FORZAMOS LA LECTURA DEL CAMPO isApproved
            val realApproval = doc.getBoolean("isApproved") ?: false

            user?.copy(id = doc.id, isApproved = realApproval)
        }.filter { !it.isApproved } // Filtramos en memoria los que siguen en false
    }

    // 2. Obtener profesores activos
    /**
     * Obtiene una lista de profesores activos (donde `rol` es "profesor" e `isApproved` es `true`).
     */
    suspend fun getActiveProfessors(): List<Usuario> {
        val snapshot = db.collection("user")
            .whereEqualTo("rol", "profesor")
            .get()
            .await()

        return snapshot.documents.mapNotNull { doc ->
            val user = doc.toObject(Usuario::class.java)
            // FORZAMOS LA LECTURA DEL CAMPO isApproved
            val realApproval = doc.getBoolean("isApproved") ?: false

            user?.copy(id = doc.id, isApproved = realApproval)
        }.filter { it.isApproved } // Filtramos en memoria los que están en true
    }

    // 3. Aprobar profesor
    /**
     * Aprueba la cuenta de un usuario (profesor), estableciendo `isApproved` a `true`.
     * @param userId ID del documento del usuario a aprobar.
     */
    suspend fun approveUser(userId: String) {
        if (userId.isNotEmpty()) {
            // Nos aseguramos de escribir exactamente "isApproved"
            db.collection("user").document(userId).update("isApproved", true).await()
        }
    }

    // 4. Borrar usuario
    /**
     * Elimina un usuario de la base de datos por su ID de documento.
     * @param userId ID del documento del usuario a borrar.
     */
    suspend fun deleteUserById(userId: String) {
        if (userId.isNotEmpty()) {
            db.collection("user").document(userId).delete().await()
        }
    }

    // -----------------------------------------------------------
    // GESTIÓN DE PUNTOS
    // -----------------------------------------------------------

    /**
     * Añade puntos a un usuario en una clase específica, actualizando el mapa `puntosPorClase`.
     * Si la clave de clase no existe, la inicializa.
     *
     * @param username Nombre del usuario.
     * @param pointsToAdd Puntos a sumar.
     * @param classCode Código de la clase donde se aplican los puntos.
     */
    suspend fun addPoints(username: String, pointsToAdd: Int, classCode: String) {
        try {
            val query = db.collection("user").whereEqualTo("nombre", username).get().await()
            if (!query.isEmpty) {
                val doc = query.documents[0]
                @Suppress("UNCHECKED_CAST")
                val puntosMap = doc.get("puntosPorClase") as? Map<String, Long> ?: emptyMap()
                val updatedMap = puntosMap.toMutableMap()
                updatedMap[classCode] = (updatedMap[classCode] ?: 0) + pointsToAdd.toLong()
                db.collection("user").document(doc.id).update("puntosPorClase", updatedMap).await()
            }
        } catch (e: Exception) { e.printStackTrace() }
    }

    /**
     * Establece una cantidad de puntos exacta para un usuario en una clase específica.
     *
     * @param username Nombre del usuario.
     * @param points Cantidad total de puntos a establecer.
     * @param classCode Código de la clase.
     */
    suspend fun updateUserPointsDirectly(username: String, points: Int, classCode: String) {
        val query = db.collection("user").whereEqualTo("nombre", username).get().await()
        if (!query.isEmpty) {
            val doc = query.documents[0]
            @Suppress("UNCHECKED_CAST")
            val puntosMap = doc.get("puntosPorClase") as? Map<String, Long> ?: emptyMap()
            val updatedMap = puntosMap.toMutableMap()
            updatedMap[classCode] = points.toLong()
            db.collection("user").document(doc.id).update("puntosPorClase", updatedMap).await()
        }
    }

    /**
     * Reinicia a 0 la puntuación de todos los alumnos de una clase específica.
     * Utiliza un Batch para realizar múltiples escrituras de manera atómica.
     *
     * @param classCode El código de la clase cuyos puntos deben ser reseteados.
     */
    suspend fun resetClassPoints(classCode: String) {
        val snapshot = firebaseRepository.db.collection("user").whereEqualTo("classCode", classCode).get().await()
        val batch = firebaseRepository.db.batch()
        snapshot.documents.forEach { doc ->
            val userRef = firebaseRepository.db.collection("user").document(doc.id)
            @Suppress("UNCHECKED_CAST")
            val puntosMap = doc.get("puntosPorClase") as? Map<String, Long> ?: emptyMap()
            val updatedMap = puntosMap.toMutableMap()
            // Reset incondicional para esa clase
            updatedMap[classCode] = 0L
            batch.update(userRef, "puntosPorClase", updatedMap)
        }
        batch.commit().await()
    }

    // -----------------------------------------------------------
    // GESTIÓN DE MONEDAS
    // -----------------------------------------------------------

    /**
     * Modifica el total de monedas de un usuario, asegurando que el total no sea negativo.
     * @param username Nombre del usuario.
     * @param amount Cantidad a añadir (puede ser negativa para restar, ej: coste de pistas).
     */
    suspend fun updateCoins(username: String, amount: Int) {
        try {
            val query = db.collection("user").whereEqualTo("nombre", username).get().await()
            if (!query.isEmpty) {
                val doc = query.documents[0]
                val current = doc.getLong("monedas")?.toInt() ?: 0
                val newTotal = (current + amount).coerceAtLeast(0)
                db.collection("user").document(doc.id).update("monedas", newTotal).await()
            }
        } catch (e: Exception) { e.printStackTrace() }
    }

    /**
     * Establece la cantidad de monedas de un usuario directamente a un valor fijo.
     * @param username Nombre del usuario.
     * @param coins Cantidad total de monedas a establecer.
     */
    suspend fun setUserCoinsDirectly(username: String, coins: Int) {
        val query = db.collection("user").whereEqualTo("nombre", username).get().await()
        if (!query.isEmpty) {
            val doc = query.documents[0]
            db.collection("user").document(doc.id).update("monedas", coins).await()
        }
    }

    /**
     * Obtiene la cantidad actual de monedas de un usuario.
     * @param username Nombre del usuario.
     * @return El total de monedas, o 0 si el usuario no existe.
     */
    suspend fun getUserCoins(username: String): Int {
        val query = db.collection("user").whereEqualTo("nombre", username).get().await()
        return if (!query.isEmpty) query.documents[0].getLong("monedas")?.toInt() ?: 0 else 0
    }

    // -----------------------------------------------------------
    // LISTADOS Y OTROS
    // -----------------------------------------------------------

    /**
     * Añade un nuevo código de clase, asociándolo a un propietario (profesor/admin).
     */
    suspend fun addClassCode(code: String, owner: String) {
        val data = mapOf(
            "codigo" to code,
            "owner" to owner
        )
        db.collection("codigos").add(data).await()
    }

    /** Obtiene todos los códigos de clase creados por un propietario específico. */
    suspend fun getClassCodesByOwner(owner: String): List<String> {
        val snapshot = db.collection("codigos")
            .whereEqualTo("owner", owner) // Solo las mías
            .get()
            .await()
        return snapshot.documents.mapNotNull { it.getString("codigo") }
    }

    /** Obtiene una lista de todos los códigos de clase existentes. */
    suspend fun getAllClassCodes(): List<String> {
        val snapshot = db.collection("codigos").get().await()
        return snapshot.documents.mapNotNull { it.getString("codigo") }
    }

    /**
     * Elimina un usuario por su nombre.
     * Nota: Esta función es menos eficiente que [deleteUserById] ya que requiere una consulta previa.
     * @param username Nombre del usuario a borrar.
     */
    suspend fun deleteUser(username: String) {
        val query = db.collection("user").whereEqualTo("nombre", username).get().await()
        for (doc in query.documents) db.collection("user").document(doc.id).delete().await()
    }

    /**
     * Obtiene la lista de todos los alumnos de una clase específica, mapeando correctamente
     * sus puntos y ordenándolos de forma descendente (para el Ranking).
     *
     * @param classCode El código de la clase.
     * @return Lista de [Usuario] ordenada por puntos.
     */
    suspend fun getUsersByClassCode(classCode: String): List<Usuario> {
        val snapshot = firebaseRepository.db.collection("user")
            .whereEqualTo("classCode", classCode)
            .get()
            .await()

        return snapshot.documents.mapNotNull { doc ->
            @Suppress("UNCHECKED_CAST")
            val puntosMap = doc.get("puntosPorClase") as? Map<String, Long> ?: emptyMap()
            val puntosPorClase = puntosMap.mapValues { it.value.toInt() }

            val puntos = puntosPorClase[classCode] ?: 0
            val monedas = doc.getLong("monedas")?.toInt() ?: 0

            Usuario(
                id = doc.id,
                nombre = doc.getString("nombre") ?: "",
                puntos = puntos,
                monedas = monedas,
                puntosPorClase = puntosPorClase,
                classCode = doc.getString("classCode") ?: "",
                rol = doc.getString("rol") ?: "alumno"
            )
        }.sortedByDescending { it.puntos }
    }

    // -----------------------------------------------------------
    // HISTORIAL JUEGOS
    // -----------------------------------------------------------

    /**
     * Guarda un registro completo de un juego terminado en la colección "game_history".
     * @param record El objeto [GameRecord] a guardar.
     */
    suspend fun saveGameRecord(record: GameRecord) {
        firebaseRepository.addDocument("game_history", record)
    }

    /**
     * Recupera el historial de todos los juegos completados por un alumno.
     * @param studentId ID del alumno.
     * @return Lista de [GameRecord]s.
     */
    suspend fun getGameHistoryByStudent(studentId: String): List<GameRecord> {
        val snapshot = db.collection("game_history")
            .whereEqualTo("studentId", studentId)
            //.orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .get()
            .await()
        return snapshot.toObjects(GameRecord::class.java)
    }
}