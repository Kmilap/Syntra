package me.camilanino.syntra.domain.repository

/**
 * Contrato del repositorio de almacenamiento de archivos.
 *
 * Abstrae la subida y descarga de imagenes (evidencia fotografica de
 * reportes, fotos de perfil) sin atar el dominio a Firebase Storage.
 */
interface StorageRepository {

    /**
     * Sube una imagen al almacenamiento remoto.
     *
     * @param localUri URI local del archivo a subir.
     * @param remotePath Ruta destino en el storage remoto.
     * @return URL publica de descarga de la imagen subida.
     */
    suspend fun uploadImage(localUri: String, remotePath: String): Result<String>

    /** Elimina una imagen del almacenamiento remoto por su URL. */
    suspend fun deleteImage(imageUrl: String): Result<Unit>
}
