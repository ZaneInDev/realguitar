package br.com.rodrigokolb.realguitar.audio

import android.content.Context
import android.media.midi.MidiDevice
import android.media.midi.MidiDeviceInfo
import android.media.midi.MidiManager
import android.media.midi.MidiOutputPort
import android.media.midi.MidiReceiver
import android.os.Handler
import android.os.Looper

/**
 * Clean Kotlin rewrite of GuitarMidiActivity's MIDI device discovery & note routing.
 */
class GuitarMidiManager(
    context: Context,
    private val onNoteOn: (channel: Int, note: Int, velocity: Int) -> Unit
) {
    private val midiManager = context.getSystemService(Context.MIDI_SERVICE) as? MidiManager
    private val handler = Handler(Looper.getMainLooper())
    private var openDevice: MidiDevice? = null
    private var openPort: MidiOutputPort? = null
    var enabledChannels: Set<Int> = (0..15).toSet()

    fun listDevices(): List<MidiDeviceInfo> = midiManager?.devices?.toList().orEmpty()

    fun connect(info: MidiDeviceInfo, onConnected: (Boolean) -> Unit) {
        disconnect()
        val mgr = midiManager ?: return onConnected(false)
        mgr.openDevice(info, { device ->
            openDevice = device
            if (device != null && info.outputPortCount > 0) {
                openPort = device.openOutputPort(0)?.also { port ->
                    port.connect(object : MidiReceiver() {
                        override fun onSend(msg: ByteArray, offset: Int, count: Int, timestamp: Long) {
                            if (count < 3) return
                            val status = msg[offset].toInt() and 0xF0
                            val channel = msg[offset].toInt() and 0x0F
                            if (channel !in enabledChannels) return
                            val note = msg[offset + 1].toInt() and 0x7F
                            val vel = msg[offset + 2].toInt() and 0x7F
                            if (status == 0x90 && vel > 0) {
                                onNoteOn(channel, note, vel)
                            }
                        }
                    })
                }
                onConnected(true)
            } else {
                onConnected(false)
            }
        }, handler)
    }

    fun disconnect() {
        runCatching { openPort?.close() }
        runCatching { openDevice?.close() }
        openPort = null
        openDevice = null
    }
}
