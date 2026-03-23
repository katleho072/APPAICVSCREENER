package com.example.airesumescreener.viewModel
import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.airesumescreener.model.AnalyzeResponse
import com.example.airesumescreener.model.Job
import com.example.airesumescreener.model.WeightsInput
import com.example.airesumescreener.network.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.File
import java.io.FileOutputStream
import java.util.UUID


sealed class UiState<out T> {
    object Idle    : UiState<Nothing>()
    object Loading : UiState<Nothing>()
    data class Success<T>(val data: T) : UiState<T>()
    data class Error(val message: String) : UiState<Nothing>()
}

class ResumeViewModel : ViewModel() {

    private val api = RetrofitClient.instance

    // Jobs list
    private val _jobs = MutableStateFlow<List<Job>>(emptyList())
    val jobs: StateFlow<List<Job>> = _jobs

    // Analysis state
    private val _analyzeState = MutableStateFlow<UiState<AnalyzeResponse>>(UiState.Idle)
    val analyzeState: StateFlow<UiState<AnalyzeResponse>> = _analyzeState

    // Selected files
    private val _selectedFiles = MutableStateFlow<List<Uri>>(emptyList())
    val selectedFiles: StateFlow<List<Uri>> = _selectedFiles

    // ---------------------------------------------------------------------------
    // Job management
    // ---------------------------------------------------------------------------

    fun createJob(title: String, description: String, weights: WeightsInput): Job {
        val job = Job(
            id          = UUID.randomUUID().toString(),
            title       = title,
            description = description,
            weights     = weights
        )
        _jobs.value = _jobs.value + job
        return job
    }

    fun deleteJob(jobId: String) {
        _jobs.value = _jobs.value.filter { it.id != jobId }
    }

    fun getJob(jobId: String): Job? = _jobs.value.find { it.id == jobId }

    // ---------------------------------------------------------------------------
    // File management
    // ---------------------------------------------------------------------------

    fun setSelectedFiles(uris: List<Uri>) { _selectedFiles.value = uris }

    fun clearFiles() { _selectedFiles.value = emptyList() }

    // ---------------------------------------------------------------------------
    // State management
    // ---------------------------------------------------------------------------

    fun resetState() { _analyzeState.value = UiState.Idle }

    // ---------------------------------------------------------------------------
    // API — analyze files
    // ---------------------------------------------------------------------------

    fun analyzeFiles(context: Context, job: Job) {
        val uris = _selectedFiles.value
        if (uris.isEmpty()) {
            _analyzeState.value = UiState.Error("No files selected.")
            return
        }

        _analyzeState.value = UiState.Loading

        viewModelScope.launch {
            try {
                val parts = uris.mapNotNull { uriToMultipart(context, it) }

                if (parts.isEmpty()) {
                    _analyzeState.value = UiState.Error(
                        "Could not read any files. Make sure they are PDF or DOCX."
                    )
                    return@launch
                }

                val w     = job.weights
                val plain = "text/plain".toMediaType()

                val response = api.analyzeFiles(
                    jobDescription    = job.description.toRequestBody(plain),
                    weightsSkills     = w.skills.toString().toRequestBody(plain),
                    weightsExperience = w.experience.toString().toRequestBody(plain),
                    weightsEducation  = w.education.toString().toRequestBody(plain),
                    weightsTitle      = w.title.toString().toRequestBody(plain),
                    weightsSoftSkills = w.soft_skills.toString().toRequestBody(plain),
                    files             = parts,
                )

                if (response.isSuccessful && response.body() != null) {
                    _analyzeState.value = UiState.Success(response.body()!!)
                } else {
                    _analyzeState.value = UiState.Error(
                        "Server error ${response.code()}: ${response.message()}"
                    )
                }

            } catch (e: Exception) {
                _analyzeState.value = UiState.Error(
                    "Connection failed: ${e.localizedMessage ?: "Check that the Python API is running."}"
                )
            }
        }
    }

    // ---------------------------------------------------------------------------
    // Helper — URI to MultipartBody.Part
    // ---------------------------------------------------------------------------

    private fun uriToMultipart(context: Context, uri: Uri): MultipartBody.Part? {
        return try {
            val fileName = getFileName(context, uri) ?: return null
            val ext      = fileName.substringAfterLast('.', "").lowercase()
            if (ext !in listOf("pdf", "docx")) return null

            val mime = if (ext == "pdf") "application/pdf"
            else "application/vnd.openxmlformats-officedocument.wordprocessingml.document"

            val inputStream = context.contentResolver.openInputStream(uri) ?: return null
            val tempFile    = File(context.cacheDir, fileName)
            FileOutputStream(tempFile).use { out -> inputStream.copyTo(out) }

            MultipartBody.Part.createFormData(
                "files", fileName,
                tempFile.asRequestBody(mime.toMediaType())
            )
        } catch (e: Exception) {
            null
        }
    }

    private fun getFileName(context: Context, uri: Uri): String? {
        var name: String? = null
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (cursor.moveToFirst() && idx >= 0) name = cursor.getString(idx)
        }
        return name
    }
}




/*

sealed class UiState<out T> {
    object Idle    : UiState<Nothing>()
    object Loading : UiState<Nothing>()
    data class Success<T>(val data: T) : UiState<T>()
    data class Error(val message: String) : UiState<Nothing>()
}

class ResumeViewModel : ViewModel() {

    private val api = RetrofitClient.instance

    // ---------------------------------------------------------------------------
    // Jobs list (stored locally in memory — Phase 6 will add DB)
    // ---------------------------------------------------------------------------
    private val _jobs = MutableStateFlow<List<Job>>(emptyList())
    val jobs: StateFlow<List<Job>> = _jobs

    // ---------------------------------------------------------------------------
    // Analysis state
    // ---------------------------------------------------------------------------
    private val _analyzeState = MutableStateFlow<UiState<AnalyzeResponse>>(UiState.Idle)
    val analyzeState: StateFlow<UiState<AnalyzeResponse>> = _analyzeState

    // ---------------------------------------------------------------------------
    // Selected files for upload
    // ---------------------------------------------------------------------------
    private val _selectedFiles = MutableStateFlow<List<Uri>>(emptyList())
    val selectedFiles: StateFlow<List<Uri>> = _selectedFiles

    // ---------------------------------------------------------------------------
    // Job management
    // ---------------------------------------------------------------------------

    fun createJob(title: String, description: String, weights: WeightsInput): Job {
        val job = Job(
            id          = UUID.randomUUID().toString(),
            title       = title,
            description = description,
            weights     = weights,
        )
        _jobs.value = _jobs.value + job
        return job
    }

    fun deleteJob(jobId: String) {
        _jobs.value = _jobs.value.filter { it.id != jobId }
    }

    // ---------------------------------------------------------------------------
    // File selection
    // ---------------------------------------------------------------------------

    fun setSelectedFiles(uris: List<Uri>) {
        _selectedFiles.value = uris
    }

    fun clearSelectedFiles() {
        _selectedFiles.value = emptyList()
    }

    // ---------------------------------------------------------------------------
    // API calls
    // ---------------------------------------------------------------------------

    fun analyzeFiles(context: Context, job: Job) {
        val uris = _selectedFiles.value
        if (uris.isEmpty()) {
            _analyzeState.value = UiState.Error("No files selected.")
            return
        }

        _analyzeState.value = UiState.Loading

        viewModelScope.launch {
            try {
                val parts = uris.mapNotNull { uri ->
                    uriToMultipart(context, uri)
                }

                if (parts.isEmpty()) {
                    _analyzeState.value = UiState.Error("Could not read any CV files.")
                    return@launch
                }

                val w = job.weights
                val response = api.analyzeFiles(
                    jobDescription    = job.description.toRequestBody("text/plain".toMediaType()),
                    weightsSkills     = w.skills.toString().toRequestBody("text/plain".toMediaType()),
                    weightsExperience = w.experience.toString().toRequestBody("text/plain".toMediaType()),
                    weightsEducation  = w.education.toString().toRequestBody("text/plain".toMediaType()),
                    weightsTitle      = w.title.toString().toRequestBody("text/plain".toMediaType()),
                    weightsSoftSkills = w.soft_skills.toString().toRequestBody("text/plain".toMediaType()),
                    files             = parts,
                )

                if (response.isSuccessful && response.body() != null) {
                    _analyzeState.value = UiState.Success(response.body()!!)
                } else {
                    _analyzeState.value = UiState.Error(
                        "Server error: ${response.code()} ${response.message()}"
                    )
                }
            } catch (e: Exception) {
                _analyzeState.value = UiState.Error(
                    "Connection failed: ${e.localizedMessage ?: "Unknown error"}"
                )
            }
        }
    }

    fun resetAnalyzeState() {
        _analyzeState.value = UiState.Idle
    }

    // ---------------------------------------------------------------------------
    // Helper — convert URI → MultipartBody.Part
    // ---------------------------------------------------------------------------

    private fun uriToMultipart(context: Context, uri: Uri): MultipartBody.Part? {
        return try {
            val fileName  = getFileName(context, uri) ?: "cv_${System.currentTimeMillis()}.pdf"
            val mimeType  = context.contentResolver.getType(uri) ?: "application/octet-stream"
            val inputStream = context.contentResolver.openInputStream(uri) ?: return null

            // Copy to temp file (Retrofit needs a File, not a stream)
            val tempFile = File(context.cacheDir, fileName)
            FileOutputStream(tempFile).use { out -> inputStream.copyTo(out) }

            val requestBody = tempFile.asRequestBody(mimeType.toMediaType())
            MultipartBody.Part.createFormData("files", fileName, requestBody)
        } catch (e: Exception) {
            null
        }
    }

    private fun getFileName(context: Context, uri: Uri): String? {
        var name: String? = null
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (cursor.moveToFirst() && idx >= 0) {
                name = cursor.getString(idx)
            }
        }
        return name
    }
}
*/

