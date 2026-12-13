package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.FinglishTransliterator
import java.net.SocketTimeoutException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val TAG = "FinglishViewModel"
private const val COPIED_BADGE_DURATION_MS = 1_800L

sealed interface ConversionError {
    data object EmptyInput : ConversionError
    data object EmptyResponse : ConversionError
    data object Timeout : ConversionError
    data class ApiError(val detail: String?) : ConversionError
}

sealed interface ConversionUiState {
    data object Idle : ConversionUiState
    data object Loading : ConversionUiState
    data class Streaming(val outputText: String) : ConversionUiState
    data class Success(val outputText: String) : ConversionUiState
    data class Error(val error: ConversionError) : ConversionUiState
}

data class FinglishScreenState(
    val inputText: String = "",
    val conversionState: ConversionUiState = ConversionUiState.Idle,
    val copiedRecently: Boolean = false,
) {
    val displayedOutput: String
        get() = when (val state = conversionState) {
            is ConversionUiState.Streaming -> state.outputText
            is ConversionUiState.Success -> state.outputText
            else -> ""
        }

    val isBusy: Boolean
        get() = conversionState is ConversionUiState.Loading ||
            conversionState is ConversionUiState.Streaming

    val hasContentToClear: Boolean
        get() = inputText.isNotEmpty() ||
            displayedOutput.isNotEmpty() ||
            conversionState is ConversionUiState.Error
}

class FinglishViewModel(
    private val transliterator: FinglishTransliterator = FinglishTransliterator(),
) : ViewModel() {

    private val _uiState = MutableStateFlow(FinglishScreenState())
    val uiState: StateFlow<FinglishScreenState> = _uiState.asStateFlow()

    private var conversionJob: Job? = null
    private var copiedResetJob: Job? = null

    fun onInputChanged(newText: String) {
        _uiState.update { current ->
            val nextConversionState = if (
                current.conversionState is ConversionUiState.Error &&
                current.conversionState.error is ConversionError.EmptyInput
            ) {
                ConversionUiState.Idle
            } else {
                current.conversionState
            }
            current.copy(
                inputText = newText,
                conversionState = nextConversionState,
            )
        }
    }

    fun convertToFinglish() {
        val sourceText = _uiState.value.inputText.trim()
        if (sourceText.isEmpty()) {
            _uiState.update {
                it.copy(conversionState = ConversionUiState.Error(ConversionError.EmptyInput))
            }
            return
        }

        conversionJob?.cancel()
        copiedResetJob?.cancel()

        conversionJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    conversionState = ConversionUiState.Loading,
                    copiedRecently = false,
                )
            }

            try {
                val result = transliterator.transliterate(sourceText)
                if (result.isNotBlank()) {
                    _uiState.update {
                        it.copy(conversionState = ConversionUiState.Success(result))
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            conversionState = ConversionUiState.Error(ConversionError.EmptyResponse)
                        )
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Finglish conversion timed out", e)
                _uiState.update {
                    it.copy(conversionState = ConversionUiState.Error(ConversionError.Timeout))
                }
            } catch (e: SocketTimeoutException) {
                Log.e(TAG, "Finglish network request timed out", e)
                _uiState.update {
                    it.copy(conversionState = ConversionUiState.Error(ConversionError.Timeout))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Finglish conversion failed", e)
                _uiState.update {
                    it.copy(
                        conversionState = ConversionUiState.Error(
                            ConversionError.ApiError(e.localizedMessage)
                        )
                    )
                }
            }
        }
    }

    fun clearAll() {
        conversionJob?.cancel()
        copiedResetJob?.cancel()
        _uiState.value = FinglishScreenState()
    }

    fun onOutputCopied() {
        copiedResetJob?.cancel()
        _uiState.update { it.copy(copiedRecently = true) }
        copiedResetJob = viewModelScope.launch {
            delay(COPIED_BADGE_DURATION_MS)
            _uiState.update { it.copy(copiedRecently = false) }
        }
    }
}
