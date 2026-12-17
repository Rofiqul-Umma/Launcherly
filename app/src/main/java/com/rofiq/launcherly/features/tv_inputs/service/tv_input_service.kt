package com.rofiq.launcherly.features.tv_inputs.service

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.media.tv.TvContract
import android.media.tv.TvInputInfo
import android.media.tv.TvInputManager
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.rofiq.launcherly.features.tv_inputs.model.TvInputConnectionState
import com.rofiq.launcherly.features.tv_inputs.model.TvInputItem
import com.rofiq.launcherly.features.tv_inputs.model.TvInputType

fun mapTvInputType(androidType: Int): TvInputType = when (androidType) {
    TvInputInfo.TYPE_HDMI -> TvInputType.HDMI
    TvInputInfo.TYPE_TUNER -> TvInputType.TUNER
    TvInputInfo.TYPE_COMPOSITE -> TvInputType.COMPOSITE
    TvInputInfo.TYPE_COMPONENT -> TvInputType.COMPONENT
    TvInputInfo.TYPE_VGA -> TvInputType.VGA
    TvInputInfo.TYPE_DISPLAY_PORT -> TvInputType.DISPLAY_PORT
    TvInputInfo.TYPE_SCART -> TvInputType.SCART
    TvInputInfo.TYPE_DVI -> TvInputType.DVI
    TvInputInfo.TYPE_SVIDEO -> TvInputType.SVIDEO
    else -> TvInputType.OTHER
}

fun mapConnectionState(androidState: Int): TvInputConnectionState = when (androidState) {
    TvInputManager.INPUT_STATE_CONNECTED -> TvInputConnectionState.CONNECTED
    TvInputManager.INPUT_STATE_CONNECTED_STANDBY -> TvInputConnectionState.CONNECTED_STANDBY
    TvInputManager.INPUT_STATE_DISCONNECTED -> TvInputConnectionState.DISCONNECTED
    else -> TvInputConnectionState.UNKNOWN
}

fun sortTvInputs(inputs: List<TvInputItem>): List<TvInputItem> {
    return inputs.sortedWith(
        compareBy<TvInputItem>(
            { connectionPriority(it.state) },
            { if (it.type == TvInputType.HDMI) 0 else 1 },
            { extractTrailingPortNumber(it.label) },
            { it.label.lowercase() }
        )
    )
}

private fun connectionPriority(state: TvInputConnectionState): Int = when (state) {
    TvInputConnectionState.CONNECTED -> 0
    TvInputConnectionState.CONNECTED_STANDBY -> 1
    TvInputConnectionState.DISCONNECTED -> 2
    TvInputConnectionState.UNKNOWN -> 3
}

private val trailingNumberRegex = Regex("""(\d+)""")

private fun extractTrailingPortNumber(label: String): Int {
    return trailingNumberRegex.find(label)?.groupValues?.getOrNull(1)?.toIntOrNull() ?: Int.MAX_VALUE
}

fun sampleEmulatorInputs(): List<TvInputItem> = listOf(
    TvInputItem(
        id = "hdmi-1",
        label = "HDMI 1",
        deviceName = "PlayStation 5",
        type = TvInputType.HDMI,
        state = TvInputConnectionState.CONNECTED,
        isPassthrough = true,
        isDemo = true
    ),
    TvInputItem(
        id = "hdmi-2",
        label = "HDMI 2",
        deviceName = "Apple TV 4K",
        type = TvInputType.HDMI,
        state = TvInputConnectionState.CONNECTED_STANDBY,
        isPassthrough = true,
        isDemo = true
    ),
    TvInputItem(
        id = "hdmi-3",
        label = "HDMI 3 (eARC)",
        deviceName = "Sonos Arc",
        type = TvInputType.HDMI,
        state = TvInputConnectionState.CONNECTED,
        isPassthrough = true,
        isDemo = true
    ),
    TvInputItem(
        id = "hdmi-4",
        label = "HDMI 4",
        deviceName = null,
        type = TvInputType.HDMI,
        state = TvInputConnectionState.DISCONNECTED,
        isPassthrough = true,
        isDemo = true
    ),
    TvInputItem(
        id = "tuner-1",
        label = "Live TV",
        deviceName = "Digital Antenna",
        type = TvInputType.TUNER,
        state = TvInputConnectionState.CONNECTED,
        isPassthrough = false,
        isDemo = true
    ),
    TvInputItem(
        id = "av-1",
        label = "AV / Composite",
        deviceName = null,
        type = TvInputType.COMPOSITE,
        state = TvInputConnectionState.DISCONNECTED,
        isPassthrough = true,
        isDemo = true
    )
)

/**
 * Queries Android TV's [TvInputManager] for hardware and passthrough TV inputs,
 * listens for connection state changes, and launches passthrough/tuner intents.
 */
class TvInputService(private val context: Context) {

    private val tvInputManager: TvInputManager?
        get() = context.getSystemService(Context.TV_INPUT_SERVICE) as? TvInputManager

    fun fetchInputs(): Pair<List<TvInputItem>, Boolean> {
        val manager = tvInputManager
        val realInputs = mutableListOf<TvInputItem>()

        if (manager != null) {
            runCatching {
                for (info in manager.tvInputList) {
                    if (info.isHidden(context)) continue
                    if (!info.isPassthroughInput && info.type !in hardwareInputTypes) continue

                    val type = mapTvInputType(info.type)
                    val label = info.loadCustomLabel(context)?.toString()?.trim()
                        ?.takeIf { it.isNotEmpty() }
                        ?: info.loadLabel(context)?.toString()?.trim()?.takeIf { it.isNotEmpty() }
                        ?: defaultLabel(type)

                    val deviceName = runCatching {
                        val hdmiInfo = info.javaClass.getMethod("getHdmiDeviceInfo").invoke(info)
                        hdmiInfo?.javaClass?.getMethod("getDisplayName")?.invoke(hdmiInfo)
                            ?.toString()?.trim()
                    }.getOrNull()
                        ?.takeIf { it.isNotEmpty() && !it.equals(label, ignoreCase = true) }

                    val state = runCatching { mapConnectionState(manager.getInputState(info.id)) }
                        .getOrDefault(TvInputConnectionState.UNKNOWN)

                    realInputs.add(
                        TvInputItem(
                            id = info.id,
                            label = label,
                            deviceName = deviceName,
                            type = type,
                            state = state,
                            isPassthrough = info.isPassthroughInput,
                            isDemo = false
                        )
                    )
                }
            }.onFailure { error ->
                Log.w(TAG, "Failed querying TvInputManager", error)
            }
        }

        if (realInputs.isNotEmpty()) {
            return sortTvInputs(realInputs) to false
        }

        val isDebuggable = (context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
        return if (isDebuggable) {
            sortTvInputs(sampleEmulatorInputs()) to true
        } else {
            emptyList<TvInputItem>() to false
        }
    }

    fun registerCallback(onChange: () -> Unit): TvInputManager.TvInputCallback? {
        val manager = tvInputManager ?: return null
        val callback = object : TvInputManager.TvInputCallback() {
            override fun onInputAdded(inputId: String?) = onChange()
            override fun onInputRemoved(inputId: String?) = onChange()
            override fun onInputStateChanged(inputId: String?, state: Int) = onChange()
            override fun onTvInputInfoUpdated(inputInfo: TvInputInfo?) = onChange()
        }
        return runCatching {
            manager.registerCallback(callback, Handler(Looper.getMainLooper()))
            callback
        }.onFailure { error ->
            Log.w(TAG, "Failed registering TvInputCallback", error)
        }.getOrNull()
    }

    fun unregisterCallback(callback: TvInputManager.TvInputCallback?) {
        if (callback == null) return
        runCatching {
            tvInputManager?.unregisterCallback(callback)
        }.onFailure { error ->
            Log.w(TAG, "Failed unregistering TvInputCallback", error)
        }
    }

    fun switchToInput(item: TvInputItem): Result<String> {
        if (item.isDemo) {
            val suffix = item.deviceName?.let { " ($it)" }.orEmpty()
            return Result.success("Preview: would switch TV to ${item.label}$suffix")
        }

        val primaryUri = if (item.isPassthrough) {
            TvContract.buildChannelUriForPassthroughInput(item.id)
        } else {
            TvContract.buildChannelsUriForInput(item.id)
        }

        val candidateUris = listOf(primaryUri, TvContract.Channels.CONTENT_URI)
        var lastError: Throwable? = null
        for (uri in candidateUris) {
            val result = runCatching {
                val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
            }
            if (result.isSuccess) {
                return Result.success("Switched to ${item.label}")
            }
            lastError = result.exceptionOrNull()
        }

        return Result.failure(
            lastError ?: IllegalStateException("Unable to open TV input ${item.label}")
        )
    }

    private fun defaultLabel(type: TvInputType): String = when (type) {
        TvInputType.HDMI -> "HDMI"
        TvInputType.TUNER -> "Live TV"
        TvInputType.COMPOSITE -> "AV / Composite"
        TvInputType.COMPONENT -> "Component"
        TvInputType.VGA -> "VGA"
        TvInputType.DISPLAY_PORT -> "DisplayPort"
        TvInputType.SCART -> "SCART"
        TvInputType.DVI -> "DVI"
        TvInputType.SVIDEO -> "S-Video"
        TvInputType.OTHER -> "TV Input"
    }

    companion object {
        private const val TAG = "TvInputService"

        private val hardwareInputTypes = setOf(
            TvInputInfo.TYPE_HDMI,
            TvInputInfo.TYPE_TUNER,
            TvInputInfo.TYPE_COMPOSITE,
            TvInputInfo.TYPE_COMPONENT,
            TvInputInfo.TYPE_VGA,
            TvInputInfo.TYPE_DISPLAY_PORT,
            TvInputInfo.TYPE_SCART,
            TvInputInfo.TYPE_DVI,
            TvInputInfo.TYPE_SVIDEO
        )
    }
}
