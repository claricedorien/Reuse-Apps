package com.example.model

enum class ListingStatus {
    ACTIVE,
    DRAFT,
    SOLD,
    SUSPENDED
}

data class Product(
    val id: String,
    val name: String,
    val price: Long,
    val originalPrice: Long? = null,
    val category: String,
    val subcategory: String? = null,
    val brand: String? = null,
    val model: String? = null,
    val conditionScore: Int,
    val conditionGrade: String = when {
        conditionScore >= 90 -> "Excellent"
        conditionScore >= 80 -> "Very Good"
        conditionScore >= 70 -> "Good"
        else -> "Fair"
    },
    val aiMatch: Int = 90,
    val isAiVerified: Boolean = true,
    val location: String = "Jakarta Selatan",
    val rating: Float = 4.8f,
    val reviewCount: Int = 128,
    val soldCount: Int = 237,
    val imageResId: Int? = null,
    val imageUri: String? = null,
    val additionalImageUris: List<String> = emptyList(),
    val overallCondition: String = "Excellent",
    val batteryHealth: String? = null,
    val screenCondition: String? = null,
    val bodyCondition: String = "Minor scratches",
    val aiRecommendation: String = "No replacement needed",
    val defects: List<String> = emptyList(),
    val highlights: List<String> = emptyList(),
    val suggestedPriceMin: Long? = null,
    val suggestedPriceMax: Long? = null,
    val diagnosticAttributes: Map<String, String> = emptyMap(),
    val sellerId: String = "seller_default",
    val sellerName: String = "TokoPedia Store",
    val sellerRating: Float = 4.8f,
    val sellerActiveTime: String = "Aktif 2 jam lalu",
    val description: String = "Barang bekas berkualitas telah melalui verifikasi ReUse AI Quality Check. Semua fungsi normal 100%, fisik terawat, kelengkapan original, garansi toko 7 hari.",
    val isFavorite: Boolean = false,
    val isFlashSale: Boolean = false,
    val discountPercent: Int? = null,
    val isTradeAvailable: Boolean = false,
    val tradePreferredCategories: List<String> = emptyList(),
    val tradeNote: String? = null,
    val tradePricePreference: String? = null,
    val listingStatus: ListingStatus = ListingStatus.ACTIVE,
    val createdAt: Long = System.currentTimeMillis()
) {
    val formattedPrice: String
        get() {
            val formatted = String.format("%,d", price).replace(',', '.')
            return "Rp$formatted"
        }

    val formattedOriginalPrice: String?
        get() = originalPrice?.let {
            val formatted = String.format("%,d", it).replace(',', '.')
            "Rp$formatted"
        }
}
