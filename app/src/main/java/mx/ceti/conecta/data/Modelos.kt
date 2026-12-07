package mx.ceti.conecta.data

import com.google.firebase.Timestamp

data class Usuario(
    val nombre: String = "",
    val correo: String = "",
    val matricula: String = "",
    val rol: String = ROL_ALUMNO,
    val fotoUrl: String = "",
    val fechaRegistro: Timestamp? = null,
    val activo: Boolean = true
) {
    fun puedePublicar(): Boolean {
        return activo && (rol == ROL_MODERADOR || rol == ROL_ADMIN)
    }

    fun esAdmin(): Boolean {
        return activo && rol == ROL_ADMIN
    }

    companion object {
        const val ROL_ALUMNO = "alumno"
        const val ROL_MODERADOR = "moderador"
        const val ROL_ADMIN = "admin"
    }
}

data class Aviso(
    val id: String = "",
    val titulo: String = "",
    val descripcion: String = "",
    val categoriaId: String = "general",
    val categoriaNombre: String = "General",
    val imagenUrl: String = "",
    val autorId: String = "",
    val autorCorreo: String = "",
    val autorNombre: String = "",
    val fechaPublicacion: Timestamp? = null,
    val fechaEvento: Timestamp? = null,
    val fechaExpiracion: Timestamp? = null,
    val estado: String = ESTADO_PUBLICADO,
    val destacado: Boolean = false,
    val importante: Boolean = false
) {
    fun esImportante(): Boolean = importante

    companion object {
        const val ESTADO_BORRADOR = "borrador"
        const val ESTADO_PUBLICADO = "publicado"
        const val ESTADO_ARCHIVADO = "archivado"
    }
}

data class Categoria(
    val id: String = "",
    val nombre: String = "",
    val descripcion: String = "",
    val activa: Boolean = true
)

data class Reporte(
    val id: String = "",
    val nombreObjeto: String = "",
    val descripcion: String = "",
    val tipo: String = "perdido",
    val lugar: String = "",
    val autorCorreo: String = "",
    val autorNombre: String = "",
    val imagenUrl: String = "",
    val fechaPublicacion: Timestamp? = null,
    val estado: String = "activo"
) {
    fun esPerdido(): Boolean = tipo == "perdido"
}