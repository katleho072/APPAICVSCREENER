package com.example.airesumescreener.model


// ---------------------------------------------------------------------------
// Request models (sent TO the Python API)
// ---------------------------------------------------------------------------

data class CandidateInput(
    val id: String,
    val text: String
)

data class WeightsInput(
    val skills: Float = 0.40f,
    val experience: Float = 0.20f,
    val education: Float = 0.15f,
    val title: Float = 0.15f,
    val soft_skills: Float = 0.10f
)

data class AnalyzeRequest(
    val job_description: String,
    val candidates: List<CandidateInput>,
    val weights: WeightsInput? = null
)

// ---------------------------------------------------------------------------
// Response models (received FROM the Python API)
// ---------------------------------------------------------------------------

data class SectionScoreOut(
    val score: Float,
    val matched: List<String> = emptyList(),
    val missing: List<String> = emptyList(),
    val detail: String = ""
)

data class CandidateResultOut(
    val candidate_id: String,
    val total_score: Float,
    val rank: Int,
    val explanation: String,
    val breakdown: Map<String, SectionScoreOut>
)

data class AnalyzeResponse(
    val total_candidates: Int,
    val results: List<CandidateResultOut>
)

data class HealthResponse(
    val status: String,
    val model_loaded: Boolean
)

// ---------------------------------------------------------------------------
// Local UI models (used inside the app only)
// ---------------------------------------------------------------------------

data class Job(
    val id: String,
    val title: String,
    val description: String,
    val weights: WeightsInput = WeightsInput(),
    val createdAt: Long = System.currentTimeMillis()
)
