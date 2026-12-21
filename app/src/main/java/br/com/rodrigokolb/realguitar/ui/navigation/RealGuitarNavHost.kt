package br.com.rodrigokolb.realguitar.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import br.com.rodrigokolb.realguitar.ui.screens.AutoplayScreen
import br.com.rodrigokolb.realguitar.ui.screens.ChordsBrowserScreen
import br.com.rodrigokolb.realguitar.ui.screens.GuitarScreen
import br.com.rodrigokolb.realguitar.ui.screens.GuitarViewModel
import br.com.rodrigokolb.realguitar.ui.screens.KitsScreen
import br.com.rodrigokolb.realguitar.ui.screens.MetronomeScreen
import br.com.rodrigokolb.realguitar.ui.screens.MidiSettingsScreen
import br.com.rodrigokolb.realguitar.ui.screens.PedalBoardScreen
import br.com.rodrigokolb.realguitar.ui.screens.PreferencesScreen
import br.com.rodrigokolb.realguitar.ui.screens.ScaleSelectorScreen
import br.com.rodrigokolb.realguitar.ui.screens.SequencerScreen

@Composable
fun RealGuitarNavHost(viewModel: GuitarViewModel) {
    val nav = rememberNavController()
    val state by viewModel.uiState.collectAsState()

    NavHost(navController = nav, startDestination = "guitar") {
        composable("guitar") {
            GuitarScreen(state = state, viewModel = viewModel, onNavigate = { nav.navigate(it) })
        }
        composable("chords") {
            ChordsBrowserScreen(
                chords = state.allChords,
                presets = state.presets,
                onSelectChord = { viewModel.selectChord(it); nav.popBackStack() },
                onApplyPreset = viewModel::applyPreset,
                onBack = { nav.popBackStack() }
            )
        }
        composable("scales") {
            ScaleSelectorScreen(
                selectedScale = state.selectedScale,
                rootIndex = state.scaleRootIndex,
                onSelectRoot = viewModel::selectScaleRoot,
                onSelectScale = viewModel::selectScale,
                onBack = { nav.popBackStack() }
            )
        }
        composable("autoplay") {
            AutoplayScreen(
                patterns = state.patterns,
                activePattern = state.activePattern,
                bpm = state.autoplayBpm,
                isRunning = state.isAutoplayRunning,
                onSelectPattern = viewModel::setAutoplayPattern,
                onBpmChange = viewModel::setAutoplayBpm,
                onToggleRun = viewModel::toggleAutoplay,
                onBack = { nav.popBackStack() }
            )
        }
        composable("pedals") {
            PedalBoardScreen(
                pedals = state.pedals,
                onTogglePedal = viewModel::togglePedal,
                onChangeIntensity = viewModel::updatePedalIntensity,
                onReset = viewModel::resetPedals,
                onBack = { nav.popBackStack() }
            )
        }
        composable("kits") {
            KitsScreen(
                kits = state.availableKits,
                selectedKit = state.selectedKit,
                onSelectKit = { viewModel.selectKit(it); nav.popBackStack() },
                onBack = { nav.popBackStack() }
            )
        }
        composable("metronome") {
            MetronomeScreen(
                state = state.metronome,
                onBpmChange = viewModel::setMetronomeBpm,
                onBeatsChange = viewModel::setMetronomeBeats,
                onToggle = viewModel::toggleMetronome,
                onBack = { nav.popBackStack() }
            )
        }
        composable("sequencer") {
            SequencerScreen(
                tracks = state.sequencerTracks,
                chords = state.chordSlots,
                isPlaying = state.isSequencerPlaying,
                currentStep = state.sequencerStep,
                onToggleStep = viewModel::toggleSequencerStep,
                onTogglePlay = viewModel::toggleSequencer,
                onBack = { nav.popBackStack() }
            )
        }
        composable("midi") {
            MidiSettingsScreen(
                devices = state.midiDevices,
                connectedName = state.connectedMidiDeviceName,
                onRefresh = viewModel::refreshMidiDevices,
                onConnect = viewModel::connectMidiDevice,
                onBack = { nav.popBackStack() }
            )
        }
        composable("settings") {
            PreferencesScreen(
                prefs = state.preferences,
                onUpdate = viewModel::updatePreferences,
                onBack = { nav.popBackStack() }
            )
        }
    }
}
