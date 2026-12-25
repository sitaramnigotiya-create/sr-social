package com.example.data.repository

import android.content.Context
import android.util.Log
import android.util.Patterns
import com.google.android.gms.tasks.Task
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

data class AuthUser(
    val uid: String,
    val name: String,
    val username: String,
    val email: String,
)

sealed interface AuthState {
    data object Checking : AuthState
    data object SignedOut : AuthState
    data class SignedIn(val user: AuthUser) : AuthState
}

class AuthRepository(private val appContext: Context) {

    private var authInstance: FirebaseAuth? = null
    private var firestoreInstance: FirebaseFirestore? = null
    private var initialized: Boolean = false

    val isFirebaseConfigured: Boolean
        get() = ensureInitialized()

    private fun ensureInitialized(): Boolean {
        if (initialized && authInstance != null && firestoreInstance != null) {
            return true
        }
        return try {
            val existing = FirebaseApp.getApps(appContext)
            if (existing.isEmpty()) {
                FirebaseApp.initializeApp(appContext)
            }
            if (FirebaseApp.getApps(appContext).isEmpty()) {
                false
            } else {
                authInstance = Firebase.auth
                firestoreInstance = resolveFirestoreInstance(appContext)
                initialized = true
                true
            }
        } catch (e: Exception) {
            Log.w(TAG, "Firebase initialization unavailable: ${e.javaClass.simpleName}")
            false
        }
    }

    private fun resolveFirestoreInstance(context: Context): FirebaseFirestore {
        val dbResId = context.resources.getIdentifier(
            "firestore_database_id",
            "string",
            context.packageName,
        )
        return if (dbResId != 0) {
            val dbId = context.getString(dbResId).trim()
            if (dbId.isNotEmpty() && dbId != "(default)") {
                FirebaseFirestore.getInstance(dbId)
            } else {
                Firebase.firestore
            }
        } else {
            Firebase.firestore
        }
    }

    fun currentFirebaseUser(): FirebaseUser? {
        if (!ensureInitialized()) return null
        return authInstance?.currentUser
    }

    fun addAuthStateListener(listener: (FirebaseUser?) -> Unit): (() -> Unit)? {
        if (!ensureInitialized()) return null
        val auth = authInstance ?: return null
        val authListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            listener(firebaseAuth.currentUser)
        }
        auth.addAuthStateListener(authListener)
        return { auth.removeAuthStateListener(authListener) }
    }

    suspend fun loadUserProfile(firebaseUser: FirebaseUser): AuthUser {
        val uid = firebaseUser.uid
        val email = firebaseUser.email.orEmpty()
        val fallbackName = firebaseUser.displayName?.takeIf { it.isNotBlank() }
            ?: email.substringBefore('@').ifBlank { "SR Creator" }
        val fallbackUsername = fallbackName
            .lowercase()
            .replace(Regex("[^a-z0-9._]"), "")
            .ifBlank { "sr.user" }

        if (!ensureInitialized()) {
            return AuthUser(uid = uid, name = fallbackName, username = fallbackUsername, email = email)
        }

        val db = firestoreInstance ?: return AuthUser(
            uid = uid,
            name = fallbackName,
            username = fallbackUsername,
            email = email,
        )

        return try {
            val snapshot = db.collection(USERS_COLLECTION).document(uid).get().awaitTask()
            val name = snapshot.getString("name")?.takeIf { it.isNotBlank() } ?: fallbackName
            val username = snapshot.getString("username")?.takeIf { it.isNotBlank() } ?: fallbackUsername
            val storedEmail = snapshot.getString("email")?.takeIf { it.isNotBlank() } ?: email
            AuthUser(
                uid = uid,
                name = name,
                username = username,
                email = storedEmail,
            )
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Log.w(TAG, "Could not fetch Firestore user profile: ${e.javaClass.simpleName}")
            AuthUser(
                uid = uid,
                name = fallbackName,
                username = fallbackUsername,
                email = email,
            )
        }
    }

    suspend fun signInWithEmail(email: String, password: String): Result<AuthUser> {
        val cleanEmail = email.trim()
        if (cleanEmail.isEmpty()) {
            return Result.failure(IllegalArgumentException("Please enter your email address."))
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
            return Result.failure(IllegalArgumentException("Please enter a valid email address."))
        }
        if (password.isEmpty()) {
            return Result.failure(IllegalArgumentException("Please enter your password."))
        }
        if (!ensureInitialized()) {
            return Result.failure(
                IllegalStateException(
                    "Firebase is not configured yet. Add google-services.json for com.sr.srsocial to the app/ folder and rebuild."
                )
            )
        }

        return try {
            val auth = authInstance ?: error("Firebase Auth unavailable")
            val result = auth.signInWithEmailAndPassword(cleanEmail, password).awaitTask()
            val firebaseUser = result.user
                ?: return Result.failure(IllegalStateException("Sign in succeeded but no user was returned."))
            val profile = loadUserProfile(firebaseUser)
            Result.success(profile)
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Result.failure(Exception(mapAuthError(e)))
        }
    }

    suspend fun signUpWithEmail(
        fullName: String,
        username: String,
        email: String,
        password: String,
    ): Result<AuthUser> {
        val cleanName = fullName.trim()
        val cleanUsername = username.trim().removePrefix("@").lowercase()
        val cleanEmail = email.trim()

        if (cleanName.isEmpty()) {
            return Result.failure(IllegalArgumentException("Please enter your full name."))
        }
        if (cleanUsername.isEmpty()) {
            return Result.failure(IllegalArgumentException("Please choose a username."))
        }
        if (!USERNAME_REGEX.matches(cleanUsername)) {
            return Result.failure(
                IllegalArgumentException("Username can only use letters, numbers, dots, and underscores (3–30 chars).")
            )
        }
        if (cleanEmail.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
            return Result.failure(IllegalArgumentException("Please enter a valid email address."))
        }
        if (password.length < 6) {
            return Result.failure(IllegalArgumentException("Password must be at least 6 characters."))
        }
        if (!ensureInitialized()) {
            return Result.failure(
                IllegalStateException(
                    "Firebase is not configured yet. Add google-services.json for com.sr.srsocial to the app/ folder and rebuild."
                )
            )
        }

        return try {
            val auth = authInstance ?: error("Firebase Auth unavailable")
            val db = firestoreInstance ?: error("Firestore unavailable")

            val result = auth.createUserWithEmailAndPassword(cleanEmail, password).awaitTask()
            val firebaseUser = result.user
                ?: return Result.failure(IllegalStateException("Account creation failed. Please try again."))

            val uid = firebaseUser.uid

            // Best-effort update to Firebase Auth display name
            try {
                val request = UserProfileChangeRequest.Builder()
                    .setDisplayName(cleanName)
                    .build()
                firebaseUser.updateProfile(request).awaitTask()
            } catch (ce: CancellationException) {
                throw ce
            } catch (e: Exception) {
                Log.w(TAG, "Display name update skipped: ${e.javaClass.simpleName}")
            }

            // Persist user profile record in Firestore collection "users"
            val userDocument = mapOf(
                "uid" to uid,
                "name" to cleanName,
                "username" to cleanUsername,
                "email" to cleanEmail,
                "createdAt" to FieldValue.serverTimestamp(),
            )
            db.collection(USERS_COLLECTION)
                .document(uid)
                .set(userDocument)
                .awaitTask()

            Result.success(
                AuthUser(
                    uid = uid,
                    name = cleanName,
                    username = cleanUsername,
                    email = cleanEmail,
                )
            )
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Result.failure(Exception(mapAuthError(e)))
        }
    }

    suspend fun updateCloudProfile(
        uid: String,
        displayName: String,
        username: String,
        bio: String,
        website: String,
    ) {
        if (uid.isBlank() || !ensureInitialized()) return
        val db = firestoreInstance ?: return
        val cleanName = displayName.trim()
        val cleanUsername = username.trim().removePrefix("@").lowercase()
        try {
            val updates = mapOf(
                "name" to cleanName,
                "username" to cleanUsername,
                "bio" to bio.trim(),
                "website" to website.trim(),
            )
            db.collection(USERS_COLLECTION)
                .document(uid)
                .set(updates, SetOptions.merge())
                .awaitTask()
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Log.w(TAG, "Could not sync profile update to Firestore: ${e.javaClass.simpleName}")
        }
    }

    suspend fun signOut() {
        withContext(NonCancellable) {
            if (ensureInitialized()) {
                authInstance?.signOut()
            }
        }
    }

    private fun mapAuthError(exception: Exception): String {
        return when (exception) {
            is FirebaseNetworkException ->
                "Network error. Please check your internet connection and try again."

            is FirebaseAuthException -> when (exception.errorCode) {
                "ERROR_INVALID_EMAIL" -> "That email address is not valid."
                "ERROR_WRONG_PASSWORD", "ERROR_INVALID_CREDENTIAL", "ERROR_USER_NOT_FOUND" ->
                    "Incorrect email or password. Please try again."
                "ERROR_EMAIL_ALREADY_IN_USE" ->
                    "An account with this email already exists. Try logging in instead."
                "ERROR_WEAK_PASSWORD" ->
                    "Please choose a stronger password (at least 6 characters)."
                "ERROR_USER_DISABLED" ->
                    "This account has been disabled."
                "ERROR_TOO_MANY_REQUESTS" ->
                    "Too many attempts. Please wait a moment and try again."
                "ERROR_OPERATION_NOT_ALLOWED" ->
                    "Email/Password sign-in is not enabled in Firebase Console yet."
                else -> exception.localizedMessage ?: "Authentication failed. Please try again."
            }

            is FirebaseFirestoreException -> when (exception.code) {
                FirebaseFirestoreException.Code.PERMISSION_DENIED ->
                    "Account created, but Firestore blocked saving your profile. Check Firestore security rules for collection 'users'."
                FirebaseFirestoreException.Code.UNAVAILABLE ->
                    "Could not reach Firestore. Check your internet connection."
                else -> exception.localizedMessage ?: "Failed to save profile to Firestore."
            }

            else -> exception.localizedMessage ?: "Something went wrong. Please try again."
        }
    }

    private suspend fun <T> Task<T>.awaitTask(): T = suspendCancellableCoroutine { cont ->
        addOnCompleteListener { task ->
            if (task.isSuccessful) {
                cont.resume(task.result)
            } else {
                cont.resumeWithException(task.exception ?: RuntimeException("Firebase task failed"))
            }
        }
    }

    companion object {
        private const val TAG = "AuthRepository"
        private const val USERS_COLLECTION = "users"
        private val USERNAME_REGEX = Regex("^[a-z0-9._]{3,30}$")
    }
}
