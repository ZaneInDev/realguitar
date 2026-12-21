package br.com.rodrigokolb.realguitar.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import br.com.rodrigokolb.realguitar.data.model.Chord
import br.com.rodrigokolb.realguitar.ui.theme.BrassGold
import br.com.rodrigokolb.realguitar.ui.theme.SpruceAmber
import br.com.rodrigokolb.realguitar.ui.theme.TextSecondary

@Composable
fun ChordDiagramCanvas(chord: Chord, modifier: Modifier = Modifier) {
    Column(modifier = modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(chord.fullName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = BrassGold)
        val baseFret = chord.baseFret
        if (baseFret > 1) {
            Text("Fret $baseFret", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        }
        Canvas(modifier = Modifier.size(width = 112.dp, height = 132.dp).padding(top = 6.dp)) {
            val strings = 6
            val frets = 5
            val left = 16f
            val top = 18f
            val w = size.width - left * 2f
            val h = size.height - top - 16f
            val sStep = w / (strings - 1)
            val fStep = h / frets

            drawLine(Color.LightGray, Offset(left, top), Offset(left + w, top), strokeWidth = if (baseFret == 1) 8f else 3f)
            for (f in 1..frets) {
                val y = top + f * fStep
                drawLine(Color.Gray, Offset(left, y), Offset(left + w, y), strokeWidth = 2f)
            }
            for (s in 0 until strings) {
                val x = left + s * sStep
                drawLine(Color(0xFFCCCCCC), Offset(x, top), Offset(x, top + h), strokeWidth = 2f + (strings - s) * 0.4f)
                val fret = chord.frets.getOrNull(s)
                when {
                    fret == null -> {
                        drawLine(Color(0xFFEF5350), Offset(x - 5f, top - 15f), Offset(x + 5f, top - 5f), 2.5f)
                        drawLine(Color(0xFFEF5350), Offset(x + 5f, top - 15f), Offset(x - 5f, top - 5f), 2.5f)
                    }
                    fret == 0 -> drawCircle(BrassGold, 5f, Offset(x, top - 10f), style = Stroke(2.5f))
                    else -> {
                        val rel = (fret - baseFret + 1).coerceIn(1, frets)
                        drawCircle(SpruceAmber, sStep * 0.34f, Offset(x, top + (rel - 0.5f) * fStep))
                    }
                }
            }
        }
    }
}
