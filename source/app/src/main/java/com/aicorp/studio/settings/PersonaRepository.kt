package com.aicorp.studio.settings

import com.aicorp.studio.core.PersonaConfig
import com.aicorp.studio.core.Provider
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import java.io.File

interface PersonaRepository {
    fun observe(): Flow<List<PersonaConfig>>
    suspend fun get(id: String): PersonaConfig?
    suspend fun upsert(persona: PersonaConfig)
}

class InMemoryPersonaRepository(seed: List<PersonaConfig> = aiCorpStationDefaults()) : PersonaRepository {
    private val _personas = MutableStateFlow(seed)
    override fun observe(): Flow<List<PersonaConfig>> = _personas.asStateFlow()
    override suspend fun get(id: String): PersonaConfig? = _personas.value.firstOrNull { it.id == id }
    override suspend fun upsert(persona: PersonaConfig) { _personas.value = _personas.value.filterNot { it.id == persona.id } + persona }
}

class FilePersonaRepository(private val file: File, seed: List<PersonaConfig> = aiCorpStationDefaults()) : PersonaRepository {
    private val json = Json { ignoreUnknownKeys = true; prettyPrint = true }
    private val _personas = MutableStateFlow(load(seed))
    override fun observe(): Flow<List<PersonaConfig>> = _personas.asStateFlow()
    override suspend fun get(id: String): PersonaConfig? = _personas.value.firstOrNull { it.id == id }
    override suspend fun upsert(persona: PersonaConfig) {
        _personas.value = _personas.value.filterNot { it.id == persona.id } + persona
        file.parentFile?.mkdirs(); file.writeText(json.encodeToString(_personas.value))
    }
    private fun load(seed: List<PersonaConfig>): List<PersonaConfig> = runCatching {
        if (!file.isFile) { file.parentFile?.mkdirs(); file.writeText(json.encodeToString(seed)); seed }
        else {
            val existing = json.decodeFromString<List<PersonaConfig>>(file.readText())
            existing + seed.filter { default -> existing.none { it.id == default.id } }
        }
    }.getOrDefault(seed)
}

fun aiCorpStationDefaults(): List<PersonaConfig> = listOf(
    PersonaConfig("chatgpt-coordinator", "ChatGPT — Coordinator", "Lead Architect and Coordinator: decompose goals into exact tasks, review returned work, prepare the next assignment.", Provider.OPENAI, "gpt-latest (sample — set your model)"),
    PersonaConfig("ai-superviz", "AI SuperViz — Camera Agent", "Camera-side vision specialist: talk back naturally, interpret the active camera session, and guide the user through captures.", Provider.GEMINI, "gemini-3.5-flash-lite"),
    PersonaConfig("tepeu-architect", "Tepeu — Architect Agent", "Architect and coordinator: converse with the user, shape requirements, plan the project, and dispatch assignments to the station lanes.", Provider.GEMINI, "gemini-3.5-flash-lite"),
    PersonaConfig("pony-x-mailman", "PonyX — Mailman / Messenger", "Mailman and messenger: retrieve, package, carry, and deliver files and messages between stations when listening nodes report work is ready.", Provider.GEMINI, "gemini-3.5-flash-lite"),
    PersonaConfig("gemini-builder", "Gemini — Builder", "Builder: heavy implementation, algorithmic and geometry work.", Provider.GEMINI, "gemini-flash-latest (sample — set your model)"),
    PersonaConfig("muse-refiner", "Muse — Refiner", "Refiner: final revision, tightening, and verification before the builder lane.", Provider.META, "muse-latest (sample — set your model)"),
)
