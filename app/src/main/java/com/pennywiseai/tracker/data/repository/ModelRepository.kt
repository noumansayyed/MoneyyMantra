package com.pennywiseai.tracker.data.repository

import android.content.Context
import android.os.Environment
import android.util.Log
import com.pennywiseai.tracker.core.Constants
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ModelRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    // Initialize as NOT_DOWNLOADED — SettingsViewModel will correct this on startup
    // This is a StateFlow (not just Flow) so .value is always accessible
    private val _modelState = MutableStateFlow(ModelState.NOT_DOWNLOADED)
    val modelState: StateFlow<ModelState> = _modelState.asStateFlow()

    fun getModelFile(): File {
        val file = File(
            context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS),
            Constants.ModelDownload.MODEL_FILE_NAME
        )
        Log.d("ModelRepository", "Model file path: ${file.absolutePath}")
        return file
    }

    fun isModelDownloaded(): Boolean {
        val modelFile = getModelFile()
        val exists = modelFile.exists()
        val size = if (exists) modelFile.length() else 0
        val expectedSize = Constants.ModelDownload.MODEL_SIZE_BYTES
        val minSize = minOf(
            (expectedSize * 0.95).toLong(),
            2L * 1024L * 1024L * 1024L
        )
        val isDownloaded = exists && size >= minSize
        Log.d("ModelRepository", "isModelDownloaded: exists=$exists, size=${size/1024/1024}MB, isDownloaded=$isDownloaded")
        return isDownloaded
    }

    fun updateModelState(state: ModelState) {
        Log.d("ModelRepository", "State: ${_modelState.value} → $state")
        _modelState.value = state
    }

    fun checkModelState() {
        val newState = if (isModelDownloaded()) ModelState.READY else ModelState.NOT_DOWNLOADED
        Log.d("ModelRepository", "checkModelState → $newState")
        _modelState.value = newState
    }

    fun deleteModel(): Boolean {
        val modelFile = getModelFile()
        return if (modelFile.exists()) {
            val deleted = modelFile.delete()
            if (deleted) _modelState.value = ModelState.NOT_DOWNLOADED
            deleted
        } else false
    }
}

enum class ModelState {
    NOT_DOWNLOADED,
    DOWNLOADING,
    READY,
    LOADING,
    ERROR
}