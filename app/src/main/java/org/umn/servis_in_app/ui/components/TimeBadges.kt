package org.umn.servis_in_app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun BookingTimeBadge(
    text: String,
    modifier: Modifier = Modifier,
    isSelected: Boolean = false,
    isEnabled: Boolean = true,
    onClick: () -> Unit = {}   // custom function
) {
    Surface(
        modifier = modifier,
        onClick = onClick,
        enabled = isEnabled,
        shape = MaterialTheme.shapes.small,
        color = when {
            !isEnabled -> MaterialTheme.colorScheme.surfaceVariant
            isSelected -> MaterialTheme.colorScheme.primary.copy(alpha = 0.75f)
            else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.75f)
        }
    ) {
        Box(
            modifier = modifier
                .padding(
                    horizontal = 12.dp,
                    vertical = 8.dp
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.headlineSmall.copy(
                    color = when {
                        !isEnabled -> MaterialTheme.colorScheme.onSurfaceVariant.copy(
                            alpha = 0.6f
                        )
                        isSelected -> MaterialTheme.colorScheme.surface
                        else -> MaterialTheme.colorScheme.secondary.copy(
                            alpha = 0.8f
                        )
                    }
                )
            )
        }
    }
}