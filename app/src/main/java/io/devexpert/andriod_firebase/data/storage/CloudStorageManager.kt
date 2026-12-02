package io.devexpert.andriod_firebase.data.storage

import android.net.Uri
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageReference
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.UUID

/**
 * Gestor de Firebase Storage responsable de la subida y obtención de imágenes en la nube de forma asíncrona y paralela en Dispatchers.IO.
 */
class CloudStorageManager(
    private val storage: FirebaseStorage = FirebaseStorage.getInstance()
) {
    /**
     * Sube una imagen capturada a Firebase Storage en la ruta: users/{userId}/photos/{uuid}.jpg
     * y retorna la URL pública de descarga.
     */
    suspend fun uploadPhoto(userId: String, imageUri: Uri): Result<String> = withContext(Dispatchers.IO) {
        try {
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
     * Recupera las URLs de descarga de todas las imágenes almacenadas para el usuario especificado
     * procesando las solicitudes de descarga de forma paralela en Dispatchers.IO.
     */
    suspend fun getUserPhotos(userId: String): Result<List<String>> = withContext(Dispatchers.IO) {
        try {
            val folderRef = storage.reference.child("users/$userId/photos")
            val listResult = folderRef.listAll().await()
            val urls = listResult.items.map { itemRef ->
                async { itemRef.downloadUrl.await().toString() }
            }.awaitAll()
            Result.success(urls)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
