package com.wmods.wppenhacer.utils

import android.content.Context
import com.highcapable.yukihookapi.YukiHook
import org.json.JSONObject
import java.util.zip.ZipFile

/** Diagnostic only: a patched APK is not proof that the module is active. */
object FrameworkDetector {
    private const val CONFIG_PATH = "assets/lspatch/config.json"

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
