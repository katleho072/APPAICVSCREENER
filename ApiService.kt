package com.example.airesumescreener.network


import com.example.airesumescreener.model.AnalyzeRequest
import com.example.airesumescreener.model.AnalyzeResponse
import com.example.airesumescreener.model.HealthResponse
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    @GET("health")
    suspend fun health(): Response<HealthResponse>

    /**
     * Analyze CVs as plain text (used when we already have extracted text)
     */
    @POST("analyze")
    suspend fun analyze(@Body request: AnalyzeRequest): Response<AnalyzeResponse>

    /**
     * Upload raw CV files (PDF or DOCX) directly.
     * The Python service extracts text and scores them.
     */
    @Multipart
    @POST("analyze/files")
    suspend fun analyzeFiles(
        @Part("job_description") jobDescription: RequestBody,
        @Part("weights_skills") weightsSkills: RequestBody,
        @Part("weights_experience") weightsExperience: RequestBody,
        @Part("weights_education") weightsEducation: RequestBody,
        @Part("weights_title") weightsTitle: RequestBody,
        @Part("weights_soft_skills") weightsSoftSkills: RequestBody,
        @Part files: List<MultipartBody.Part>
    ): Response<AnalyzeResponse>
}
