package com.wmods.wppenhacer.utils

import android.content.Context
import android.net.Uri
import android.util.Log
import com.wmods.wppenhacer.BuildConfig

/** Per-target pause request; only consulted by an integrated host at process startup. */
object IntegratedPause {
    const val METHOD_GET_PAUSE = "getIntegratedPause"
    const val KEY_PAUSED = "paused"
    private const val SETTINGS = "wae_integrated_pause"
    private const val HOST_CACHE = "wae_integrated_pause_runtime"
    private const val TAG = "WAE-IntegratedPause"

    fun isTarget(pkg: String): Boolean = pkg == "com.whatsapp" || pkg == "com.whatsapp.w4b"
    fun desired(context: Context, pkg: String): Boolean =
        context.getSharedPreferences(SETTINGS, Context.MODE_PRIVATE).getBoolean(pkg, false)

    fun setDesired(context: Context, pkg: String, paused: Boolean): Boolean {
        require(isTarget(pkg))
        return context.getSharedPreferences(SETTINGS, Context.MODE_PRIVATE)
            .edit().putBoolean(pkg, paused).commit()
    }

    @Volatile private var startupPaused: Boolean? = null
    @Volatile var decisionSource: String = "not_read"
        private set

    /** Unknown before initialization: functional early hooks must not run yet. */
    fun hostAllowsHooks(): Boolean = startupPaused == false
    // Resource setup before Application.attach is plumbing required by existing builds.
    fun hostAllowsResources(): Boolean = startupPaused != true

    @Synchronized
    fun prepareHost(context: Context): Boolean {
        startupPaused?.let { return it }
        val mode = FrameworkDetector.installedPatchMode(context, context.packageName)
        if (mode != false) {
            // useManager=true means Local. Unknown mode must not apply an integrated-only pause.
            decisionSource = if (mode == true) "local" else "mode_unknown"
            if (mode == null) Log.w(TAG, "Cannot confirm integrated APK; leaving existing behavior unchanged")
            startupPaused = false
            return false
        }
        val cache = context.getSharedPreferences(HOST_CACHE, Context.MODE_PRIVATE)
        val result = runCatching {
            val bundle = context.contentResolver.call(
                Uri.parse("content://${BuildConfig.APPLICATION_ID}.preferences"),
                METHOD_GET_PAUSE, context.packageName, null
            )
            bundle?.takeIf { it.containsKey(KEY_PAUSED) }?.getBoolean(KEY_PAUSED)
        }.onFailure { Log.w(TAG, "Pause provider unavailable: ${it.javaClass.simpleName}") }.getOrNull()
        val paused = if (result != null) {
            decisionSource = "provider"
            if (!cache.edit().putBoolean(KEY_PAUSED, result).commit()) {
                Log.w(TAG, "Unable to save last known pause state")
            }
            result
        } else {
            decisionSource = if (cache.contains(KEY_PAUSED)) "cache" else "unavailable"
            // Fail closed on first startup if the companion cannot be reached. A known previous
            // state is retained rather than accidentally re-enabling a previously paused module.
            cache.getBoolean(KEY_PAUSED, true)
        }
        startupPaused = paused
        Log.i(TAG, "Integrated runtime: paused=$paused; source=$decisionSource")
        return paused
    }
}
