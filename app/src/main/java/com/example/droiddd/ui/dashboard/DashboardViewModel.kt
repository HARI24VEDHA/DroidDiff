package com.example.droiddd.ui.dashboard

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.droiddd.data.apk.ApkMetadataExtractor
import com.example.droiddd.domain.model.ApkInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DashboardUiState(
    val v1ApkInfo: ApkInfo? = null,
    val v2ApkInfo: ApkInfo? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class DashboardViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    fun loadV1Apk(context: Context, uri: Uri, fileName: String) {
        viewModelScope.launch(Dispatchers.IO) {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val apkInfo = ApkMetadataExtractor.extractFromUri(context, uri, fileName)
                _uiState.update { it.copy(v1ApkInfo = apkInfo, isLoading = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = "Failed to load V1 APK: ${e.localizedMessage}") }
            }
        }
    }

    fun loadV2Apk(context: Context, uri: Uri, fileName: String) {
        viewModelScope.launch(Dispatchers.IO) {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val apkInfo = ApkMetadataExtractor.extractFromUri(context, uri, fileName)
                _uiState.update { it.copy(v2ApkInfo = apkInfo, isLoading = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = "Failed to load V2 APK: ${e.localizedMessage}") }
            }
        }
    }

    fun clearV1() {
        _uiState.update { it.copy(v1ApkInfo = null) }
    }

    fun clearV2() {
        _uiState.update { it.copy(v2ApkInfo = null) }
    }

    fun dismissError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
