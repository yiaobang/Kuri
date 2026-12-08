package com.yiaobang.kuri.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.yiaobang.kuri.ui.theme.KuriTheme

/** Small, low-emphasis status capsule used throughout the flat information architecture. */
enum class StatusPillTone { Positive, Warning, Neutral }

@Composable
fun StatusPill(
    text: String,
    modifier: Modifier = Modifier,
    tone: StatusPillTone = StatusPillTone.Neutral,
) {
    val container = when (tone) {
        StatusPillTone.Positive -> KuriTheme.colors.successContainer.copy(alpha = 0.55f)
        StatusPillTone.Warning -> KuriTheme.colors.warningContainer.copy(alpha = 0.55f)
        StatusPillTone.Neutral -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
    }
    val content = when (tone) {
        StatusPillTone.Positive -> KuriTheme.colors.onSuccessContainer
        StatusPillTone.Warning -> KuriTheme.colors.onWarningContainer
        StatusPillTone.Neutral -> MaterialTheme.colorScheme.onPrimaryContainer
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = container,
        contentColor = content,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
        )
    }
}

/** Compact section heading with a themed, outlined-style glyph supplied by the caller. */
@Composable
fun SectionHeading(
    text: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp),
        )
        Text(
            text = text,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}
