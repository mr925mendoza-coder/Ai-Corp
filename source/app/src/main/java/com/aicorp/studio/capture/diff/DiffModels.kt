package com.aicorp.studio.capture.diff

enum class DiffType { ADDED, REMOVED, UNCHANGED }

data class DiffLine(
    val oldLineNumber: Int?,
    val newLineNumber: Int?,
    val content: String,
    val type: DiffType,
)

data class FileDiffResult(
    val filePath: String,
    val lines: List<DiffLine>,
    val additionsCount: Int,
    val deletionsCount: Int,
)
