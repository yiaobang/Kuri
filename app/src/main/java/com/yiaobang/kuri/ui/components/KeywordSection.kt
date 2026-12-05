package com.yiaobang.kuri.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(stringResource(R.string.keyword_title), style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.keyword_forward_all))
                    Text(
                        stringResource(R.string.keyword_forward_all_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                Switch(checked = forwardAll, onCheckedChange = onToggleForwardAll)
            }

            if (!forwardAll && keywords.none { it.enabled }) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.keyword_empty_warning),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                )
            }

            Spacer(Modifier.height(12.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                items(items = keywords, key = { it.id }, contentType = { "keyword" }) { keyword ->
                    FilterChip(
                        selected = keyword.enabled,
                        onClick = { onToggleKeyword(keyword.id) },
                        label = { Text(keyword.text) },
                        trailingIcon = {
                            IconButton(onClick = { onRemoveKeyword(keyword.id) }) {
                                Icon(
                                    Icons.Filled.Close,
                                    contentDescription = stringResource(R.string.keyword_remove),
                                )
                            }
                        },
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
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
            )
        }
    }
}
