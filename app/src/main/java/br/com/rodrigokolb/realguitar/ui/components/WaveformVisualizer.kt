package br.com.rodrigokolb.realguitar.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import br.com.rodrigokolb.realguitar.ui.theme.SpruceAmber

@Composable
fun WaveformVisualizer(levels: List<Float>, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxWidth().height(42.dp)) {
        if (levels.isEmpty()) return@Canvas
        val step = size.width / levels.size.coerceAtLeast(1)
        val midY = size.height / 2f
        levels.forEachIndexed { idx, amp ->
            val h = (amp.coerceIn(0f, 1f) * midY).coerceAtLeast(2f)
            val x = idx * step + step / 2f
            drawLine(
                color = if (amp > 0.75f) Color(0xFFEF5350) else SpruceAmber,
                start = Offset(x, midY - h),
                end = Offset(x, midY + h),
                strokeWidth = (step * 0.6f).coerceAtLeast(2f)
            )
        }
    }
}
