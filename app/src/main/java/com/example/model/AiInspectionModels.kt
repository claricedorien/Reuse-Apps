package com.example.model

/**
 * Represents an image uploaded by the user during the Sell Item flow.
 */
data class UploadedProductImage(
    val id: String,
    val uriString: String,
    val fileName: String = "foto_barang.jpg",
    val fileSizeBytes: Long = 0L,
    val isPrimary: Boolean = false,
    val angleLabel: String = "Foto Utama"
)

/**
 * Result of the Gemini AI computer vision analysis on real product photos.
 */
data class AiQualityInspectionResult(
    val productName: String,
    val category: String,
    val conditionScore: Int,
    val conditionGrade: String,
    val overallCondition: String,
    val screenCondition: String? = null,
    val bodyCondition: String,
    val batteryHealth: String? = null,
    val aiRecommendation: String,
    val defects: List<String> = emptyList(),
    val highlights: List<String> = emptyList(),
    val suggestedPriceMin: Long,
    val suggestedPriceMax: Long,
    val recommendedPrice: Long,
    val description: String,
    val diagnosticAttributes: Map<String, String> = emptyMap()
)
