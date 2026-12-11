/*
 * Copyright (c) 2026 Sergio Aragonés. All rights reserved.
 * Created by Sergio Aragonés on 6/1/2026
 */

package aragones.sergio.readercollection.data.remote

import aragones.sergio.readercollection.data.remote.model.BookResponse
import aragones.sergio.readercollection.data.remote.model.RequestStatus
import aragones.sergio.readercollection.data.remote.model.SagaResponse
import aragones.sergio.readercollection.data.remote.model.UserResponse
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.userProfileChangeRequest
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import kotlin.time.ExperimentalTime
import kotlin.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.tasks.await

class FirebaseProviderAndroid(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore,
    private val remoteConfig: FirebaseRemoteConfig,
) : FirebaseProvider {

    //region Static properties
    companion object {
        private const val PUBLIC_PROFILES_PATH = "public_profiles"
        private const val USERS_PATH = "users"
        private const val BOOKS_PATH = "books"
        private const val SAGAS_PATH = "sagas"
        private const val FRIENDS_PATH = "friends"
        private const val EMAIL_KEY = "email"
        private const val UUID_KEY = "uuid"
    }
    //endregion

    //region Public methods
    override fun getUser(): UserResponse? = auth.currentUser?.let {
        UserResponse(
            id = it.uid,
            username = it.displayName ?: "",
            email = it.email ?: "",
        )
    }

    override suspend fun signIn(email: String, password: String) {
        auth.signInWithEmailAndPassword(email, password).await()
    }

    override suspend fun signUp(email: String, password: String) {
        auth.createUserWithEmailAndPassword(email, password).await()
    }

    override suspend fun updatePassword(password: String) {
        val user = auth.currentUser ?: throw RuntimeException("User is null")
        user.updatePassword(password).await()
    }

    override suspend fun updateEmail(email: String) {
        val user = auth.currentUser ?: throw RuntimeException("User is null")
        user.verifyBeforeUpdateEmail(email).await()
    }

    override suspend fun updateDisplayName(displayName: String) {
        val user = auth.currentUser ?: throw RuntimeException("User is null")
        val profileUpdates = userProfileChangeRequest {
            this.displayName = displayName
        }
        user.updateProfile(profileUpdates).await()
    }

    override fun signOut() = auth.signOut()

    override suspend fun deleteUser() {
        auth.currentUser?.delete()?.await()
    }

    override suspend fun registerPublicProfile(username: String, userId: String) {
        firestore
            .collection(PUBLIC_PROFILES_PATH)
            .document(userId)
            .set(mapOf(UUID_KEY to userId, EMAIL_KEY to username))
            .await()
    }

    override suspend fun isPublicProfileActive(username: String): Boolean = firestore
        .collection(PUBLIC_PROFILES_PATH)
        .whereEqualTo(EMAIL_KEY, username)
        .get()
        .await()
        .documents
        .firstOrNull()
        ?.getString(EMAIL_KEY) != null

    override suspend fun deletePublicProfile(userId: String) {
        firestore
            .collection(PUBLIC_PROFILES_PATH)
            .document(userId)
            .delete()
            .await()
    }

    override suspend fun getPublicUsers(username: String, userId: String): List<UserResponse> {
        val result = firestore
            .collection(PUBLIC_PROFILES_PATH)
            .get()
            .await()
            .documents

        return result.mapNotNull {
            val uuid = it.getString(UUID_KEY)
            val email = it.getString(EMAIL_KEY)
            if (uuid != null &&
                email != null &&
                uuid != userId &&
                email.contains(username, true)
            ) {
                UserResponse(
                    id = uuid,
                    username = email.split("@").first(),
                    status = RequestStatus.PENDING_FRIEND,
                )
            } else {
                null
            }
        }
    }

    override suspend fun getFriends(userId: String): List<UserResponse> = firestore
        .collection(USERS_PATH)
        .document(userId)
        .collection(FRIENDS_PATH)
        .get()
        .await()
        .toObjects(UserResponse::class.java)

    override suspend fun getFriend(userId: String, friendId: String): UserResponse? = firestore
        .collection(USERS_PATH)
        .document(userId)
        .collection(FRIENDS_PATH)
        .document(friendId)
        .get()
        .await()
        .toObject(UserResponse::class.java)

    override suspend fun requestFriendship(user: UserResponse, friend: UserResponse) {
        val batch = firestore.batch()

        val userRef = firestore
            .collection(USERS_PATH)
            .document(user.id)
            .collection(FRIENDS_PATH)
            .document(friend.id)
        val userData = mapOf(
            "id" to friend.id,
            "username" to friend.username,
            "status" to friend.status,
        )
        batch.set(userRef, userData)

        val friendRef = firestore
            .collection(USERS_PATH)
            .document(friend.id)
            .collection(FRIENDS_PATH)
            .document(user.id)
        val friendData = mapOf(
            "id" to user.id,
            "username" to user.username,
            "status" to user.status,
        )
        batch.set(friendRef, friendData)

        batch.commit().await()
    }

    override suspend fun acceptFriendRequest(userId: String, friendId: String) {
        val userRef = firestore
            .collection(USERS_PATH)
            .document(userId)
            .collection(FRIENDS_PATH)
            .document(friendId)

        val friendRef = firestore
            .collection(USERS_PATH)
            .document(friendId)
            .collection(FRIENDS_PATH)
            .document(userId)

        val batch = firestore.batch()

        batch.update(userRef, "status", RequestStatus.APPROVED)
        batch.update(friendRef, "status", RequestStatus.APPROVED)

        batch.commit().await()
    }

    override suspend fun rejectFriendRequest(userId: String, friendId: String) {
        val userRef = firestore
            .collection(USERS_PATH)
            .document(userId)
            .collection(FRIENDS_PATH)
            .document(friendId)

        val friendRef = firestore
            .collection(USERS_PATH)
            .document(friendId)
            .collection(FRIENDS_PATH)
            .document(userId)

        val batch = firestore.batch()

        batch.delete(userRef)
        batch.update(friendRef, "status", RequestStatus.REJECTED)

        batch.commit().await()
    }

    override suspend fun deleteFriendship(userId: String, friendId: String) {
        val userRef = firestore
            .collection(USERS_PATH)
            .document(userId)
            .collection(FRIENDS_PATH)
            .document(friendId)

        val friendRef = firestore
            .collection(USERS_PATH)
            .document(friendId)
            .collection(FRIENDS_PATH)
            .document(userId)

        val batch = firestore.batch()

        batch.delete(userRef)
        batch.delete(friendRef)

        batch.commit().await()
    }

    override suspend fun deleteFriends(userId: String) {
        val batch = firestore.batch()
        val usersRef = firestore
            .collection(USERS_PATH)
        val friends = usersRef
            .document(userId)
            .collection(FRIENDS_PATH)
            .get()
            .await()
        friends.documents.forEach {
            val friendRef = usersRef
                .document(it.id)
                .collection(FRIENDS_PATH)
                .document(userId)
            batch.delete(friendRef)
            batch.delete(it.reference)
        }
        batch.commit().await()
    }

    override suspend fun deleteUserFromDatabase(userId: String) {
        firestore
            .collection(USERS_PATH)
            .document(userId)
            .delete()
            .await()
    }

    override fun getBooks(userId: String): Flow<List<Pair<String, Map<String, Any?>>>> = flow {
        emit(
            firestore
                .collection(USERS_PATH)
                .document(userId)
                .collection(BOOKS_PATH)
                .get()
                .await()
                .map { it.id to it.toMap() },
        )
    }

    override suspend fun getBook(userId: String, bookId: String): Map<String, Any?> = firestore
        .collection(USERS_PATH)
        .document(userId)
        .collection(BOOKS_PATH)
        .document(bookId)
        .get()
        .await()
        .toMap()

    @OptIn(ExperimentalTime::class)
    override suspend fun syncBooks(
        uuid: String,
        booksToSave: List<BookResponse>,
        booksToRemove: List<BookResponse>,
    ) {
        val batch = firestore.batch()
        val userRef = firestore
            .collection(USERS_PATH)
            .document(uuid)
        val booksRef = userRef
            .collection(BOOKS_PATH)

        booksToSave.forEach { book ->
            val docRef = booksRef.document(book.id)
            val values = book.toMap().toMutableMap()
            values["publishedDate"] = (values["publishedDate"] as? Instant)?.toTimestamp()
            values["readingDate"] = (values["readingDate"] as? Instant)?.toTimestamp()
            batch.set(docRef, values)
        }

        booksToRemove.forEach { book ->
            val docRef = booksRef.document(book.id)
            batch.delete(docRef)
        }

        batch.set(userRef, mapOf("lastUpdated" to FieldValue.serverTimestamp()), SetOptions.merge())

        batch.commit().await()
    }

    override suspend fun deleteBooks(userId: String) {
        val batch = firestore.batch()
        val userRef = firestore
            .collection(USERS_PATH)
            .document(userId)
        val books = userRef
            .collection(BOOKS_PATH)
            .get()
            .await()
        books.documents.forEach {
            batch.delete(it.reference)
        }
        batch.set(userRef, mapOf("lastUpdated" to FieldValue.serverTimestamp()), SetOptions.merge())
        batch.commit().await()
    }

    override fun getSagas(userId: String): Flow<List<Pair<String, Map<String, Any?>>>> = flow {
        emit(
            firestore
                .collection(USERS_PATH)
                .document(userId)
                .collection(SAGAS_PATH)
                .get()
                .await()
                .map { it.id to it.data },
        )
    }

    override suspend fun syncSagas(
        uuid: String,
        sagasToSave: List<SagaResponse>,
        sagasToRemove: List<SagaResponse>,
    ) {
        val batch = firestore.batch()
        val userRef = firestore
            .collection(USERS_PATH)
            .document(uuid)
        val sagasRef = userRef
            .collection(SAGAS_PATH)

        sagasToSave.forEach { saga ->
            val docRef = sagasRef.document(saga.id)
            val values = saga.toMap()
            batch.set(docRef, values)
        }

        sagasToRemove.forEach { saga ->
            val docRef = sagasRef.document(saga.id)
            batch.delete(docRef)
        }

        batch.set(userRef, mapOf("lastUpdated" to FieldValue.serverTimestamp()), SetOptions.merge())

        batch.commit().await()
    }

    override suspend fun deleteSagas(userId: String) {
        val batch = firestore.batch()
        val userRef = firestore
            .collection(USERS_PATH)
            .document(userId)
        val sagas = userRef
            .collection(SAGAS_PATH)
            .get()
            .await()
        sagas.documents.forEach {
            batch.delete(it.reference)
        }
        batch.set(userRef, mapOf("lastUpdated" to FieldValue.serverTimestamp()), SetOptions.merge())
        batch.commit().await()
    }

    override suspend fun getLastUpdated(userId: String): Any? = firestore
        .collection(USERS_PATH)
        .document(userId)
        .get()
        .await()
        .getTimestamp("lastUpdated")
        .toInstant()

    override fun fetchRemoteConfigString(key: String, onCompletion: (String) -> Unit) {
        onCompletion(remoteConfig.getString(key))

        remoteConfig.fetchAndActivate().addOnCompleteListener {
            onCompletion(remoteConfig.getString(key))
        }
    }

    override suspend fun getRemoteConfigString(key: String): String {
        try {
            remoteConfig.fetch(0)
            remoteConfig.activate().await()
        } catch (_: Exception) {
        }
        return remoteConfig.getString(key)
    }
    //endregion

    //region Private methods
    @OptIn(ExperimentalTime::class)
    private fun DocumentSnapshot.toMap(): Map<String, Any?> = mapOf(
        "title" to getString("title"),
        "subtitle" to getString("subtitle"),
        "authors" to get("authors"),
        "publisher" to getString("publisher"),
        "publishedDate" to (get("publishedDate") as? Timestamp).toInstant(),
        "readingDate" to (get("readingDate") as? Timestamp).toInstant(),
        "description" to getString("description"),
        "summary" to getString("summary"),
        "isbn" to getString("isbn"),
        "pageCount" to get("pageCount"),
        "categories" to get("categories"),
        "averageRating" to getDouble("averageRating"),
        "ratingsCount" to get("ratingsCount"),
        "rating" to getDouble("rating"),
        "thumbnail" to getString("thumbnail"),
        "image" to getString("image"),
        "format" to getString("format"),
        "language" to getString("language"),
        "state" to getString("state"),
        "priority" to get("priority"),
        "sagaId" to getString("sagaId"),
        "sagaPosition" to get("sagaPosition"),
    )

    @OptIn(ExperimentalTime::class)
    private fun Timestamp?.toInstant(): Instant? = this?.let {
        Instant.fromEpochSeconds(it.seconds, it.nanoseconds)
    }

    @OptIn(ExperimentalTime::class)
    private fun Instant?.toTimestamp(): Timestamp? = this?.let {
        Timestamp(it.epochSeconds, it.nanosecondsOfSecond)
    }
    //endregion
}