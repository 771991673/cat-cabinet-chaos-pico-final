package com.catcabinet.chaos

import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.pico.spatial.tracking.DataProvider
import com.pico.spatial.tracking.controller.ControllerTrackingProvider

/** Shared by the planar game and its optional input-only Stage. */
internal class Controllers {
    var windowOpen by mutableStateOf(false)
    var active by mutableStateOf(false)
        private set
    var failed by mutableStateOf(false)
    var send: ((String) -> Unit)? = null
    private val main = Handler(Looper.getMainLooper())
    private var provider: ControllerTrackingProvider? = null
    private var listener: ControllerTrackingProvider.ControllerActionListener? = null

    fun start() {
        try {
            val source = ControllerTrackingProvider()
            if (source.supportState == DataProvider.SupportState.DEVICE_NOT_SUPPORTED) {
                Log.w("CatCabinet", "Controller tracking unsupported: ${source.supportState}")
                failed = true
                return
            }
            // The SDK calls back on the tracking thread. Ignore identical
            // samples, but send a heartbeat so JS can release stale holds.
            var lastPacket = ""
            var sentAt = 0L
            val callback = ControllerTrackingProvider.ControllerActionListener { data ->
                val left = data.left
                val right = data.right
                val move = left.thumbstickValue
                val look = right.thumbstickValue
                val grip = left.gripPressed || right.gripPressed
                val packet = "window.catPico?.input(${move.x},${move.y},${look.x},${look.y}," +
                    "${right.aButtonPressed},${left.xButtonPressed},$grip,${right.thumbstickPressed})"
                val now = SystemClock.uptimeMillis()
                if (packet != lastPacket || now - sentAt >= 150) {
                    lastPacket = packet
                    sentAt = now
                    main.post { if (provider === source) send?.invoke(packet) }
                }
            }
            provider = source
            listener = callback
            source.addControllerActionListener(callback)
            source.start()
            active = true
        } catch (e: Exception) {
            Log.w("CatCabinet", "Controller tracking unavailable", e)
            stop()
            failed = true
        }
    }

    fun stop() {
        val source = provider ?: return
        provider = null
        active = false
        send?.invoke("window.catPico?.reset()")
        listener?.let { source.removeControllerActionListener(it) }
        listener = null
        source.stop()
    }
}
