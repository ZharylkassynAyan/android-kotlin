package com.example.gamevault.data.repository

import android.util.Log
import com.example.gamevault.domain.repository.AuthRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.tasks.await

class AuthRepositoryImpl(
    private val auth: FirebaseAuth,
    private val db: FirebaseFirestore,
    private val messaging: FirebaseMessaging
) : AuthRepository {

    override val currentUserId: String?
        get() = auth.currentUser?.uid

    override suspend fun signIn(email: String, password: String) {
        auth.signInWithEmailAndPassword(email, password).await()
        saveFcmToken()
    }

    override suspend fun signUp(email: String, password: String) {
        auth.createUserWithEmailAndPassword(email, password).await()
        saveFcmToken()
    }

    override fun signOut() = auth.signOut()

    // The token is saved next to the uid: users/{uid} -> fcmToken
    private suspend fun saveFcmToken() {
        val uid = auth.currentUser?.uid ?: return
        try {
            val token = messaging.token.await()
            Log.d("GameVault", "FCM token: $token")   // copy it for the console test
            // Not awaited, so a slow network can never block the login.
            db.collection("users").document(uid)
                .set(mapOf("fcmToken" to token), SetOptions.merge())
        } catch (e: Exception) {
            // ponytail: login still works if push is unavailable (for example no Google Play services)
            Log.w("GameVault", "FCM token not saved", e)
        }
    }
}
