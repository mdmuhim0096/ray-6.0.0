package com.example.feature.transitions

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.domain.model.TransitionPreset
import com.example.domain.model.VideoClipItem
import com.example.feature.editor.VisualTransitionTile
import java.util.Locale

@Composable
fun TransitionsPanel(
    selectedClip: VideoClipItem?,
    onSetTransition: (TransitionPreset, Long) -> Unit,
    onPreviewTransition: () -> Unit
) {
    if (selectedClip == null) {
        Text(
            text = "Select a clip to apply an outgoing transition.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(12.dp)
        )
        return
    }

    val tr = selectedClip.transitionOut
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(TransitionPreset.entries) { preset ->
                VisualTransitionTile(
                    preset = preset,
                    isSelected = tr.preset == preset,
                    onClick = {
                        onSetTransition(preset, tr.durationMs)
                        if (preset != TransitionPreset.NONE) {
                            onPreviewTransition()
                        }
                    }
                )
            }
        }

        if (tr.preset != TransitionPreset.NONE) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = String.format(Locale.US, "%.1fs", tr.durationMs / 1000f),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Slider(
                    value = tr.durationMs.toFloat(),
                    onValueChange = { onSetTransition(tr.preset, it.toLong()) },
                    valueRange = 200f..2000f,
                    modifier = Modifier.weight(1f)
                )
                FilledTonalButton(
                    onClick = onPreviewTransition,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("preview_transition_button")
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Preview")
                }
                IconButton(
                    onClick = { onSetTransition(TransitionPreset.NONE, 600L) },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("delete_transition_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.DeleteOutline,
                        contentDescription = "Remove transition",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}
