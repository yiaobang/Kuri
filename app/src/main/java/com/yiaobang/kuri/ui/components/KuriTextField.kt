package com.yiaobang.kuri.ui.components

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.unit.dp
import com.yiaobang.kuri.ui.theme.KuriTheme

/**
 * Shared filled text field: 12dp corners, theme-aware input surface and no underline.
 * Used by the SMTP sheet and the keyword rule editor.
 *
 * Keeps the legacy value/onValueChange contract, but is backed by the
 * state-based Material 3 [TextField] so masking works through the
 * non-deprecated [OutputTransformation] API (the String-based overload only
 * offers the deprecated [androidx.compose.ui.text.input.VisualTransformation]).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KuriTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: @Composable (() -> Unit)? = null,
    placeholder: @Composable (() -> Unit)? = null,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    supportingText: @Composable (() -> Unit)? = null,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    singleLine: Boolean = false,
    outputTransformation: OutputTransformation? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
) {
    val state = rememberSaveable(saver = TextFieldState.Saver) {
        TextFieldState(initialText = value, initialSelection = TextRange(value.length))
    }
    val latestOnValueChange by rememberUpdatedState(onValueChange)

    // External value changes (config loaded from storage after the first
    // frame, cleared fields) are pushed into the state; typed edits flow
    // back out through the snapshotFlow collector below. The equality check
    // keeps the cursor untouched for user typing, which is already reflected
    // by the callback round-trip.
    LaunchedEffect(value) {
        if (state.text.toString() != value) state.setTextAndPlaceCursorAtEnd(value)
    }
    LaunchedEffect(state) {
        snapshotFlow { state.text }.collect { latestOnValueChange(it.toString()) }
    }

    val inputFieldColor = KuriTheme.colors.inputField
    TextField(
        state = state,
        modifier = modifier,
        enabled = enabled,
        readOnly = readOnly,
        label = { label?.invoke() },
        placeholder = placeholder,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        supportingText = supportingText,
        outputTransformation = outputTransformation,
        keyboardOptions = keyboardOptions,
        lineLimits = if (singleLine) {
            TextFieldLineLimits.SingleLine
        } else {
            TextFieldLineLimits.Default
        },
        shape = RoundedCornerShape(12.dp),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = inputFieldColor,
            unfocusedContainerColor = inputFieldColor,
            disabledContainerColor = inputFieldColor,
            errorContainerColor = inputFieldColor,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            disabledIndicatorColor = Color.Transparent,
            errorIndicatorColor = Color.Transparent,
            focusedTextColor = MaterialTheme.colorScheme.onSurface,
            unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
            focusedLabelColor = MaterialTheme.colorScheme.primary,
            unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
            focusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
            unfocusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
            focusedSupportingTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
            unfocusedSupportingTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
            cursorColor = MaterialTheme.colorScheme.primary,
        ),
    )
}

/**
 * 1:1 bullet masking — the [OutputTransformation] equivalent of the
 * deprecated [androidx.compose.ui.text.input.PasswordVisualTransformation].
 * The stored text stays raw; only the presented text is obfuscated.
 */
val PasswordObfuscation: OutputTransformation = OutputTransformation {
    if (length > 0) replace(0, length, BULLET.repeat(length))
}

private const val BULLET = "•"
