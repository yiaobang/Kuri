package com.yiaobang.kuri.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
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

@Composable
fun StatusCheckCard(
    title: String,
    modifier: Modifier = Modifier,
    icon: @Composable () -> Unit = {},
    content: @Composable ColumnScope.() -> Unit,
) {
    KuriCard(modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            icon()
            Spacer(Modifier.width(8.dp))
            Text(text = title, style = MaterialTheme.typography.titleMedium)
        }
        Spacer(Modifier.height(8.dp))
        Column(content = content)
    }
}

@Composable
fun StatusRow(
    label: String,
    ok: Boolean,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        StatusIcon(ok = ok)
        Spacer(Modifier.width(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f),
        )
        if (actionLabel != null && onAction != null && !ok) {
            TextButton(onClick = onAction) { Text(actionLabel) }
        }
    }
}

@Composable
private fun StatusIcon(ok: Boolean, modifier: Modifier = Modifier) {
    val glyph: ImageVector = if (ok) Icons.Filled.CheckCircle else Icons.Filled.Warning
    val tint = if (ok) {
        KuriTheme.colors.success
    } else {
        KuriTheme.colors.warning
    }
    Icon(
        imageVector = glyph,
        contentDescription = stringResource(if (ok) R.string.status_ok else R.string.status_missing),
        tint = tint,
        modifier = modifier.size(18.dp),
    )
}
