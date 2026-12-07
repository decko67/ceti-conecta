package mx.ceti.conecta.data

import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

object Repositorio {

    private val db = FirebaseFirestore.getInstance()

    private const val USUARIOS = "usuarios"
    private const val AVISOS = "avisos"
    private const val REPORTES = "reportes"
    private const val CATEGORIAS = "categorias"

    // =====================================
    // USUARIOS
    // =====================================

    suspend fun registrarUsuarioSiNoExiste(usuario: FirebaseUser) {

        val correo = usuario.email?.lowercase() ?: return

        require(correo.endsWith("@ceti.mx")) {
            "Se necesita una cuenta institucional @ceti.mx"
        }

        val referencia = db.collection(USUARIOS).document(correo)
        val documento = referencia.get().await()

        if (!documento.exists()) {

            val nuevoUsuario = Usuario(
                nombre = usuario.displayName ?: "",
                correo = correo,
                rol = Usuario.ROL_ALUMNO,
                fotoUrl = usuario.photoUrl?.toString() ?: "",
                fechaRegistro = Timestamp.now(),
                activo = true
            )

            referencia.set(nuevoUsuario).await()
        }
    }

    suspend fun obtenerUsuario(correo: String): Usuario? {

        val documento = db.collection(USUARIOS)
            .document(correo.lowercase())
            .get()
            .await()

        return documento.toObject(Usuario::class.java)
    }

    fun escucharUsuario(
        correo: String,
        resultado: (Usuario?) -> Unit
    ): ListenerRegistration {

        return db.collection(USUARIOS)
            .document(correo.lowercase())
            .addSnapshotListener { documento, error ->

                if (error != null || documento == null || !documento.exists()) {
                    resultado(null)
                } else {
                    resultado(documento.toObject(Usuario::class.java))
                }
            }
    }

    suspend fun actualizarPerfil(
        correo: String,
        nombre: String,
        matricula: String,
        fotoUrl: String
    ) {

        db.collection(USUARIOS)
            .document(correo.lowercase())
            .update(
                mapOf(
                    "nombre" to nombre,
                    "matricula" to matricula,
                    "fotoUrl" to fotoUrl
                )
            )
            .await()
    }

    suspend fun obtenerUsuarios(): List<Usuario> {

        val resultado = db.collection(USUARIOS)
            .orderBy("nombre")
            .get()
            .await()

        return resultado.documents.mapNotNull {
            it.toObject(Usuario::class.java)
        }
    }

    suspend fun cambiarRolUsuario(
        correo: String,
        nuevoRol: String
    ) {

        require(
            nuevoRol in listOf(
                Usuario.ROL_ALUMNO,
                Usuario.ROL_MODERADOR,
                Usuario.ROL_ADMIN
            )
        )

        db.collection(USUARIOS)
            .document(correo.lowercase())
            .update("rol", nuevoRol)
            .await()
    }

    suspend fun cambiarEstadoUsuario(
        correo: String,
        activo: Boolean
    ) {

        db.collection(USUARIOS)
            .document(correo.lowercase())
            .update("activo", activo)
            .await()
    }

    // =====================================
    // AVISOS
    // =====================================

    suspend fun publicarAviso(aviso: Aviso): String {

        val referencia = db.collection(AVISOS).document()

        val nuevoAviso = aviso.copy(
            id = referencia.id,
            fechaPublicacion = Timestamp.now()
        )

        referencia.set(nuevoAviso).await()

        return referencia.id
    }

    suspend fun actualizarAviso(aviso: Aviso) {

        require(aviso.id.isNotBlank())

        db.collection(AVISOS)
            .document(aviso.id)
            .set(aviso)
            .await()
    }

    suspend fun eliminarAviso(id: String) {

        db.collection(AVISOS)
            .document(id)
            .delete()
            .await()
    }

    suspend fun obtenerAviso(id: String): Aviso? {

        val documento = db.collection(AVISOS)
            .document(id)
            .get()
            .await()

        return documento.toObject(Aviso::class.java)
    }

    suspend fun obtenerAvisos(): List<Aviso> {

        val resultado = db.collection(AVISOS)
            .whereEqualTo("estado", Aviso.ESTADO_PUBLICADO)
            .orderBy("fechaPublicacion", Query.Direction.DESCENDING)
            .get()
            .await()

        return resultado.documents.mapNotNull {
            it.toObject(Aviso::class.java)
        }
    }

    fun escucharAvisos(): Flow<List<Aviso>> = callbackFlow {

        val listener = db.collection(AVISOS)
            .whereEqualTo("estado", Aviso.ESTADO_PUBLICADO)
            .orderBy("fechaPublicacion", Query.Direction.DESCENDING)
            .addSnapshotListener { documentos, error ->

                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                val avisos = documentos?.documents?.mapNotNull {
                    it.toObject(Aviso::class.java)
                } ?: emptyList()

                trySend(avisos)
            }

        awaitClose {
            listener.remove()
        }
    }

    // =====================================
    // NOTIFICACIONES EN TIEMPO REAL
    // =====================================

    fun escucharNuevos(coleccion: String): Flow<DocumentSnapshot> = callbackFlow {

        require(coleccion == AVISOS || coleccion == REPORTES)

        val listener = db.collection(coleccion)
            .addSnapshotListener { documentos, error ->

                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                documentos?.documentChanges?.forEach { cambio ->

                    if (cambio.type ==
                        com.google.firebase.firestore.DocumentChange.Type.ADDED
                    ) {
                        trySend(cambio.document)
                    }
                }
            }

        awaitClose {
            listener.remove()
        }
    }

    // =====================================
    // REPORTES
    // =====================================

    suspend fun obtenerReportes(): List<Reporte> {

        val resultado = db.collection(REPORTES)
            .get()
            .await()

        return resultado.documents.mapNotNull {
            it.toObject(Reporte::class.java)
        }
    }

    // =====================================
    // CATEGORÍAS
    // =====================================

    suspend fun obtenerCategorias(): List<Categoria> {

        val resultado = db.collection(CATEGORIAS)
            .whereEqualTo("activa", true)
            .get()
            .await()

        return resultado.documents.mapNotNull {
            it.toObject(Categoria::class.java)
        }
    }

    // =====================================
    // CONVERSIONES PARA MAINACTIVITY
    // =====================================

    fun DocumentSnapshot.comoAviso(): Aviso {

        return toObject(Aviso::class.java)?.copy(id = id)
            ?: Aviso(id = id)
    }

    fun DocumentSnapshot.aReporte(): Reporte {

        return toObject(Reporte::class.java)?.copy(id = id)
            ?: Reporte(id = id)
    }
}