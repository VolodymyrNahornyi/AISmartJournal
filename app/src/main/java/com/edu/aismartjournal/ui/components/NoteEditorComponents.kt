package com.edu.aismartjournal.ui.components

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.edu.aismartjournal.R
import com.edu.aismartjournal.model.NoteItem
import com.edu.aismartjournal.model.SentimentStatus
import com.edu.aismartjournal.ui.theme.AISmartJournalTheme

/**
 * A stateless Composable row of Material 3 [FilterChip]s for selecting a [SentimentStatus].
 *
 * @param selectedSentiment The currently selected sentiment status.
 * @param onSentimentSelected Callback invoked when a sentiment chip is selected.
 * @param modifier Optional [Modifier] for configuring layout behavior.
 */
@Composable
fun SentimentSelector(
    selectedSentiment: SentimentStatus,
    onSentimentSelected: (SentimentStatus) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SentimentStatus.entries.forEach { status ->
            val isSelected = status == selectedSentiment
            FilterChip(
                selected = isSelected,
                onClick = { onSentimentSelected(status) },
                label = {
                    Text(
                        text = status.name.lowercase().replaceFirstChar { it.uppercase() },
                        style = MaterialTheme.typography.labelLarge,
                    )
                },
                modifier = Modifier.defaultMinSize(minHeight = 48.dp),
            )
        }
    }
}

/**
 * A stateless Composable card displaying a live preview of a [NoteItem].
 *
 * @param note The [NoteItem] domain model to render.
 * @param onRemoveMedia Callback invoked when the user clicks the close icon to detach media.
 * @param onDeleteNote Optional callback invoked when the user clicks the delete button.
 * @param onAttachMedia Optional callback invoked when the user clicks the upload placeholder to attach media.
 * @param modifier Optional [Modifier] for configuring layout behavior.
 */
@Composable
fun NotePreviewCard(
    note: NoteItem,
    onRemoveMedia: () -> Unit,
    onDeleteNote: (() -> Unit)? = null,
    onAttachMedia: (() -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    OutlinedCard(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (onClick != null) {
                    Modifier.clickable { onClick() }
                } else {
                    Modifier
                }
            ),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // Header Row: Title on the left (weight 1f), Sentiment badge & Timestamp on the right
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                val displayTitle = note.title.ifBlank { "Untitled Note" }
                Text(
                    text = displayTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (note.title.isBlank()) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )

                Spacer(modifier = Modifier.width(8.dp))

                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    SentimentBadge(sentiment = note.sentiment)

                    val formattedDate = remember(note.timestamp) {
                        SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault()).format(Date(note.timestamp))
                    }
                    Text(
                        text = formattedDate,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Media Box (160.dp height with image when mediaUri != null, or upload placeholder when mediaUri == null)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .then(
                        if (note.mediaUri == null && onAttachMedia != null) {
                            Modifier.clickable { onAttachMedia() }
                        } else {
                            Modifier
                        }
                    ),
            ) {
                if (note.mediaUri != null) {
                    val context = LocalContext.current
                    val drawableRes = remember(note.mediaUri) {
                        val uri = note.mediaUri
                        val pathSegment = uri.substringAfterLast("/")
                        val resId = pathSegment.toIntOrNull()
                        if (resId != null && resId != 0) {
                            resId
                        } else {
                            when {
                                uri.contains("compose_migration") -> R.drawable.compose_migration
                                uri.contains("team_sync") -> R.drawable.team_sync
                                uri.contains("sdk_bug") -> R.drawable.sdk_bug
                                else -> context.resources.getIdentifier(uri.substringAfterLast("/"), "drawable", context.packageName).takeIf { it != 0 }
                            }
                        }
                    }

                    if (drawableRes != null) {
                        Image(
                            painter = painterResource(id = drawableRes),
                            contentDescription = "Attached photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    } else {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Default.Image,
                                contentDescription = "Attached photo placeholder",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(48.dp),
                            )
                        }
                    }

                    IconButton(
                        onClick = onRemoveMedia,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.7f))
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Remove media",
                            tint = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                } else {
                    // Upload placeholder when mediaUri == null
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Upload photo",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(36.dp),
                            )
                            Text(
                                text = "Завантажити фото",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
            }

            // Body Text
            val displayContent = note.content.ifBlank { "No content provided." }
            Text(
                text = displayContent,
                style = MaterialTheme.typography.bodyMedium,
                color = if (note.content.isBlank()) {
                    MaterialTheme.colorScheme.onSurfaceVariant
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
                maxLines = 4,
                overflow = TextOverflow.Ellipsis,
            )

            // Bottom Row (Tags Row on left, Delete IconButton on right if onDeleteNote != null)
            if (note.tags.isNotEmpty() || onDeleteNote != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (note.tags.isNotEmpty()) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            note.tags.forEach { tag ->
                                SuggestionChip(
                                    onClick = { },
                                    label = {
                                        Text(
                                            text = "#$tag",
                                            style = MaterialTheme.typography.labelMedium,
                                        )
                                    },
                                )
                            }
                        }
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }

                    if (onDeleteNote != null) {
                        if (note.tags.isNotEmpty()) {
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        IconButton(
                            onClick = onDeleteNote,
                            modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete note",
                                tint = MaterialTheme.colorScheme.error,
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Helper badge Composable to style [SentimentStatus] using Material 3 color tokens.
 */
@Composable
private fun SentimentBadge(
    sentiment: SentimentStatus,
    modifier: Modifier = Modifier,
) {
    val (backgroundColor, contentColor) = when (sentiment) {
        SentimentStatus.POSITIVE -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
        SentimentStatus.NEUTRAL -> MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
        SentimentStatus.NEGATIVE -> MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.onErrorContainer
    }

    Surface(
        modifier = modifier,
        color = backgroundColor,
        contentColor = contentColor,
        shape = MaterialTheme.shapes.extraSmall,
    ) {
        Text(
            text = sentiment.name.lowercase().replaceFirstChar { it.uppercase() },
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SentimentSelectorPreview() {
    AISmartJournalTheme {
        SentimentSelector(
            selectedSentiment = SentimentStatus.POSITIVE,
            onSentimentSelected = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun NotePreviewCardPreview() {
    AISmartJournalTheme {
        NotePreviewCard(
            note = NoteItem(
                title = "Reflections on Architecture",
                content = "Built a clean stateless Compose layout using Material 3 color and typography design tokens.",
                sentiment = SentimentStatus.POSITIVE,
                tags = listOf("Android", "Compose", "Kotlin"),
                mediaUri = "android.resource://com.edu.aismartjournal/${R.drawable.compose_migration}",
            ),
            onRemoveMedia = {},
            onDeleteNote = {},
            onAttachMedia = {},
            modifier = Modifier.padding(16.dp),
        )
    }
}