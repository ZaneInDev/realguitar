package br.com.rodrigokolb.realguitar.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import br.com.rodrigokolb.realguitar.data.model.Chord
import br.com.rodrigokolb.realguitar.data.model.SequencerTrack

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SequencerScreen(
    tracks: List<SequencerTrack>,
    chords: List<Chord>,
    isPlaying: Boolean,
    currentStep: Int,
    onToggleStep: (trackIdx: Int, stepIdx: Int) -> Unit,
    onTogglePlay: () -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("16-Step Chord Sequencer") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") } },
                actions = { Button(onClick = onTogglePlay) { Text(if (isPlaying) "Stop" else "Play") } }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(12.dp).horizontalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            tracks.forEachIndexed { tIdx, track ->
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(chords.getOrNull(track.chordIndex)?.fullName ?: "T${tIdx + 1}", modifier = Modifier.size(48.dp, 36.dp))
                    track.steps.forEachIndexed { sIdx, active ->
                        val color = when {
                            active && sIdx == currentStep && isPlaying -> Color(0xFFFFD54F)
                            active -> MaterialTheme.colorScheme.primary
                            sIdx == currentStep && isPlaying -> Color(0xFF3949AB)
                            else -> Color(0xFF2B303A)
                        }
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(color)
                                .clickable { onToggleStep(tIdx, sIdx) }
                        )
                    }
                }
            }
        }
    }
}
