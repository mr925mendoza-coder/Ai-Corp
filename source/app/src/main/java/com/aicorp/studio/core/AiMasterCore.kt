package com.aicorp.studio.core

// AI MASTER APP, Multi-Provider Persona Engine V1, slice 1
// Dependencies (check for current versions):
//   androidx.datastore:datastore-preferences
//   com.google.crypto.tink:tink-android
//   org.jetbrains.kotlinx:kotlinx-coroutines-android

import android.content.Context
import android.util.Base64
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.crypto.tink.Aead
import com.google.crypto.tink.KeyTemplates
import com.google.crypto.tink.RegistryConfiguration
import com.google.crypto.tink.aead.AeadConfig
import com.google.crypto.tink.integration.android.AndroidKeysetManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable

/* ---------- Providers ---------- */

@Serializable
enum class Provider(val wire: String) {
    GEMINI("gemini"), OPENAI("openai"), ANTHROPIC("anthropic"),
    // ADDED in the Ai Corp re-home (flagged in FIXES.md for Merlin's approval):
    // the approved core had no entry for Meta, so Ai Corp's Muse refiner persona
    // was not representable. Existing entries and all semantics are unchanged.
    META("meta");

    companion object {
        // Corrupted or outdated strings return null, never crash.
        fun fromWire(s: String?): Provider? = entries.firstOrNull { it.wire == s }
    }
}

/* ---------- Secrets ---------- */

/** Wraps a secret so it can't leak through logs or string templates. */
class Secret(private val value: String) {
    fun reveal(): String = value
    override fun toString(): String = "Secret(***)"
}

data class CredentialMeta(
    val id: String,
    val provider: Provider,
    val label: String,
    val modelId: String = "",
)

/* ---------- Credential store ---------- */

interface CredentialStore {
    suspend fun save(meta: CredentialMeta, secret: Secret)
    suspend fun secretFor(id: String): Secret?
    suspend fun meta(id: String): CredentialMeta?
    suspend fun delete(id: String)                       // permanent removal
    suspend fun rotate(id: String, newSecret: Secret)    // same id, new key
    suspend fun setShared(provider: Provider, credentialId: String?)
    suspend fun sharedIdFor(provider: Provider): String?
    fun observeConnected(): Flow<Set<Provider>>          // providers with a shared key
}

private val Context.credentialDataStore by preferencesDataStore("ai_master_credentials")

/** DataStore holds ciphertext only. Tink AES-GCM key is wrapped by Android Keystore. */
class KeystoreCredentialStore(context: Context) : CredentialStore {
    private val store = context.applicationContext.credentialDataStore

    private val aead: Aead by lazy {
        AeadConfig.register()
        AndroidKeysetManager.Builder()
            .withSharedPref(context.applicationContext, "ai_master_keyset", "ai_master_keyset_prefs")
            .withKeyTemplate(KeyTemplates.get("AES256_GCM"))
            .withMasterKeyUri("android-keystore://ai_master_master_key")
            .build()
            .keysetHandle
            // Pinned tink-android 1.20.0 API: getPrimitive(configuration, primitiveClass).
            .getPrimitive(RegistryConfiguration.get(), Aead::class.java)
    }

    private fun secretKey(id: String) = stringPreferencesKey("secret_$id")
    private fun metaKey(id: String) = stringPreferencesKey("meta_$id")
    private fun sharedKey(p: Provider) = stringPreferencesKey("shared_${p.wire}")

    private fun encrypt(id: String, s: Secret): String =
        Base64.encodeToString(aead.encrypt(s.reveal().toByteArray(), id.toByteArray()), Base64.NO_WRAP)

    private fun decrypt(id: String, b64: String): Secret? = try {
        Secret(String(aead.decrypt(Base64.decode(b64, Base64.NO_WRAP), id.toByteArray())))
    } catch (e: Exception) {
        null // tampered or unreadable: treat as missing, never log contents
    }

    override suspend fun save(meta: CredentialMeta, secret: Secret) {
        store.edit {
            it[secretKey(meta.id)] = encrypt(meta.id, secret)
            it[metaKey(meta.id)] = "${meta.provider.wire}\t${meta.label}\t${meta.modelId}"
        }
    }

    override suspend fun secretFor(id: String): Secret? =
        store.data.first()[secretKey(id)]?.let { decrypt(id, it) }

    override suspend fun meta(id: String): CredentialMeta? {
        val raw = store.data.first()[metaKey(id)] ?: return null
        val parts = raw.split("\t", limit = 3)
        val provider = Provider.fromWire(parts.getOrNull(0)) ?: return null
        return CredentialMeta(id, provider, parts.getOrElse(1) { "" }, parts.getOrElse(2) { "" })
    }

    override suspend fun delete(id: String) {
        store.edit { prefs ->
            prefs.remove(secretKey(id))
            prefs.remove(metaKey(id))
            // Clear any shared pointer to this credential.
            Provider.entries.forEach { p -> if (prefs[sharedKey(p)] == id) prefs.remove(sharedKey(p)) }
        }
    }

    override suspend fun rotate(id: String, newSecret: Secret) {
        store.edit { it[secretKey(id)] = encrypt(id, newSecret) }
    }

    override suspend fun setShared(provider: Provider, credentialId: String?) {
        store.edit { if (credentialId == null) it.remove(sharedKey(provider)) else it[sharedKey(provider)] = credentialId }
    }

    override suspend fun sharedIdFor(provider: Provider): String? = store.data.first()[sharedKey(provider)]

    override fun observeConnected(): Flow<Set<Provider>> =
        store.data.map { prefs -> Provider.entries.filter { prefs[sharedKey(it)] != null }.toSet() }
}

/* ---------- Personas ---------- */

@Serializable
enum class FallbackPolicy { NEVER, ASK_FIRST }  // no silent auto-fallback

@Serializable
data class PersonaConfig(
    val id: String,
    val name: String,
    val systemPrompt: String,
    val provider: Provider,
    val model: String,
    val credentialId: String? = null,           // null = inherit shared credential. Never the key itself.
    val fallback: FallbackPolicy = FallbackPolicy.ASK_FIRST,
)

/* ---------- Credential resolution (inheritance) ---------- */

sealed interface Resolution {
    data class Resolved(val credentialId: String, val secret: Secret, val inherited: Boolean) : Resolution
    data class NotConnected(val provider: Provider, val reason: String) : Resolution
}

class CredentialResolver(private val store: CredentialStore) {
    /** Order: persona override, then shared key for the SAME provider, then NotConnected. */
    suspend fun resolve(persona: PersonaConfig): Resolution {
        persona.credentialId?.let { id ->
            val meta = store.meta(id)
            val secret = store.secretFor(id)
            if (meta != null && meta.provider == persona.provider && secret != null) {
                return Resolution.Resolved(id, secret, inherited = false)
            }
            return Resolution.NotConnected(persona.provider, "Individual credential missing or wrong provider")
        }
        val sharedId = store.sharedIdFor(persona.provider)
            ?: return Resolution.NotConnected(persona.provider, "No shared credential set")
        val secret = store.secretFor(sharedId)
            ?: return Resolution.NotConnected(persona.provider, "Shared credential unreadable")
        return Resolution.Resolved(sharedId, secret, inherited = true)
    }
}

/* ---------- Provider adapters ---------- */

data class ChatMessage(val role: Role, val text: String) {
    enum class Role { SYSTEM, USER, ASSISTANT }
}

data class ChatRequest(val model: String, val systemPrompt: String, val messages: List<ChatMessage>)
data class ChatReply(val text: String, val inputTokens: Int? = null, val outputTokens: Int? = null)

sealed interface AdapterError {
    data object InvalidCredential : AdapterError
    data object RateLimited : AdapterError
    data object Network : AdapterError
    data class Other(val code: Int?) : AdapterError   // no request or response bodies here
}

class AdapterException(val error: AdapterError) : Exception(error.toString())

/** All provider quirks live inside an adapter. Never log the secret or request contents. */
interface ProviderAdapter {
    val provider: Provider
    suspend fun send(request: ChatRequest, key: Secret): ChatReply
    fun stream(request: ChatRequest, key: Secret): Flow<String>
    suspend fun listModels(key: Secret): List<String>
    suspend fun validateCredential(key: Secret): Boolean
}

class AdapterRegistry(adapters: List<ProviderAdapter>) {
    private val byProvider = adapters.associateBy { it.provider }
    fun get(provider: Provider): ProviderAdapter? = byProvider[provider]
}

/* ---------- Safe provider switching ---------- */

class PersonaSwitcher(
    private val resolver: CredentialResolver,
    private val adapters: AdapterRegistry,
) {
    /** Returns the updated persona, or null if the target provider/model is not usable. */
    suspend fun switchProvider(persona: PersonaConfig, to: Provider, model: String): PersonaConfig? {
        val adapter = adapters.get(to) ?: return null
        val candidate = persona.copy(provider = to, model = model, credentialId = null)
        val res = resolver.resolve(candidate) as? Resolution.Resolved ?: return null
        val models = runCatching { adapter.listModels(res.secret) }.getOrNull() ?: return null
        return if (model in models) candidate else null
    }
}
