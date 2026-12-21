package br.com.rodrigokolb.realguitar

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import br.com.rodrigokolb.realguitar.audio.OboeAudioCore
import br.com.rodrigokolb.realguitar.ui.navigation.RealGuitarNavHost
import br.com.rodrigokolb.realguitar.ui.screens.GuitarViewModel
import br.com.rodrigokolb.realguitar.ui.theme.RealGuitarTheme

class MainActivity : ComponentActivity() {
    private lateinit var audioCore: OboeAudioCore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        audioCore = OboeAudioCore(this)
        audioCore.initialize(appName = "realguitar")

        setContent {
            RealGuitarTheme {
                val viewModel: GuitarViewModel = viewModel()
                RealGuitarNavHost(viewModel = viewModel)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        OboeAudioCore.onForeground()
    }

    override fun onPause() {
        OboeAudioCore.onBackground()
        super.onPause()
    }

    override fun onDestroy() {
        audioCore.releaseAll()
        super.onDestroy()
    }
}
