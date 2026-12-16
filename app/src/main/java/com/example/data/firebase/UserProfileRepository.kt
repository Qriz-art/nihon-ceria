package com.example.data.firebase

import android.content.Context
import androidx.annotation.Keep
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.PropertyName
import com.google.firebase.firestore.ServerTimestamp
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

@Keep
@IgnoreExtraProperties
data class UserProfile(
  @DocumentId val id: String = "",
  val userId: String = "",
  val nickname: String = "",
  val email: String? = null,
  @get:PropertyName("isPremium") val isPremium: Boolean = false,
  val premiumSince: Timestamp? = null,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

class UserProfileRepository(
  private val db: FirebaseFirestore,
  private val auth: FirebaseAuth = Firebase.auth,
) {
  constructor(context: Context) : this(
    FirebaseFirestore.getInstance(
      context.applicationContext.getString(R.string.firestore_database_id)
    )
  )

  private fun requireUserId(): String {
    return auth.currentUser?.uid
      ?: throw IllegalStateException("Pengguna harus masuk dengan Google terlebih dahulu.")
  }

  fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
    val activeUid = auth.currentUser?.uid
    if (activeUid.isNullOrBlank() || activeUid != userId) {
      throw IllegalStateException("Sesi akun Google tidak valid atau belum masuk.")
    }
    val docPath = "users/$userId"
    emitAll(
      db.collection("users")
        .document(userId)
        .snapshots()
        .map { snapshot ->
          if (snapshot.exists()) {
            snapshot.toObject(
              UserProfile::class.java,
              DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
            )
          } else {
            null
          }
        }
        .catch { error ->
          val firestoreError =
            generateSequence(error) { it.cause }
              .filterIsInstance<FirebaseFirestoreException>()
              .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val exceptionToLog = firestoreError ?: (error as? Exception)
          if (exceptionToLog != null && auth.currentUser?.uid == userId) {
            handleFirestoreError(exceptionToLog, OperationType.GET, docPath)
          }
          throw error
        }
    )
  }

  suspend fun saveNickname(userId: String, rawNickname: String, email: String?): Result<Unit> {
    val docPath = "users/$userId"
    return try {
      val activeUid = requireUserId()
      check(activeUid == userId) { "Akun Google berubah; penyimpanan dibatalkan." }

      val cleanNickname = rawNickname.trim()
      require(cleanNickname.isNotEmpty()) { "Nama panggilan tidak boleh kosong." }
      require(cleanNickname.length <= 30) { "Nama panggilan maksimal 30 karakter." }

      val cleanEmail = email?.trim()?.takeIf { it.isNotEmpty() && it.length <= 254 }
      val docRef = db.collection("users").document(userId)
      val existingSnapshot = docRef.get().await()

      if (existingSnapshot.exists()) {
        val updatePayload = buildMap<String, Any> {
          put("nickname", cleanNickname)
          if (cleanEmail != null) {
            put("email", cleanEmail)
          }
          put("updatedAt", FieldValue.serverTimestamp())
        }
        docRef.update(updatePayload).await()
      } else {
        val createPayload = buildMap<String, Any> {
          put("userId", userId)
          put("nickname", cleanNickname)
          if (cleanEmail != null) {
            put("email", cleanEmail)
          }
          put("createdAt", FieldValue.serverTimestamp())
          put("updatedAt", FieldValue.serverTimestamp())
        }
        docRef.set(createPayload).await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      val op = OperationType.WRITE
      handleFirestoreError(e, op, docPath)
      Result.failure(e)
    }
  }
}
