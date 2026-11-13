package com.aicorp.studio.capture.diff

/**
 * A real line-based diff (FIX, defect 4: the draft defined only the models and
 * asserted the engine). This is a straightforward LCS dynamic-programming differ:
 * correct and readable; file sizes in handoff payloads are small. Above
 * [MAX_LCS_CELLS] it degrades to "everything removed, everything added" rather
 * than allocating an enormous table.
 */
object DiffEngine {
    private const val MAX_LCS_CELLS = 4_000_000

    fun diff(filePath: String, oldText: String, newText: String): FileDiffResult {
        val oldLines = oldText.lines()
        val newLines = newText.lines()

        if (oldLines.isEmpty() && newLines.isEmpty()) {
            return FileDiffResult(filePath, emptyList(), 0, 0)
        }
        if (oldLines.size.toLong() * newLines.size.toLong() > MAX_LCS_CELLS) {
            val lines = mutableListOf<DiffLine>()
            oldLines.forEachIndexed { i, line -> lines += DiffLine(i + 1, null, line, DiffType.REMOVED) }
            newLines.forEachIndexed { i, line -> lines += DiffLine(null, i + 1, line, DiffType.ADDED) }
            return FileDiffResult(filePath, lines, newLines.size, oldLines.size)
        }

        // lcs[i][j] = LCS length of oldLines[i..] and newLines[j..]
        val n = oldLines.size
        val m = newLines.size
        val lcs = Array(n + 1) { IntArray(m + 1) }
        for (i in n - 1 downTo 0) {
            for (j in m - 1 downTo 0) {
                lcs[i][j] = if (oldLines[i] == newLines[j]) {
                    lcs[i + 1][j + 1] + 1
                } else {
                    maxOf(lcs[i + 1][j], lcs[i][j + 1])
                }
            }
        }

        val lines = mutableListOf<DiffLine>()
        var additions = 0
        var deletions = 0
        var i = 0
        var j = 0
        while (i < n && j < m) {
            when {
                oldLines[i] == newLines[j] -> {
                    lines += DiffLine(i + 1, j + 1, oldLines[i], DiffType.UNCHANGED)
                    i++; j++
                }
                lcs[i + 1][j] >= lcs[i][j + 1] -> {
                    lines += DiffLine(i + 1, null, oldLines[i], DiffType.REMOVED)
                    deletions++; i++
                }
                else -> {
                    lines += DiffLine(null, j + 1, newLines[j], DiffType.ADDED)
                    additions++; j++
                }
            }
        }
        while (i < n) {
            lines += DiffLine(i + 1, null, oldLines[i], DiffType.REMOVED)
            deletions++; i++
        }
        while (j < m) {
            lines += DiffLine(null, j + 1, newLines[j], DiffType.ADDED)
            additions++; j++
        }
        return FileDiffResult(filePath, lines, additions, deletions)
    }
}
