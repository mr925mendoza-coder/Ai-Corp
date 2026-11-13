package com.aicorp.studio.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.aicorp.studio.core.CredentialMeta
import com.aicorp.studio.core.CredentialStore
import com.aicorp.studio.core.PersonaSwitcher
import com.aicorp.studio.core.Provider
import com.aicorp.studio.core.Secret
import kotlinx.coroutines.launch
import java.util.UUID

/**
 * Tepeu's native chat and camera vision share one Gemini provider key. Local
 * accessibility automation and courier notification monitoring do not use it.
 */
@Suppress("UNUSED_PARAMETER")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PersonaSettingsScreen(
    credentialStore: CredentialStore,
    credentialCatalog: CredentialCatalog,
    personaRepository: PersonaRepository,
    personaSwitcher: PersonaSwitcher,
    onBackClick: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val connectedProviders by credentialStore.observeConnected().collectAsState(initial = emptySet())
    val keyOnFile = Provider.GEMINI in connectedProviders
    var key by remember { mutableStateOf("") }
    var saveStatus by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("API KEY") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(paddingValues).padding(horizontal = 16.dp),
        ) {
            item {
                SharedGeminiKeyCard(
                    keyOnFile = keyOnFile,
                    key = key,
                    onKeyChange = { key = it },
                    saveStatus = saveStatus,
                    onSave = {
                        val newKey = key.trim()
                        if (newKey.isNotBlank()) {
                            saveStatus = "Saving Gemini 3.5 Flash Lite API key…"
                            scope.launch {
                                val id = "cred_${UUID.randomUUID().toString().take(8)}"
                                val meta = CredentialMeta(
                                    id = id,
                                    provider = Provider.GEMINI,
                                    label = "Gemini API key",
                                    modelId = "gemini-3.5-flash-lite",
                                )
                                credentialStore.save(meta, Secret(newKey))
                                credentialCatalog.register(meta)
                                credentialStore.setShared(Provider.GEMINI, id)
                                key = newKey
                                saveStatus = "Saved. Tepeu uses this Gemini key for Architect chat and camera vision. Local screen automation and courier monitoring do not use it."
                            }
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun SharedGeminiKeyCard(
    keyOnFile: Boolean,
    key: String,
    onKeyChange: (String) -> Unit,
    saveStatus: String?,
    onSave: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = .45f)),
    ) {
        Column(Modifier.padding(14.dp)) {
            Text("Gemini API key", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(6.dp))
            Text(
                if (keyOnFile) {
                    "Used by Tepeu for Architect chat and camera vision. Screen automation and courier notification monitoring are local Android features. Enter a new key only to replace it."
                } else {
                    "Used by Tepeu for Architect chat and camera vision. Screen automation and courier notification monitoring are local Android features."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = key,
                onValueChange = onKeyChange,
                label = { Text("Gemini API key") },
                placeholder = { Text(if (keyOnFile) "Enter replacement key" else "Paste Gemini API key") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { onSave() }),
                modifier = Modifier.fillMaxWidth(),
            )
            if (saveStatus != null) {
                Spacer(Modifier.height(6.dp))
                Text(saveStatus, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
            }
            Spacer(Modifier.height(8.dp))
            Button(onClick = onSave, enabled = key.isNotBlank(), modifier = Modifier.fillMaxWidth()) {
                Text(if (keyOnFile) "Replace Gemini API key" else "Save Gemini API key")
            }
        }
    }
}
