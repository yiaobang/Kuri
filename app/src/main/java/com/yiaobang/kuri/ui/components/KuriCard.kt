package com.yiaobang.kuri.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.yiaobang.kuri.ui.theme.IceHairlineBorder

/** Shared card surface: 20dp radius, airy padding, 1dp translucent ice border. */
@Composable
fun KuriCard(
    modifier: Modifier = Modifier,
    contentPadding: Dp = 20.dp,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerLowest,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    borderColor: Color = IceHairlineBorder,
    containerBrush: Brush? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(20.dp)
    Card(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (containerBrush != null) Modifier.background(containerBrush, shape)
                else Modifier,
            ),
        shape = shape,
        border = BorderStroke(1.dp, borderColor),
        colors = CardDefaults.cardColors(
            containerColor = if (containerBrush != null) Color.Transparent else containerColor,
            contentColor = contentColor,
        ),
    ) {
        Column(modifier = Modifier.padding(contentPadding), content = content)
    }
}
