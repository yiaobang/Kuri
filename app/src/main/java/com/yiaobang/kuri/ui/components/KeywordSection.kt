package com.yiaobang.kuri.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.yiaobang.kuri.R
import com.yiaobang.kuri.data.Keyword
import com.yiaobang.kuri.ui.theme.IceHairlineBorder

@Composable
fun KeywordSection(
    keywords: List<Keyword>,
    forwardAll: Boolean,
    modifier: Modifier = Modifier,
    onToggleForwardAll: (Boolean) -> Unit,
    onToggleKeyword: (String) -> Unit,
    onRemoveKeyword: (String) -> Unit,
    onAddKeyword: (String) -> Unit,
) {
    var draft by rememberSaveable { mutableStateOf("") }
    val addKeyword = {
        if (draft.isNotBlank()) {
            onAddKeyword(draft)
            draft = ""
        }
    }

    KuriCard(modifier = modifier) {
        Text(stringResource(R.string.keyword_title), style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.keyword_forward_all))
                Text(
                    stringResource(R.string.keyword_forward_all_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(checked = forwardAll, onCheckedChange = onToggleForwardAll)
        }

        // Forward-all bypasses the rules entirely, so hide the whole config area.
        AnimatedVisibility(
            visible = !forwardAll,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically(),
        ) {
            Column {
                if (keywords.none { it.enabled }) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.keyword_empty_warning),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }

                Spacer(Modifier.height(12.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    keywords.forEach { keyword ->
                        // Custom capsule: label toggles the rule, the × sits
                        // inside the same rounded container on the right.
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (keyword.enabled) {
                                MaterialTheme.colorScheme.secondaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            },
                            contentColor = if (keyword.enabled) {
                                MaterialTheme.colorScheme.onSecondaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            border = androidx.compose.foundation.BorderStroke(1.dp, IceHairlineBorder),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = keyword.text,
                                    style = MaterialTheme.typography.labelLarge,
                                    modifier = Modifier
                                        .clickable { onToggleKeyword(keyword.id) }
                                        .padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                                )
                                IconButton(
                                    onClick = { onRemoveKeyword(keyword.id) },
                                    modifier = Modifier.size(22.dp),
                                ) {
                                    Icon(
                                        Icons.Filled.Close,
                                        contentDescription = stringResource(R.string.keyword_remove),
                                        modifier = Modifier.size(14.dp),
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    KuriTextField(
                        value = draft,
                        onValueChange = { draft = it },
                        label = { Text(stringResource(R.string.keyword_add_placeholder)) },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(Modifier.width(8.dp))
                    Button(onClick = addKeyword) { Text(stringResource(R.string.keyword_add)) }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.keyword_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
