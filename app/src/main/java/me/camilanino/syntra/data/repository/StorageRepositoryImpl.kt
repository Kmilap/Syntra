package me.camilanino.syntra.data.repository

import android.net.Uri
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageReference
import kotlinx.coroutines.tasks.await
import me.camilanino.syntra.domain.repository.StorageRepository
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementacion concreta de StorageRepository usando Firebase Storage.
 *
 * Maneja subida y eliminacion de imagenes (fotos de reportes y de perfil).
 */
@Singleton
class StorageRepositoryImpl @Inject constructor(
    private val storage: FirebaseStorage
) : StorageRepository {

    override suspend fun uploadImage(localUri: String, remotePath: String): Result<String> {
        return try {
            val uri = Uri.parse(localUri)
            val ref = storage.reference.child(remotePath)
            ref.putFile(uri).await()
            val downloadUrl = ref.downloadUrl.await().toString()
            Result.success(downloadUrl)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteImage(imageUrl: String): Result<Unit> {
        return try {
            val ref = storage.getReferenceFromUrl(imageUrl)
            ref.delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Helper interno para borrado recursivo de carpetas en Storage.
     * Usado por ReportRepositoryImpl al eliminar reportes con fotos.
     */
    suspend fun deleteFolderRecursive(folderPath: String): Result<Unit> {
        return try {
            val folderRef = storage.reference.child(folderPath)
            deleteRecursive(folderRef)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun deleteRecursive(dir: StorageReference) {
        val list = dir.listAll().await()
        for (item in list.items) {
            try {
                item.delete().await()
            } catch (_: Exception) { /* ignorar errores de items individuales */ }
        }
        for (prefix in list.prefixes) {
            deleteRecursive(prefix)
        }
    }
}