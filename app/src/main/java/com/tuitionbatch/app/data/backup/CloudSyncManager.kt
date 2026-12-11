package com.tuitionbatch.app.data.backup

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.tasks.Task
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.tuitionbatch.app.data.local.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

data class CloudUserProfile(
    val uid: String,
    val displayName: String,
    val email: String,
    val photoUrl: String? = null
)

class CloudSyncManager(
    private val context: Context,
    private val database: AppDatabase,
    private val scope: CoroutineScope
) {
    private var googleSignInClient: GoogleSignInClient? = null

    var currentUser by mutableStateOf<CloudUserProfile?>(null)
        private set

    var lastBackupTime by mutableStateOf(BackupManager.getLastBackupTime(context))
        private set

    var isSyncing by mutableStateOf(false)
        private set

    var onSettingsRestored: (() -> Unit)? = null

    val isFirebaseConfigured: Boolean
        get() = FirebaseApp.getApps(context).isNotEmpty() && getWebClientId().isNotEmpty()

    init {
        if (isFirebaseConfigured) {
            val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(getWebClientId())
                .requestEmail()
                .build()
            googleSignInClient = GoogleSignIn.getClient(context, gso)

            checkSilentSignIn()
            startAutoBackup()
        }
    }

    private fun getWebClientId(): String {
        val resId = context.resources.getIdentifier(
            "default_web_client_id",
            "string",
            context.packageName
        )
        return if (resId != 0) context.getString(resId) else ""
    }

    fun getSignInIntent(): Intent? = googleSignInClient?.signInIntent

    private suspend fun <T> Task<T>.awaitTask(): T = suspendCancellableCoroutine { continuation ->
        addOnSuccessListener { continuation.resume(it) }
        addOnFailureListener { continuation.resumeWithException(it) }
        addOnCanceledListener { continuation.cancel() }
    }

    private fun checkSilentSignIn() {
        val client = googleSignInClient ?: return
        val lastAccount = GoogleSignIn.getLastSignedInAccount(context)
        if (lastAccount != null) {
            scope.launch {
                syncWithFirebaseAuth(lastAccount)
                restoreFromCloud(silent = true)
            }
        } else {
            client.silentSignIn().addOnCompleteListener { task ->
                if (task.isSuccessful && task.result != null) {
                    scope.launch {
                        syncWithFirebaseAuth(task.result)
                        restoreFromCloud(silent = true)
                    }
                }
            }
        }
    }

    suspend fun handleSignInResult(
        account: GoogleSignInAccount,
        onComplete: ((Boolean, String) -> Unit)? = null
    ) {
        if (!isFirebaseConfigured) {
            withContext(Dispatchers.Main) {
                onComplete?.invoke(false, "Firebase কনফিগার করা নেই (google-services.json যোগ করুন)")
            }
            return
        }

        syncWithFirebaseAuth(account)
        restoreFromCloud(silent = true) { restored, _ ->
            if (!restored) {
                scope.launch {
                    backupToCloud(silent = true)
                }
            }
        }
        withContext(Dispatchers.Main) {
            onComplete?.invoke(true, "✅ ${account.email} দিয়ে সাইন-ইন সম্পন্ন")
        }
    }

    private suspend fun syncWithFirebaseAuth(account: GoogleSignInAccount) = withContext(Dispatchers.IO) {
        val idToken = account.idToken
        val profile: CloudUserProfile = if (!idToken.isNullOrEmpty()) {
            try {
                val credential = GoogleAuthProvider.getCredential(idToken, null)
                val authResult = FirebaseAuth.getInstance().signInWithCredential(credential).awaitTask()
                val firebaseUser = authResult.user
                CloudUserProfile(
                    uid = firebaseUser?.uid ?: account.id ?: "",
                    displayName = firebaseUser?.displayName ?: account.displayName ?: "User",
                    email = firebaseUser?.email ?: account.email ?: "",
                    photoUrl = firebaseUser?.photoUrl?.toString() ?: account.photoUrl?.toString()
                )
            } catch (_: Exception) {
                CloudUserProfile(
                    uid = account.id ?: "",
                    displayName = account.displayName ?: "User",
                    email = account.email ?: "",
                    photoUrl = account.photoUrl?.toString()
                )
            }
        } else {
            CloudUserProfile(
                uid = account.id ?: "",
                displayName = account.displayName ?: "User",
                email = account.email ?: "",
                photoUrl = account.photoUrl?.toString()
            )
        }

        withContext(Dispatchers.Main) {
            currentUser = profile
        }
    }

    suspend fun backupToCloud(
        silent: Boolean = false,
        onComplete: ((Boolean, String) -> Unit)? = null
    ) = withContext(Dispatchers.IO) {
        if (!isFirebaseConfigured) {
            if (!silent) {
                withContext(Dispatchers.Main) {
                    onComplete?.invoke(false, "Firebase কনফিগার করা নেই। লোকাল JSON ব্যাকআপ ব্যবহার করুন।")
                }
            }
            return@withContext
        }

        val user = currentUser
        if (user == null) {
            if (!silent) {
                withContext(Dispatchers.Main) {
                    onComplete?.invoke(false, "প্রথমে Google অ্যাকাউন্ট দিয়ে সাইন-ইন করুন")
                }
            }
            return@withContext
        }

        withContext(Dispatchers.Main) { isSyncing = true }

        try {
            val jsonPayload = BackupManager.exportBackupJson(context, database)
            val dataToBackup = hashMapOf(
                "app" to "TuitionBatch",
                "email" to user.email,
                "displayName" to user.displayName,
                "updatedAt" to FieldValue.serverTimestamp(),
                "tuition_backup_data" to jsonPayload
            )

            val firestore = FirebaseFirestore.getInstance()
            val firebaseUid = FirebaseAuth.getInstance().currentUser?.uid
            val docId = if (!firebaseUid.isNullOrEmpty()) firebaseUid else user.uid

            firestore.collection("tuition_users").document(docId).set(dataToBackup).awaitTask()

            if (docId != user.uid && user.uid.isNotEmpty()) {
                try {
                    firestore.collection("tuition_users").document(user.uid).set(dataToBackup).awaitTask()
                } catch (_: Exception) {}
            }

            val now = SimpleDateFormat("d/M/yyyy HH:mm", Locale.getDefault()).format(Date())
            BackupManager.setLastBackupTime(context, now)

            withContext(Dispatchers.Main) {
                lastBackupTime = now
                isSyncing = false
                if (!silent) {
                    onComplete?.invoke(true, "☁️ অনলাইন ব্যাকআপ সফল হয়েছে!")
                } else {
                    onComplete?.invoke(true, "")
                }
            }
        } catch (e: Exception) {
            val errMsg = if (e.message?.contains("permission-denied") == true) {
                "পারমিশন পাওয়া যায়নি। লোকাল JSON ব্যাকআপ ব্যবহার করুন।"
            } else {
                "ব্যাকআপ ব্যর্থ: ${e.localizedMessage ?: e.message}"
            }
            withContext(Dispatchers.Main) {
                isSyncing = false
                if (!silent) {
                    onComplete?.invoke(false, errMsg)
                }
            }
        }
    }

    suspend fun restoreFromCloud(
        silent: Boolean = false,
        onComplete: ((Boolean, String) -> Unit)? = null
    ) = withContext(Dispatchers.IO) {
        if (!isFirebaseConfigured) {
            if (!silent) {
                withContext(Dispatchers.Main) {
                    onComplete?.invoke(false, "Firebase কনফিগার করা নেই। লোকাল JSON রিস্টোর ব্যবহার করুন।")
                }
            }
            return@withContext
        }

        val user = currentUser
        if (user == null) {
            if (!silent) {
                withContext(Dispatchers.Main) {
                    onComplete?.invoke(false, "প্রথমে Google অ্যাকাউন্ট দিয়ে সাইন-ইন করুন")
                }
            }
            return@withContext
        }

        withContext(Dispatchers.Main) { isSyncing = true }

        try {
            val firestore = FirebaseFirestore.getInstance()
            val firebaseUid = FirebaseAuth.getInstance().currentUser?.uid
            val docId = if (!firebaseUid.isNullOrEmpty()) firebaseUid else user.uid

            var snapshot = firestore.collection("tuition_users").document(docId).get().awaitTask()
            if (!snapshot.exists() && docId != user.uid && user.uid.isNotEmpty()) {
                snapshot = firestore.collection("tuition_users").document(user.uid).get().awaitTask()
            }

            if (snapshot.exists() && snapshot.data != null) {
                val rawData = snapshot.getString("tuition_backup_data")
                if (!rawData.isNullOrEmpty()) {
                    val success = BackupManager.importBackupJson(context, database, rawData)
                    if (success) {
                        withContext(Dispatchers.Main) {
                            isSyncing = false
                            onSettingsRestored?.invoke()
                            onComplete?.invoke(true, "✅ ক্লাউড থেকে রিস্টোর সফল হয়েছে!")
                        }
                        return@withContext
                    }
                }
            }

            withContext(Dispatchers.Main) {
                isSyncing = false
                if (!silent) {
                    onComplete?.invoke(false, "ক্লাউডে কোনো ব্যাকআপ পাওয়া যায়নি।")
                } else {
                    onComplete?.invoke(false, "")
                }
            }
        } catch (e: Exception) {
            val errMsg = if (e.message?.contains("permission-denied") == true) {
                "পারমিশন পাওয়া যায়নি। লোকাল JSON রিস্টোর ব্যবহার করুন।"
            } else {
                "রিস্টোর ব্যর্থ: ${e.localizedMessage ?: e.message}"
            }
            withContext(Dispatchers.Main) {
                isSyncing = false
                if (!silent) {
                    onComplete?.invoke(false, errMsg)
                }
            }
        }
    }

    suspend fun signOut(onComplete: () -> Unit) = withContext(Dispatchers.IO) {
        try {
            googleSignInClient?.signOut()?.awaitTask()
            if (isFirebaseConfigured) {
                FirebaseAuth.getInstance().signOut()
            }
        } catch (_: Exception) {}

        withContext(Dispatchers.Main) {
            currentUser = null
            onComplete()
        }
    }

    private fun startAutoBackup() {
        scope.launch {
            while (isActive) {
                delay(5 * 60 * 1000L) // Every 5 minutes
                if (currentUser != null) {
                    backupToCloud(silent = true)
                }
            }
        }
    }
}
