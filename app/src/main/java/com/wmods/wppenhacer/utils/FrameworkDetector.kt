package com.wmods.wppenhacer.utils

import android.content.Context
import com.highcapable.yukihookapi.YukiHook
import org.json.JSONObject
import java.util.zip.ZipFile

/** Diagnostic only: a patched APK is not proof that the module is active. */
object FrameworkDetector {
    private const val CONFIG_PATH = "assets/lspatch/config.json"

    /** LSPatch replaces ApplicationInfo.sourceDir inside the host with its extracted original. */
    fun isLSPatchHost(sourceDir: String?): Boolean =
        sourceDir?.contains("/cache/lspatch/origin/") == true || patchMode(sourceDir) != null ||
            runCatching { YukiHook.Status.Executor.name.contains("LSPatch", ignoreCase = true) }.getOrDefault(false)

    private fun patchMode(sourceDir: String?): Boolean? = runCatching {
        if (sourceDir.isNullOrBlank()) return@runCatching null
        ZipFile(sourceDir).use { apk ->
            val entry = apk.getEntry(CONFIG_PATH) ?: return@use null
            val config = apk.getInputStream(entry).bufferedReader().use { JSONObject(it.readText()) }
            config.opt("useManager") as? Boolean
        }
    }.getOrNull()

    fun installedPatchMode(context: Context, packageName: String): Boolean? = runCatching {
        patchMode(context.packageManager.getApplicationInfo(packageName, 0).sourceDir)
    }.getOrNull()

    fun executorSummary(): String? = runCatching {
        if (!YukiHook.Status.isModuleActive) return@runCatching null
        val executor = YukiHook.Status.Executor
        "${executor.name} ${executor.version} | API ${executor.apiVersion}"
    }.getOrNull()

    fun patchSummary(context: Context, packageName: String): String? = runCatching {
        val info = context.packageManager.getApplicationInfo(packageName, 0)
        ZipFile(info.sourceDir).use { apk ->
            val entry = apk.getEntry(CONFIG_PATH) ?: return@use null
            val config = apk.getInputStream(entry).bufferedReader().use { reader ->
                JSONObject(reader.readText())
            }
            when (config.opt("useManager")) {
                true -> "LSPatch - Local / Manager Mode (APK)"
                false -> "LSPatch - Integrated Mode (APK)"
                else -> "LSPatch - mode unknown (APK)"
            }
        }
    }.getOrNull()
}
