package io.devexpert.andriod_firebase.data.storage

import android.net.Uri
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageReference
import kotlinx.coroutines.tasks.await
import java.util.UUID

/**
 * Gestor de Firebase Storage responsable de la subida y obtención de imágenes en la nube.
 */
class CloudStorageManager(
    private val storage: FirebaseStorage = FirebaseStorage.getInstance()
) {
    /**
     * Sube una imagen capturada a Firebase Storage en la ruta: users/{userId}/photos/{uuid}.jpg
     * y retorna la URL pública de descarga.
     */
    suspend fun uploadPhoto(userId: String, imageUri: Uri): Result<String> {
        return try {
            val fileName = "${UUID.randomUUID()}.jpg"
            val ref: StorageReference = storage.reference.child("users/$userId/photos/$fileName")
            ref.putFile(imageUri).await()
            val downloadUrl = ref.downloadUrl.await().toString()
            Result.success(downloadUrl)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Recupera las URLs de descarga de todas las imágenes almacenadas para el usuario especificado.
     */
    suspend fun getUserPhotos(userId: String): Result<List<String>> {
        return try {
            val folderRef = storage.reference.child("users/$userId/photos")
            val listResult = folderRef.listAll().await()
            val urls = listResult.items.map { itemRef ->
                itemRef.downloadUrl.await().toString()
            }
            Result.success(urls)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
