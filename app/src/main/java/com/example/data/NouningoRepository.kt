package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class NouningoRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            throw IllegalStateException("کاربر باید پیش از دسترسی به اطلاعات ابری وارد حساب گوگل شود.")
        }
        return uid
    }

    private fun sanitizeDocumentId(raw: String): String {
        val cleaned = raw.lowercase()
            .replace(Regex("[^a-z0-9_\\-]"), "_")
            .trim('_')
            .take(80)
        return cleaned.ifBlank { "item_${System.currentTimeMillis()}" }
    }

    // --- 1. USER PROFILE & PROGRESS ---

    suspend fun ensureUserProfileExists(): Result<Unit> {
        val user = auth.currentUser ?: return Result.failure(IllegalStateException("کاربر وارد نشده است"))
        val uid = user.uid
        val path = "users/$uid"
        return try {
            val docRef = db.collection("users").document(uid)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val safeDisplayName = (user.displayName?.trim().takeIf { !it.isNullOrBlank() } ?: "زبان‌آموز Nouningo").take(60)
                val payload = mutableMapOf<String, Any?>(
                    "userId" to uid,
                    "displayName" to safeDisplayName,
                    "contactEmail" to user.email?.trim()?.take(120)?.takeIf { it.isNotBlank() },
                    "englishLevel" to "A2",
                    "learningGoal" to "تقویت مکالمه و واژگان روزمره انگلیسی",
                    "photoUrl" to user.photoUrl?.toString()?.take(500),
                    "completedLessonIds" to emptyList<String>(),
                    "savedBookIds" to emptyList<String>(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeUserProfile(): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else {
                        null
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun updateUserProfile(
        displayName: String,
        contactEmail: String,
        contactPhone: String,
        englishLevel: String,
        learningGoal: String
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val trimmedName = displayName.trim().take(60)
            require(trimmedName.isNotEmpty()) { "نام نمایشی نمی‌تواند خالی باشد." }
            val validLevel = if (englishLevel in ALLOWED_LEVELS) englishLevel else "A2"
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            val updates = mapOf<String, Any>(
                "displayName" to trimmedName,
                "contactEmail" to contactEmail.trim().take(120),
                "contactPhone" to contactPhone.trim().take(30),
                "englishLevel" to validLevel,
                "learningGoal" to learningGoal.trim().take(200),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun markLessonCompleted(lessonId: String, currentCompleted: List<String>): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val updated = (currentCompleted + lessonId).distinct().take(100)
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "completedLessonIds" to updated,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleSavedBook(bookId: String, currentSaved: List<String>): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val updated = if (bookId in currentSaved) {
                currentSaved - bookId
            } else {
                (currentSaved + bookId).distinct().take(100)
            }
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "savedBookIds" to updated,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    // --- 2. SAVED DICTIONARY WORDS SUBCOLLECTION ---

    fun observeSavedWords(): Flow<List<SavedWord>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/saved_words"
        emitAll(
            db.collection("users").document(uid).collection("saved_words")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(SavedWord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveDictionaryWord(entry: DictionaryEntry): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/saved_words"
        return try {
            val uid = requireUserId()
            val wordDocId = "word_${sanitizeDocumentId(entry.word)}"
            val docRef = db.collection("users").document(uid)
                .collection("saved_words").document(wordDocId)
            docPath = docRef.path
            val payload = mutableMapOf<String, Any?>(
                "userId" to uid,
                "word" to entry.word.trim().take(80),
                "phonetic" to entry.phonetic.trim().take(80).takeIf { it.isNotBlank() },
                "persianMeaning" to entry.persianMeaning.trim().ifBlank { entry.word }.take(300),
                "englishDefinition" to entry.englishDefinitions.firstOrNull()?.trim()?.take(500)?.takeIf { it.isNotBlank() },
                "partOfSpeech" to entry.partOfSpeech.trim().ifBlank { "noun" }.take(40),
                "createdAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteSavedWord(wordDocId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/saved_words/$wordDocId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
                .collection("saved_words").document(wordDocId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    // --- 3. COMMUNITY CHAT ROOMS ('study' & 'free') ---

    fun observeChatRoom(room: ChatRoomType): Flow<List<ChatMessage>> = flow {
        val uid = requireUserId()
        val path = "chat_rooms/${room.roomId}/messages"
        emitAll(
            db.collection("chat_rooms").document(room.roomId)
                .collection("messages")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(100)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(ChatMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .reversed()
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun sendChatMessage(
        room: ChatRoomType,
        senderName: String,
        senderLevel: String,
        text: String,
        topicTag: String?
    ): Result<Unit> {
        var docPath = "chat_rooms/${room.roomId}/messages"
        return try {
            val uid = requireUserId()
            val cleanText = text.trim().take(600)
            require(cleanText.isNotEmpty()) { "متن پیام نمی‌تواند خالی باشد." }
            val safeName = senderName.trim().ifBlank { "زبان‌آموز" }.take(60)
            val safeLevel = if (senderLevel in ALLOWED_LEVELS) senderLevel else "A2"
            val docRef = db.collection("chat_rooms").document(room.roomId)
                .collection("messages").document()
            docPath = docRef.path
            val payload = mutableMapOf<String, Any?>(
                "senderUid" to uid,
                "senderName" to safeName,
                "senderLevel" to safeLevel,
                "room" to room.roomId,
                "topicTag" to topicTag?.trim()?.take(40)?.takeIf { it.isNotBlank() },
                "text" to cleanText,
                "createdAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteChatMessage(room: ChatRoomType, messageId: String): Result<Unit> {
        var docPath = "chat_rooms/${room.roomId}/messages/$messageId"
        return try {
            requireUserId()
            val docRef = db.collection("chat_rooms").document(room.roomId)
                .collection("messages").document(messageId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    companion object {
        val ALLOWED_LEVELS = setOf("A1", "A2", "B1", "B2", "C1", "C2")
    }
}
