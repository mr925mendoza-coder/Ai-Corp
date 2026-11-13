package com.aicorp.studio.capture.handoff

import java.io.File
import java.io.IOException
import java.nio.file.AtomicMoveNotSupportedException
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.security.MessageDigest
import java.util.Base64

/** Writes a reviewed handoff as one validated transaction within the project tree. */
object HandoffFileWriter {
    private data class StagedFile(
        val target: File,
        val temporary: File,
        val content: ByteArray,
        val expectedSourceHash: String?,
        val relativePath: String,
    )

    /**
     * Validate every path and stage every payload before replacing any project file.
     * Source hashes detect edits made after dispatch. If a replacement fails,
     * previously replaced files are restored. Throws rather than returning a partial
     * list; callers must not advance task state on failure.
     */
    fun commitHandoffFiles(projectRoot: File, envelope: HandoffEnvelope): List<File> {
        if (!projectRoot.exists() && !projectRoot.mkdirs()) {
            throw IOException("Could not create project root: ${projectRoot.absolutePath}")
        }
        if (!projectRoot.isDirectory) throw IOException("Project root is not a directory")
        val root = projectRoot.canonicalFile
        val staged = mutableListOf<StagedFile>()
        val seen = mutableSetOf<String>()

        try {
            for (modifiedFile in envelope.payload.filesModified) {
                val relative = modifiedFile.path.replace('\\', '/')
                val segments = relative.split('/')
                if (relative.isBlank() || relative.startsWith('/') || Regex("^[A-Za-z]:").containsMatchIn(relative) ||
                    segments.any { it.isBlank() || it == "." || it == ".." }) {
                    throw IOException("Unsafe relative path in handoff: ${modifiedFile.path}")
                }
                if (segments.first() in setOf(".ai-governance", ".git")) {
                    throw IOException("Handoff cannot write protected project metadata: ${modifiedFile.path}")
                }
                val target = File(root, relative).canonicalFile
                val rootPath = root.path
                val targetPath = target.path
                if (targetPath != rootPath && !targetPath.startsWith(rootPath + File.separator)) {
                    throw IOException("Handoff path escapes the project root: ${modifiedFile.path}")
                }
                if (!seen.add(targetPath)) throw IOException("Duplicate target path in handoff: ${modifiedFile.path}")

                val expectedHash = envelope.payload.sourceFileHashes[relative]
                verifySourceHash(target, relative, expectedHash)
                val bytes = decodeContent(modifiedFile)
                val parent = target.parentFile ?: throw IOException("Missing target parent for ${modifiedFile.path}")
                if (!parent.exists() && !parent.mkdirs()) throw IOException("Could not create target directory for ${modifiedFile.path}")
                val checkedTarget = target.canonicalFile
                if (checkedTarget.path != rootPath && !checkedTarget.path.startsWith(rootPath + File.separator)) {
                    throw IOException("Handoff path escaped the project root during staging: ${modifiedFile.path}")
                }
                val temp = Files.createTempFile(parent.toPath(), ".${target.name}.", ".handoff.tmp").toFile()
                temp.writeBytes(bytes)
                staged += StagedFile(target, temp, bytes, expectedHash, relative)
            }
        } catch (e: Exception) {
            staged.forEach { runCatching { it.temporary.delete() } }
            if (e is IOException) throw e
            throw IOException("Could not stage handoff files", e)
        }

        val replaced = mutableListOf<Pair<StagedFile, ByteArray?>>()
        try {
            for (entry in staged) {
                if (entry.target.exists() && !entry.target.isFile) {
                    throw IOException("Target is not a regular file: ${entry.relativePath}")
                }
                verifySourceHash(entry.target, entry.relativePath, entry.expectedSourceHash)
                val prior = if (entry.target.isFile) entry.target.readBytes() else null
                try {
                    Files.move(entry.temporary.toPath(), entry.target.toPath(), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING)
                } catch (_: AtomicMoveNotSupportedException) {
                    Files.move(entry.temporary.toPath(), entry.target.toPath(), StandardCopyOption.REPLACE_EXISTING)
                }
                replaced += entry to prior
            }
            return staged.map { it.target }
        } catch (e: Exception) {
            for ((entry, prior) in replaced.asReversed()) {
                runCatching {
                    if (prior == null) Files.deleteIfExists(entry.target.toPath())
                    else Files.write(entry.target.toPath(), prior)
                }.onFailure(e::addSuppressed)
            }
            if (e is IOException) throw e
            throw IOException("Handoff file commit failed; previously replaced files were rolled back", e)
        } finally {
            staged.forEach { runCatching { it.temporary.delete() } }
        }
    }

    private fun decodeContent(file: ModifiedFile): ByteArray = try {
        val imageMarker = ";base64,"
        if (file.content.startsWith("data:image/") && imageMarker in file.content) {
            Base64.getDecoder().decode(file.content.substringAfter(imageMarker))
        } else {
            file.content.toByteArray(Charsets.UTF_8)
        }
    } catch (e: IllegalArgumentException) {
        throw IOException("Invalid encoded content for ${file.path}", e)
    }

    private fun verifySourceHash(target: File, relativePath: String, expectedHash: String?) {
        if (expectedHash == null || !target.isFile) return
        val current = try {
            if (relativePath.substringAfterLast('.', "").lowercase() in setOf("jpg", "jpeg", "png")) {
                val mime = if (relativePath.endsWith(".png", ignoreCase = true)) "image/png" else "image/jpeg"
                "data:$mime;base64,${Base64.getEncoder().encodeToString(target.readBytes())}"
            } else {
                target.readText(Charsets.UTF_8)
            }
        } catch (e: Exception) {
            throw IOException("Could not verify source file before replacement: $relativePath", e)
        }
        val actualHash = MessageDigest.getInstance("SHA-256").digest(current.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
        if (!actualHash.equals(expectedHash, ignoreCase = true)) {
            throw IOException("Source file changed after dispatch; refusing overwrite: $relativePath")
        }
    }
}
