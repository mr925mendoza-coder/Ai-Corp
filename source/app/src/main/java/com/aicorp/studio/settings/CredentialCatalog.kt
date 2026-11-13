package com.aicorp.studio.settings

import com.aicorp.studio.core.CredentialMeta
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * The app-level registry of credential METADATA (id, provider, label) —
 * never secrets. It exists because the core [com.aicorp.studio.core.CredentialStore]
 * deliberately offers no enumeration: the store guards secrets; the catalog
 * remembers which credentials the user created so settings can offer them as
 * persona override choices. In the shipped app the catalog is persisted
 * alongside (non-secret) app settings; this in-memory version is the
 * reference implementation.
 */
interface CredentialCatalog {
    fun observe(): Flow<List<CredentialMeta>>
    suspend fun all(): List<CredentialMeta>
    suspend fun register(meta: CredentialMeta)
    suspend fun remove(id: String)
}

class InMemoryCredentialCatalog : CredentialCatalog {
    private val _metas = MutableStateFlow<List<CredentialMeta>>(emptyList())

    override fun observe(): Flow<List<CredentialMeta>> = _metas.asStateFlow()

    override suspend fun all(): List<CredentialMeta> = _metas.value

    override suspend fun register(meta: CredentialMeta) {
        _metas.value = _metas.value.filterNot { it.id == meta.id } + meta
    }

    override suspend fun remove(id: String) {
        _metas.value = _metas.value.filterNot { it.id == id }
    }
}
