package com.example.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.FinglishOutputTextStyle

@Composable
fun MinimalHeader(
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(34.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(
            text = stringResource(R.string.header_title),
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.sp,
            ),
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(horizontal = 4.dp),
        )
    }
}

@Composable
fun MinimalInputBox(
    inputText: String,
    isBusy: Boolean,
    hasContentToClear: Boolean,
    onInputChanged: (String) -> Unit,
    onSubmitFromKeyboard: () -> Unit,
    onPasteClicked: () -> Unit,
    onClearClicked: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var isFocused by remember { mutableStateOf(false) }
    var shiftNewlinePending by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()

    val borderColor = if (isFocused) {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)
    } else {
        MaterialTheme.colorScheme.outline
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, borderColor),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            BasicTextField(
                value = inputText,
                onValueChange = { newText ->
                    // If a soft keyboard emits a single trailing newline on Enter (without Shift),
                    // convert immediately instead of inserting an extra line break.
                    val isSingleEnterTap = !shiftNewlinePending &&
                        newText.length == inputText.length + 1 &&
                        newText.endsWith("\n") &&
                        !inputText.endsWith("\n")

                    shiftNewlinePending = false

                    if (isSingleEnterTap) {
                        if (!isBusy && inputText.isNotBlank()) {
                            onSubmitFromKeyboard()
                        }
                    } else {
                        onInputChanged(newText)
                    }
                },
                enabled = !isBusy,
                textStyle = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = 17.sp,
                    lineHeight = 28.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    textDirection = TextDirection.ContentOrRtl,
                ),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                keyboardOptions = KeyboardOptions(
                    imeAction = ImeAction.Send,
                ),
                keyboardActions = KeyboardActions(
                    onSend = {
                        if (!isBusy) onSubmitFromKeyboard()
                    },
                    onGo = {
                        if (!isBusy) onSubmitFromKeyboard()
                    },
                ),
                modifier = Modifier
                    .fillMaxSize()
                    .onFocusChanged { isFocused = it.isFocused }
                    .onPreviewKeyEvent { keyEvent ->
                        if (
                            (keyEvent.key == Key.Enter || keyEvent.key == Key.NumPadEnter) &&
                            keyEvent.type == KeyEventType.KeyDown
                        ) {
                            if (keyEvent.isShiftPressed) {
                                shiftNewlinePending = true
                                false
                            } else {
                                if (!isBusy) onSubmitFromKeyboard()
                                true
                            }
                        } else {
                            false
                        }
                    }
                    .verticalScroll(scrollState)
                    .padding(
                        start = 18.dp,
                        end = 18.dp,
                        top = 18.dp,
                        bottom = 50.dp,
                    )
                    .testTag("input_text_field"),
                decorationBox = { innerTextField ->
                    Box(modifier = Modifier.fillMaxSize()) {
                        if (inputText.isEmpty()) {
                            Text(
                                text = stringResource(R.string.input_placeholder),
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontSize = 17.sp,
                                    lineHeight = 28.sp,
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                            )
                        }
                        innerTextField()
                    }
                },
            )

            // Sleek icon-only corner controls (Paste when empty, Clear when populated)
            Row(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (inputText.isEmpty()) {
                    IconButton(
                        onClick = onPasteClicked,
                        enabled = !isBusy,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("paste_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentPaste,
                            contentDescription = stringResource(R.string.cd_paste_button),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                } else if (hasContentToClear) {
                    IconButton(
                        onClick = onClearClicked,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("clear_input_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.cd_clear_all_button),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CompactConvertButton(
    isBusy: Boolean,
    isInputBlank: Boolean,
    onConvertClicked: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Button(
        onClick = onConvertClicked,
        enabled = !isBusy,
        shape = MaterialTheme.shapes.medium,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isInputBlank && !isBusy) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.78f)
            } else {
                MaterialTheme.colorScheme.primary
            },
            contentColor = MaterialTheme.colorScheme.onPrimary,
            disabledContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
            disabledContentColor = MaterialTheme.colorScheme.onPrimary,
        ),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 0.dp),
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .testTag("convert_button"),
    ) {
        AnimatedContent(
            targetState = isBusy,
            transitionSpec = { fadeIn(tween(150)) togetherWith fadeOut(tween(120)) },
            label = "convert_button_state",
        ) { loading ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp,
                    )
                    Text(
                        text = stringResource(R.string.action_converting),
                        style = MaterialTheme.typography.labelLarge,
                    )
                } else {
                    Text(
                        text = stringResource(R.string.action_convert),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}

@Composable
fun MinimalOutputBox(
    conversionState: ConversionUiState,
    displayedOutput: String,
    copiedRecently: Boolean,
    hasContentToClear: Boolean,
    onCopyClicked: () -> Unit,
    onClearClicked: () -> Unit,
    onRetryClicked: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val hasOutput = displayedOutput.isNotBlank()
    val scrollState = rememberScrollState()

    val borderColor = when {
        conversionState is ConversionUiState.Error -> MaterialTheme.colorScheme.error.copy(alpha = 0.55f)
        hasOutput -> MaterialTheme.colorScheme.primary.copy(alpha = 0.38f)
        else -> MaterialTheme.colorScheme.outline
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, borderColor),
    ) {
        // Strictly Left-to-Right container for Finglish output with corner icon actions
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Box(modifier = Modifier.fillMaxSize()) {
                when (conversionState) {
                    ConversionUiState.Idle -> {
                        Text(
                            text = stringResource(R.string.output_placeholder),
                            style = FinglishOutputTextStyle.copy(
                                fontWeight = FontWeight.Normal,
                                textDirection = TextDirection.Ltr,
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 18.dp, vertical = 18.dp),
                        )
                    }

                    ConversionUiState.Loading -> {
                        CircularProgressIndicator(
                            modifier = Modifier
                                .size(24.dp)
                                .align(Alignment.Center),
                            color = MaterialTheme.colorScheme.primary,
                            strokeWidth = 2.2.dp,
                        )
                    }

                    is ConversionUiState.Streaming,
                    is ConversionUiState.Success -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(scrollState)
                                .padding(
                                    start = 18.dp,
                                    end = 18.dp,
                                    top = 18.dp,
                                    bottom = 52.dp,
                                ),
                        ) {
                            SelectionContainer {
                                Text(
                                    text = if (conversionState is ConversionUiState.Streaming) {
                                        "$displayedOutput▍"
                                    } else {
                                        displayedOutput
                                    },
                                    style = FinglishOutputTextStyle.copy(
                                        textDirection = TextDirection.Ltr,
                                    ),
                                    textAlign = TextAlign.Start,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("output_text"),
                                )
                            }
                        }
                    }

                    is ConversionUiState.Error -> {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            MinimalErrorView(
                                error = conversionState.error,
                                onRetryClicked = onRetryClicked,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(
                                        start = 18.dp,
                                        end = 18.dp,
                                        top = 18.dp,
                                        bottom = 52.dp,
                                    ),
                            )
                        }
                    }
                }

                // Clean icon-only Copy & Clear controls tucked in the bottom-end corner
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AnimatedVisibility(
                        visible = hasContentToClear,
                        enter = fadeIn(tween(140)),
                        exit = fadeOut(tween(120)),
                    ) {
                        IconButton(
                            onClick = onClearClicked,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("clear_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = stringResource(R.string.cd_clear_all_button),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }

                    AnimatedVisibility(
                        visible = hasOutput,
                        enter = fadeIn(tween(140)),
                        exit = fadeOut(tween(120)),
                    ) {
                        IconButton(
                            onClick = onCopyClicked,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("copy_button"),
                        ) {
                            AnimatedContent(
                                targetState = copiedRecently,
                                transitionSpec = { fadeIn(tween(140)) togetherWith fadeOut(tween(120)) },
                                label = "copy_icon_state",
                            ) { copied ->
                                Icon(
                                    imageVector = if (copied) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                                    contentDescription = stringResource(R.string.cd_copy_output_button),
                                    tint = if (copied) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    },
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MinimalErrorView(
    error: ConversionError,
    onRetryClicked: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val message = when (error) {
        ConversionError.EmptyInput -> stringResource(R.string.error_empty_input)
        ConversionError.EmptyResponse -> stringResource(R.string.error_empty_response)
        ConversionError.Timeout -> stringResource(R.string.error_timeout)
        is ConversionError.ApiError -> {
            val prefix = stringResource(R.string.error_generic_prefix)
            val detail = error.detail?.takeIf { it.isNotBlank() }
            if (detail != null) "$prefix$detail" else prefix.trimEnd(':', ' ')
        }
    }

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error,
            modifier = Modifier
                .weight(1f)
                .testTag("error_message"),
        )

        if (error !is ConversionError.EmptyInput) {
            IconButton(
                onClick = onRetryClicked,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("retry_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = stringResource(R.string.cd_retry_button),
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}
