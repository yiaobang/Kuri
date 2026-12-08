package com.yiaobang.kuri.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.yiaobang.kuri.R
import com.yiaobang.kuri.ui.theme.KuriTheme

/**
 * Flat, card-free environment row. The whole row may navigate to a related
 * settings page while the trailing action keeps the original permission flow.
 */
@Composable
fun StatusRow(
    label: String,
    ok: Boolean,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    onOpen: (() -> Unit)? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(if (onOpen != null) Modifier.clickable(onClick = onOpen) else Modifier)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        StatusIcon(ok = ok)
        Spacer(Modifier.width(10.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f),
        )
        if (!ok && actionLabel != null && onAction != null) {
            TextButton(onClick = onAction) { Text(actionLabel) }
        } else {
            StatusPill(
                text = stringResource(if (ok) R.string.status_ok else R.string.status_missing),
                tone = if (ok) StatusPillTone.Positive else StatusPillTone.Warning,
            )
        }
    }
}

@Composable
private fun StatusIcon(ok: Boolean, modifier: Modifier = Modifier) {
    val glyph: ImageVector = if (ok) Icons.Outlined.CheckCircle else Icons.Outlined.Warning
    val tint = if (ok) KuriTheme.colors.success else KuriTheme.colors.warning
    Icon(
        imageVector = glyph,
        contentDescription = stringResource(if (ok) R.string.status_ok else R.string.status_missing),
        tint = tint,
        modifier = modifier.size(18.dp),
    )
}
