package br.com.rodrigokolb.realguitar

import android.app.Application

class RealGuitarApp : Application() {
    companion object {
        init {
            System.loadLibrary("audio-core")
        }
    }
}
