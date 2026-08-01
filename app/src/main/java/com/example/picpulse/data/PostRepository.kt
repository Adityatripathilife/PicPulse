package com.example.picpulse.data

import android.content.Context
import android.net.Uri
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.InputStream

class PostRepository {
    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private val client = OkHttpClient()

    // 1. Cloudinary Image Upload
    suspend fun uploadToCloudinary(context: Context, imageUri: Uri): String? = withContext(Dispatchers.IO) {
        try {
            val inputStream: InputStream? = context.contentResolver.openInputStream(imageUri)
            val bytes = inputStream?.readBytes() ?: return@withContext null

            val requestBody = MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("file", "image.jpg", bytes.toRequestBody("image/*".toMediaTypeOrNull()))
                .addFormDataPart("upload_preset", "picpulse_preset") // Aapka Preset Name (agar alag rakha tha toh replace kar lein)
                .build()

            val request = Request.Builder()
                .url("https://api.cloudinary.com/v1_1/ow63r2bf/image/upload") // Aapka Cloud Name
                .post(requestBody)
                .build()

            val response = client.newCall(request).execute()
            val responseData = response.body?.string()
            if (responseData != null) {
                val json = JSONObject(responseData)
                return@withContext json.optString("secure_url", null)
            }
            null
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    // 2. Save Post Info in Firestore Database
    suspend fun createPost(imageUrl: String, caption: String): Boolean {
        return try {
            val currentUser = auth.currentUser
            val username = currentUser?.email?.substringBefore("@") ?: "user"

            val postMap = hashMapOf(
                "username" to username,
                "imageUrl" to imageUrl,
                "caption" to caption,
                "likesCount" to 0,
                "timestamp" to System.currentTimeMillis()
            )

            firestore.collection("posts").add(postMap).await()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
    // 3. Delete Post from Firestore Database
    suspend fun deletePost(postId: String): Boolean {
        return try {
            firestore.collection("posts").document(postId).delete().await()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}