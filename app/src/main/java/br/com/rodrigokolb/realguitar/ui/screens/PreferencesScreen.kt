package br.com.rodrigokolb.realguitar.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import br.com.rodrigokolb.realguitar.data.model.AppPreferences
import br.com.rodrigokolb.realguitar.data.model.GuitarTuning

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PreferencesScreen(
    prefs: AppPreferences,
    onUpdate: ((AppPreferences) -> AppPreferences) -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Preferences") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") } }
            )
        }
    ) { padding ->
        LazyColumn(modifier = Modifier.padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item { SwitchRow("Mute strings on chord change", prefs.muteStringsOnChordChange) { v -> onUpdate { it.copy(muteStringsOnChordChange = v) } } }
            item { SwitchRow("Play full chord on tap", prefs.playFullChord) { v -> onUpdate { it.copy(playFullChord = v) } } }
            item { SwitchRow("String bend (Solo mode)", prefs.bendEnabled) { v -> onUpdate { it.copy(bendEnabled = v) } } }
            item { SwitchRow("Let ring (Solo mode)", prefs.letRing) { v -> onUpdate { it.copy(letRing = v) } } }
            item { SwitchRow("Lock zero fret (Solo mode)", prefs.lockZeroFret) { v -> onUpdate { it.copy(lockZeroFret = v) } } }
            item { SwitchRow("Reverse strings", prefs.reverseStrings) { v -> onUpdate { it.copy(reverseStrings = v) } } }
            item { SwitchRow("Allow device rotate", prefs.allowRotate) { v -> onUpdate { it.copy(allowRotate = v) } } }
            item { SwitchRow("Decrease volume while recording", prefs.decreaseVolumeWhenRecording) { v -> onUpdate { it.copy(decreaseVolumeWhenRecording = v) } } }
            item { SwitchRow("Record background song", prefs.recordBackgroundSong) { v -> onUpdate { it.copy(recordBackgroundSong = v) } } }
            item {
                Column {
                    Text("Tuning (Solo mode)")
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(GuitarTuning.entries) { t ->
                            FilterChip(selected = prefs.tuning == t, onClick = { onUpdate { it.copy(tuning = t) } }, label = { Text(t.label) })
                        }
                    }
                }
            }
            item {
                Column {
                    Text("Scale Length: ${prefs.scaleLength} frets")
                    Slider(value = prefs.scaleLength.toFloat(), onValueChange = { v -> onUpdate { it.copy(scaleLength = v.toInt()) } }, valueRange = 5f..22f)
                }
            }
            item {
                Column {
                    Text("Guitar Volume: ${(prefs.guitarVolume * 100).toInt()}%")
                    Slider(value = prefs.guitarVolume, onValueChange = { v -> onUpdate { it.copy(guitarVolume = v) } })
                }
            }
            item {
                Column {
                    Text("Loops / Metronome Volume: ${(prefs.loopsVolume * 100).toInt()}%")
                    Slider(value = prefs.loopsVolume, onValueChange = { v -> onUpdate { it.copy(loopsVolume = v) } })
                }
            }
        }
    }
}

@Composable
private fun SwitchRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(label)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
