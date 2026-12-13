package com.wmods.wppenhacer.utils

/** Compare stable fork tags (v1.7.0 or 1.7.0-abcdef12) with the executing build. */
object ReleaseVersion {
    private val stableTag = Regex("""^[vV]?(\d+)\.(\d+)\.(\d+)(?:-([0-9a-fA-F]{7,40}))?$""")
    private val build = Regex("""^[vV]?(\d+)\.(\d+)\.(\d+)(-dev\.\d+)?(?: \(([0-9a-fA-F]{7,40})\))?$""")

    fun isNewer(tag: String, installed: String): Boolean {
        val release = stableTag.matchEntire(tag.trim()) ?: return false
        val current = build.matchEntire(installed.trim()) ?: return false
        for (i in 1..3) {
            val a = release.groupValues[i].toIntOrNull() ?: return false
            val b = current.groupValues[i].toIntOrNull() ?: return false
            if (a != b) return a > b
        }
        if (current.groupValues[4].isNotEmpty()) return true
        val releaseHash = release.groupValues[4]
        val currentHash = current.groupValues[5]
        if (releaseHash.isEmpty() || currentHash.isEmpty()) return false
        return !releaseHash.startsWith(currentHash, ignoreCase = true) &&
            !currentHash.startsWith(releaseHash, ignoreCase = true)
    }
}
