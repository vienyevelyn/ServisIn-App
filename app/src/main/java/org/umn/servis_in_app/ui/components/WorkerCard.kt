package org.umn.servis_in_app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.umn.servis_in_app.data.model.Worker
import org.umn.servis_in_app.data.model.WorkerDataSource
import org.umn.servis_in_app.ui.theme.Servis_In_AppTheme
import org.umn.servis_in_app.ui.theme.starGold
import kotlin.math.roundToInt

// Satu baris pekerja di list Our People
@Composable
fun WorkerCard(
    worker: Worker,
    onBookClick: () -> Unit,
    modifier: Modifier = Modifier,
    onCardClick: () -> Unit = {},
    photo: @Composable (Modifier) -> Unit = { WorkerPhotoPlaceholder(it) }
) {
    Surface(
        onClick = onCardClick,
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surface
    ) {
        Row(modifier = Modifier.heightIn(min = 96.dp).height(IntrinsicSize.Min)) {
            Box(modifier = Modifier.width(96.dp).fillMaxHeight()) {
                photo(Modifier.matchParentSize())
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = worker.name,
                        style = MaterialTheme.typography.headlineSmall.copy(color = MaterialTheme.colorScheme.onSurface),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = onBookClick,
                        shape = MaterialTheme.shapes.medium,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier.height(32.dp)
                    ) {
                        Text(
                            text = "Book Now",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 13.sp,
                                lineHeight = 16.sp,
                                color = MaterialTheme.colorScheme.surface
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                RatingRow(rating = worker.rating)
            }
        }
    }
}

// Foto pengganti kalau pekerja belum punya foto
@Composable
fun WorkerPhotoPlaceholder(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Filled.Person,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
            modifier = Modifier.size(40.dp)
        )
    }
}

@Composable
private fun RatingRow(rating: Double) {
    val filled = rating.roundToInt().coerceIn(0, 5)
    Row(verticalAlignment = Alignment.CenterVertically) {
        repeat(5) { index ->
            Icon(
                imageVector = if (index < filled) Icons.Filled.Star else Icons.Filled.StarBorder,
                contentDescription = null,
                tint = starGold,
                modifier = Modifier.size(14.dp)
            )
        }
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = "%.1f".format(rating), style = smallTextStyle())
    }
}

@Composable
private fun smallTextStyle() = MaterialTheme.typography.bodyMedium.copy(
    fontSize = 12.sp,
    lineHeight = 16.sp,
    color = MaterialTheme.colorScheme.onSurface
)

@Preview(showBackground = true, backgroundColor = 0xFFC8E2D0)
@Composable
private fun WorkerCardPreview() {
    Servis_In_AppTheme {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            WorkerCard(worker = WorkerDataSource.sampleWorkers[0], onBookClick = {})
            WorkerCard(
                worker = WorkerDataSource.sampleWorkers[1].copy(photoRes = null),
                onBookClick = {}
            )
        }
    }
}