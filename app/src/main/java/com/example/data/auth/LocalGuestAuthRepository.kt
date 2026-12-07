package com.example.data.auth

import android.content.Context
import android.util.Base64
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.UUID

private val Context.authDataStore: DataStore<Preferences> by preferencesDataStore(name = "equipvault_auth")

class LocalGuestAuthRepository(
    private val context: Context
) : AuthRepository {

    private object Keys {
        val SESSION_MODE = stringPreferencesKey("session_mode") // none | guest | authenticated
        val AUTH_UID = stringPreferencesKey("auth_uid")
        val AUTH_EMAIL = stringPreferencesKey("auth_email")
        val AUTH_NAME = stringPreferencesKey("auth_name")
        val AUTH_DEPT = stringPreferencesKey("auth_dept")
        val ACCOUNTS_JSON = stringPreferencesKey("local_accounts_json")
        val HAS_SEEN_ONBOARDING = booleanPreferencesKey("has_seen_onboarding")
    }

    override val sessionState: Flow<SessionState> = context.authDataStore.data.map { prefs ->
        when (prefs[Keys.SESSION_MODE]) {
            "guest" -> SessionState.Guest()
            "authenticated" -> {
                val uid = prefs[Keys.AUTH_UID].orEmpty()
                val email = prefs[Keys.AUTH_EMAIL].orEmpty()
                val name = prefs[Keys.AUTH_NAME].orEmpty()
                val dept = prefs[Keys.AUTH_DEPT].orEmpty()
                if (uid.isNotBlank() && email.isNotBlank()) {
                    SessionState.Authenticated(
                        uid = uid,
                        email = email,
                        displayName = name.ifBlank { email.substringBefore("@") },
                        departmentNote = dept
                    )
                } else {
                    SessionState.Unauthenticated
                }
            }
            else -> SessionState.Unauthenticated
        }
    }

    override suspend fun signIn(identifier: String, password: String): Result<SessionState> {
        val cleanIdentifier = identifier.trim().lowercase()
        if (cleanIdentifier.isBlank() || password.isBlank()) {
            return Result.failure(IllegalArgumentException("يرجى إدخال البريد الإلكتروني وكلمة المرور • Please enter email and password"))
        }

        val prefs = context.authDataStore.data.first()
        val accounts = parseAccounts(prefs[Keys.ACCOUNTS_JSON])
        val matched = accounts.firstOrNull {
            it.email.lowercase() == cleanIdentifier || it.name.lowercase() == cleanIdentifier
        } ?: return Result.failure(IllegalArgumentException("الحساب غير موجود • Account not found"))

        val candidateHash = hashPassword(password, matched.salt)
        if (candidateHash != matched.passwordHash) {
            return Result.failure(IllegalArgumentException("كلمة المرور غير صحيحة • Incorrect password"))
        }

        val session = SessionState.Authenticated(
            uid = matched.uid,
            email = matched.email,
            displayName = matched.name,
            departmentNote = matched.departmentNote
        )
        saveAuthenticatedSession(session)
        return Result.success(session)
    }

    override suspend fun register(
        name: String,
        email: String,
        password: String,
        departmentNote: String
    ): Result<SessionState> {
        val cleanName = name.trim()
        val cleanEmail = email.trim().lowercase()
        if (cleanName.isBlank()) {
            return Result.failure(IllegalArgumentException("يرجى إدخال الاسم • Please enter your name"))
        }
        if (cleanEmail.isBlank() || !cleanEmail.contains("@")) {
            return Result.failure(IllegalArgumentException("يرجى إدخال بريد إلكتروني صحيح • Please enter a valid email"))
        }
        if (password.length < 6) {
            return Result.failure(IllegalArgumentException("كلمة المرور يجب أن تكون 6 أحرف على الأقل • Password must be at least 6 characters"))
        }

        val prefs = context.authDataStore.data.first()
        val accounts = parseAccounts(prefs[Keys.ACCOUNTS_JSON]).toMutableList()
        if (accounts.any { it.email.lowercase() == cleanEmail }) {
            return Result.failure(IllegalArgumentException("البريد الإلكتروني مسجل مسبقاً • Email already registered"))
        }

        val salt = generateSalt()
        val uid = UUID.randomUUID().toString().take(12)
        val newAccount = LocalAccountRecord(
            uid = uid,
            name = cleanName,
            email = cleanEmail,
            departmentNote = departmentNote.trim(),
            salt = salt,
            passwordHash = hashPassword(password, salt)
        )
        accounts.add(newAccount)

        val session = SessionState.Authenticated(
            uid = uid,
            email = cleanEmail,
            displayName = cleanName,
            departmentNote = departmentNote.trim()
        )
        context.authDataStore.edit { mutablePrefs ->
            mutablePrefs[Keys.ACCOUNTS_JSON] = serializeAccounts(accounts)
            mutablePrefs[Keys.SESSION_MODE] = "authenticated"
            mutablePrefs[Keys.AUTH_UID] = session.uid
            mutablePrefs[Keys.AUTH_EMAIL] = session.email
            mutablePrefs[Keys.AUTH_NAME] = session.displayName
            mutablePrefs[Keys.AUTH_DEPT] = session.departmentNote
            mutablePrefs[Keys.HAS_SEEN_ONBOARDING] = true
        }
        return Result.success(session)
    }

    override suspend fun continueAsGuest(): Result<SessionState> {
        val guest = SessionState.Guest()
        context.authDataStore.edit { mutablePrefs ->
            mutablePrefs[Keys.SESSION_MODE] = "guest"
            mutablePrefs.remove(Keys.AUTH_UID)
            mutablePrefs.remove(Keys.AUTH_EMAIL)
            mutablePrefs.remove(Keys.AUTH_NAME)
            mutablePrefs.remove(Keys.AUTH_DEPT)
            mutablePrefs[Keys.HAS_SEEN_ONBOARDING] = true
        }
        return Result.success(guest)
    }

    override suspend fun linkGuestAccount(
        name: String,
        email: String,
        password: String,
        departmentNote: String
    ): Result<SessionState> = register(name, email, password, departmentNote)

    override suspend fun signOut(): Result<Unit> {
        context.authDataStore.edit { mutablePrefs ->
            mutablePrefs[Keys.SESSION_MODE] = "none"
            mutablePrefs.remove(Keys.AUTH_UID)
            mutablePrefs.remove(Keys.AUTH_EMAIL)
            mutablePrefs.remove(Keys.AUTH_NAME)
            mutablePrefs.remove(Keys.AUTH_DEPT)
        }
        return Result.success(Unit)
    }

    private suspend fun saveAuthenticatedSession(session: SessionState.Authenticated) {
        context.authDataStore.edit { mutablePrefs ->
            mutablePrefs[Keys.SESSION_MODE] = "authenticated"
            mutablePrefs[Keys.AUTH_UID] = session.uid
            mutablePrefs[Keys.AUTH_EMAIL] = session.email
            mutablePrefs[Keys.AUTH_NAME] = session.displayName
            mutablePrefs[Keys.AUTH_DEPT] = session.departmentNote
            mutablePrefs[Keys.HAS_SEEN_ONBOARDING] = true
        }
    }

    private fun generateSalt(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return Base64.encodeToString(bytes, Base64.NO_WRAP)
    }

    private fun hashPassword(password: String, salt: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val input = "$salt:$password".toByteArray(Charsets.UTF_8)
        val hashed = digest.digest(input)
        return Base64.encodeToString(hashed, Base64.NO_WRAP)
    }

    private fun parseAccounts(raw: String?): List<LocalAccountRecord> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    add(
                        LocalAccountRecord(
                            uid = obj.getString("uid"),
                            name = obj.getString("name"),
                            email = obj.getString("email"),
                            departmentNote = obj.optString("departmentNote", ""),
                            salt = obj.getString("salt"),
                            passwordHash = obj.getString("passwordHash")
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun serializeAccounts(accounts: List<LocalAccountRecord>): String {
        val array = JSONArray()
        accounts.forEach { acc ->
            array.put(
                JSONObject().apply {
                    put("uid", acc.uid)
                    put("name", acc.name)
                    put("email", acc.email)
                    put("departmentNote", acc.departmentNote)
                    put("salt", acc.salt)
                    put("passwordHash", acc.passwordHash)
                }
            )
        }
        return array.toString()
    }

    private data class LocalAccountRecord(
        val uid: String,
        val name: String,
        val email: String,
        val departmentNote: String,
        val salt: String,
        val passwordHash: String
    )
}
