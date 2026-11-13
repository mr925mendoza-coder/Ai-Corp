package com.aicorp.studio.capture.validation

import kotlinx.serialization.json.Json
import java.io.File

data class ValidationResult(
    val filePath: String,
    val isValid: Boolean,
    val errors: List<String>,
    val warnings: List<String>,
) {
    val hasIssues: Boolean get() = errors.isNotEmpty() || warnings.isNotEmpty()
}

/**
 * SMOKE CHECK ONLY — this is not a compiler and does not prove code builds.
 * It catches cheap, common breakage in returned payloads (unbalanced
 * delimiters, malformed JSON, obvious OpenSCAD slips) before review.
 * UI surfaces must label its output "Smoke check", never "build passed"
 * (Master Spec §2.12; honest-integrations rule).
 */
object HandoffValidationGate {
    private val jsonParser = Json { ignoreUnknownKeys = true }

    fun validateFiles(files: List<File>): List<ValidationResult> {
        return files.map { file ->
            val content = try {
                file.readText()
            } catch (e: Exception) {
                ""
            }
            when (file.extension.lowercase()) {
                "scad" -> validateOpenScad(file.name, content)
                "kt", "kts" -> validateKotlin(file.name, content)
                "json" -> validateJson(file.name, content)
                else -> ValidationResult(file.name, true, emptyList(), emptyList())
            }
        }
    }

    fun validateOpenScad(fileName: String, content: String): ValidationResult {
        val errors = mutableListOf<String>()
        val warnings = mutableListOf<String>()
        checkDelimiters(content, errors)
        if (content.contains("module ") && !content.contains(")")) {
            errors.add("Possible malformed OpenSCAD module definition: missing closing parenthesis.")
        }
        content.lines().forEachIndexed { index, line ->
            val trimmed = line.trim()
            val needsSemicolon = (trimmed.startsWith("cube") || trimmed.startsWith("sphere") ||
                trimmed.startsWith("cylinder") || trimmed.startsWith("translate") ||
                trimmed.startsWith("rotate") || trimmed.startsWith("union") ||
                trimmed.startsWith("difference")) &&
                !trimmed.endsWith(";") && !trimmed.endsWith("{")
            if (needsSemicolon) {
                warnings.add("Line ${index + 1}: Statement might be missing a trailing semicolon ';'.")
            }
        }
        return ValidationResult(fileName, errors.isEmpty(), errors, warnings)
    }

    fun validateKotlin(fileName: String, content: String): ValidationResult {
        val errors = mutableListOf<String>()
        val warnings = mutableListOf<String>()
        checkDelimiters(content, errors)
        if (!content.contains("package ") && !content.contains("class ") && !content.contains("object ")) {
            warnings.add("File lacks standard Kotlin package or class/object declarations.")
        }
        return ValidationResult(fileName, errors.isEmpty(), errors, warnings)
    }

    fun validateJson(fileName: String, content: String): ValidationResult {
        val errors = mutableListOf<String>()
        try {
            jsonParser.parseToJsonElement(content)
        } catch (e: Exception) {
            errors.add("Invalid JSON syntax: ${e.localizedMessage}")
        }
        return ValidationResult(fileName, errors.isEmpty(), errors, emptyList())
    }

    /** Stack-based delimiter balance check; ignores delimiters inside string literals. */
    private fun checkDelimiters(content: String, errors: MutableList<String>) {
        val stack = ArrayDeque<Char>()
        var inString = false
        var escaped = false
        for (char in content) {
            if (escaped) {
                escaped = false
                continue
            }
            if (char == '\\') {
                escaped = true
                continue
            }
            if (char == '"') {
                inString = !inString
                continue
            }
            if (inString) continue
            when (char) {
                '{', '[', '(' -> stack.addLast(char)
                '}' -> if (stack.isEmpty() || stack.removeLast() != '{') errors.add("Unbalanced brace '}' detected.")
                ']' -> if (stack.isEmpty() || stack.removeLast() != '[') errors.add("Unbalanced bracket ']' detected.")
                ')' -> if (stack.isEmpty() || stack.removeLast() != '(') errors.add("Unbalanced parenthesis ')' detected.")
            }
        }
        if (stack.isNotEmpty()) {
            errors.add("Unclosed delimiters detected at end of file.")
        }
    }
}
