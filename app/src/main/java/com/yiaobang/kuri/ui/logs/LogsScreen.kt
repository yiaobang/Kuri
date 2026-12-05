package com.yiaobang.kuri.ui.logs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yiaobang.kuri.R
import com.yiaobang.kuri.data.ForwardLog
import com.yiaobang.kuri.data.ForwardStatus
import com.yiaobang.kuri.ui.components.ForwardLogItem
import com.yiaobang.kuri.ui.theme.KuriTheme

@Composable
fun LogsRoute(
    viewModel: LogsViewModel,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) {
        viewModel.refresh()
        viewModel.effects.collect { effect -> snackbarHostState.showSnackbar(effect.text) }
    }
    LogsScreen(
        uiState = uiState,
        modifier = modifier,
        onRetry = viewModel::retry,
        onClear = viewModel::clear,
        onRefresh = viewModel::refresh,
    )
}

@Composable
fun LogsScreen(
    uiState: LogsUiState,
    modifier: Modifier = Modifier,
    onRetry: (ForwardLog) -> Unit = {},
    onClear: () -> Unit = {},
    onRefresh: () -> Unit = {},
) {
    if (uiState.logs.isEmpty()) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    stringResource(R.string.logs_empty),
                    style = MaterialTheme.typography.bodyLarge,
                )
                Spacer(Modifier.height(12.dp))
                Button(onClick = onRefresh) { Text(stringResource(R.string.log_refresh)) }
            }
        }
        return
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(
            items = uiState.logs,
            key = { it.id },
            contentType = { "forward_log" },
        ) { log ->
            ForwardLogItem(log = log, onRetry = onRetry)
        }
        item(key = "log_actions", contentType = "actions") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                TextButton(onClick = onRefresh) { Text(stringResource(R.string.log_refresh)) }
                TextButton(onClick = onClear) { Text(stringResource(R.string.log_clear)) }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun LogsScreenPreview() {
    KuriTheme {
        LogsScreen(
            uiState = LogsUiState(
                logs = listOf(
                    ForwardLog(
                        id = "preview",
                        sender = "+861069xxxx",
                        simLabel = "SIM 1",
                        body = "Your verification code is 123456",
                        matchedKeyword = "verification code",
                        receivedAt = System.currentTimeMillis(),
                        status = ForwardStatus.SENT,
                    ),
                ),
            ),
        )
    }
}
