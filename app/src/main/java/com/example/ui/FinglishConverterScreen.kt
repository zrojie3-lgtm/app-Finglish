package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import kotlinx.coroutines.launch

@Composable
fun FinglishConverterScreen(
    viewModel: FinglishViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    val copiedMessage = stringResource(R.string.snackbar_copied)
    val pastedMessage = stringResource(R.string.snackbar_pasted)
    val clipboardEmptyMessage = stringResource(R.string.snackbar_clipboard_empty)

    fun showFeedback(message: String) {
        coroutineScope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(
                message = message,
                duration = SnackbarDuration.Short,
            )
        }
    }

    fun triggerConvert() {
        keyboardController?.hide()
        focusManager.clearFocus()
        viewModel.convertToFinglish()
    }

    fun copyOutputToClipboard() {
        val textToCopy = uiState.displayedOutput
        if (textToCopy.isBlank()) return
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText("Finglish", textToCopy))
        viewModel.onOutputCopied()
        showFeedback(copiedMessage)
    }

    fun pasteFromClipboard() {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        val pastedText = clipboard?.primaryClip
            ?.takeIf { it.itemCount > 0 }
            ?.getItemAt(0)
            ?.coerceToText(context)
            ?.toString()
            ?.trim()

        if (!pastedText.isNullOrEmpty()) {
            viewModel.onInputChanged(pastedText)
            showFeedback(pastedMessage)
        } else {
            showFeedback(clipboardEmptyMessage)
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    shape = MaterialTheme.shapes.medium,
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                )
            }
        },
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            val isWideLayout = maxWidth >= 760.dp

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = if (isWideLayout) 1040.dp else 620.dp)
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                MinimalHeader()

                if (isWideLayout) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        MinimalInputBox(
                            inputText = uiState.inputText,
                            isBusy = uiState.isBusy,
                            hasContentToClear = uiState.hasContentToClear,
                            onInputChanged = viewModel::onInputChanged,
                            onSubmitFromKeyboard = ::triggerConvert,
                            onPasteClicked = ::pasteFromClipboard,
                            onClearClicked = {
                                focusManager.clearFocus()
                                viewModel.clearAll()
                            },
                            modifier = Modifier.weight(1f),
                        )

                        MinimalOutputBox(
                            conversionState = uiState.conversionState,
                            displayedOutput = uiState.displayedOutput,
                            copiedRecently = uiState.copiedRecently,
                            hasContentToClear = uiState.hasContentToClear,
                            onCopyClicked = ::copyOutputToClipboard,
                            onClearClicked = {
                                focusManager.clearFocus()
                                viewModel.clearAll()
                            },
                            onRetryClicked = ::triggerConvert,
                            modifier = Modifier.weight(1f),
                        )
                    }

                    CompactConvertButton(
                        isBusy = uiState.isBusy,
                        isInputBlank = uiState.inputText.isBlank(),
                        onConvertClicked = ::triggerConvert,
                    )
                } else {
                    MinimalInputBox(
                        inputText = uiState.inputText,
                        isBusy = uiState.isBusy,
                        hasContentToClear = uiState.hasContentToClear,
                        onInputChanged = viewModel::onInputChanged,
                        onSubmitFromKeyboard = ::triggerConvert,
                        onPasteClicked = ::pasteFromClipboard,
                        onClearClicked = {
                            focusManager.clearFocus()
                            viewModel.clearAll()
                        },
                        modifier = Modifier.weight(1f),
                    )

                    CompactConvertButton(
                        isBusy = uiState.isBusy,
                        isInputBlank = uiState.inputText.isBlank(),
                        onConvertClicked = ::triggerConvert,
                    )

                    MinimalOutputBox(
                        conversionState = uiState.conversionState,
                        displayedOutput = uiState.displayedOutput,
                        copiedRecently = uiState.copiedRecently,
                        hasContentToClear = uiState.hasContentToClear,
                        onCopyClicked = ::copyOutputToClipboard,
                        onClearClicked = {
                            focusManager.clearFocus()
                            viewModel.clearAll()
                        },
                        onRetryClicked = ::triggerConvert,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}
