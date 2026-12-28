package com.northfield.croptriage.data.cloud

import android.content.Context
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.northfield.croptriage.BuildConfig
import com.northfield.croptriage.domain.model.CloudBackupPayload
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

data class CloudAuthStatus(
    val isSignedIn: Boolean = false,
    val email: String = "",
    val uid: String = "",
    val lastSyncSummary: String = "",
)

class CropCloudSyncRepository(private val context: Context) {
    private fun firebaseReady(): Boolean = runCatching { FirebaseApp.getApps(context).isNotEmpty() }.getOrDefault(false)

    private fun getTenantAuth(): FirebaseAuth? {
        if (!firebaseReady()) return null
        return runCatching {
            FirebaseAuth.getInstance().apply {
                setTenantId(BuildConfig.FIREBASE_TENANT_ID)
            }
        }.getOrNull()
    }

    private fun getNamedFirestore(): FirebaseFirestore? {
        if (!firebaseReady()) return null
        return runCatching {
            FirebaseFirestore.getInstance(
                FirebaseApp.getInstance(),
                BuildConfig.FIRESTORE_DATABASE_ID,
            )
        }.getOrNull()
    }

    fun currentStatus(): CloudAuthStatus {
        val user = getTenantAuth()?.currentUser ?: return CloudAuthStatus()
        return CloudAuthStatus(
            isSignedIn = true,
            email = user.email ?: user.displayName ?: "Authenticated Grower",
            uid = user.uid,
        )
    }

    suspend fun signInWithGoogle(activityContext: Context): Result<CloudAuthStatus> =
        withContext(Dispatchers.IO) {
            val auth =
                getTenantAuth()
                    ?: return@withContext Result.failure(IllegalStateException("Firebase not configured."))
            val res = activityContext.resources
            val pkg = activityContext.packageName
            val clientIdRes = res.getIdentifier("default_web_client_id", "string", pkg)
            val serverClientId = if (clientIdRes != 0) activityContext.getString(clientIdRes) else ""
            if (serverClientId.isBlank()) {
                return@withContext Result.failure(
                    IllegalStateException("OAuth web client ID not yet provisioned."),
                )
            }
            return@withContext runCatching {
                val googleIdOption =
                    GetGoogleIdOption.Builder()
                        .setFilterByAuthorizedAccounts(false)
                        .setServerClientId(serverClientId)
                        .build()
                val request =
                    GetCredentialRequest.Builder()
                        .addCredentialOption(googleIdOption)
                        .build()
                val credentialManager = CredentialManager.create(activityContext)
                val result = credentialManager.getCredential(activityContext, request)
                val googleCred = GoogleIdTokenCredential.createFrom(result.credential.data)
                val firebaseCred = GoogleAuthProvider.getCredential(googleCred.idToken, null)
                val authResult = auth.signInWithCredential(firebaseCred).await()
                val user = authResult.user ?: error("Sign-in succeeded without user profile")
                CloudAuthStatus(
                    isSignedIn = true,
                    email = user.email ?: user.displayName ?: user.uid,
                    uid = user.uid,
                    lastSyncSummary = "Connected to tenant ${BuildConfig.FIREBASE_TENANT_ID}",
                )
            }
        }

    suspend fun signOut(): CloudAuthStatus =
        withContext(Dispatchers.IO) {
            getTenantAuth()?.signOut()
            runCatching {
                CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest())
            }
            CloudAuthStatus()
        }

    suspend fun pushBackup(payload: CloudBackupPayload): Result<String> =
        withContext(Dispatchers.IO) {
            val auth =
                getTenantAuth()
                    ?: return@withContext Result.failure(IllegalStateException("Firebase unavailable offline."))
            val user =
                auth.currentUser
                    ?: return@withContext Result.failure(IllegalStateException("Sign in first to sync beds."))
            val db =
                getNamedFirestore()
                    ?: return@withContext Result.failure(IllegalStateException("Named Firestore DB unavailable."))

            return@withContext runCatching {
                val userRoot = db.collection("users").document(user.uid)
                payload.beds.forEach { bed ->
                    userRoot.collection("records").document("garden_beds")
                        .collection("items").document(bed.id)
                        .set(
                            mapOf(
                                "name" to bed.name,
                                "cropName" to bed.cropName,
                                "createdAtMillis" to bed.createdAtMillis,
                            ),
                            SetOptions.merge(),
                        ).await()
                }
                payload.treatments.forEach { log ->
                    userRoot.collection("records").document("ipm_logs")
                        .collection("items").document(log.id)
                        .set(
                            mapOf(
                                "bedId" to log.bedId,
                                "cropName" to log.cropName,
                                "conditionName" to log.conditionName,
                                "inputName" to log.inputName,
                                "phiDays" to log.phiDays,
                                "safeHarvestMillis" to log.safeHarvestMillis,
                            ),
                            SetOptions.merge(),
                        ).await()
                }
                userRoot.collection("backups").document("latest")
                    .set(
                        mapOf(
                            "exportedAtMillis" to payload.exportedAtMillis,
                            "bedCount" to payload.beds.size,
                            "treatmentCount" to payload.treatments.size,
                        ),
                        SetOptions.merge(),
                    ).await()
                "Synced ${payload.beds.size} bed(s) & ${payload.treatments.size} log(s)"
            }
        }
}
