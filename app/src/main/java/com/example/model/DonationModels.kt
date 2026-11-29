package com.example.model

/**
 * Lifecycle statuses of a ReUse Donation according to strict business verification rules.
 */
enum class DonationStatus(
    val label: String,
    val badgeColorHex: Long,
    val textColorHex: Long,
    val stepIndex: Int
) {
    DRAFT("Draf", 0xFFF1F5F9, 0xFF475569, 0),
    AWAITING_AI_ASSESSMENT("Menunggu Analisis AI", 0xFFFEF3C7, 0xFF92400E, 1),
    ASSESSMENT_COMPLETE("Analisis Selesai", 0xFFEDE9FE, 0xFF6D28D9, 2),
    SCHEDULED("Dijadwalkan", 0xFFDBEAFE, 0xFF1E40AF, 3),
    AWAITING_HANDOVER("Menunggu Penyerahan", 0xFFE0E7FF, 0xFF3730A3, 4),
    IN_TRANSIT("Dalam Pengiriman", 0xFFFEF9C3, 0xFF854D0E, 5),
    RECEIVED("Diterima di Hub", 0xFFE0F2FE, 0xFF0369A1, 6),
    UNDER_REVIEW("Verifikasi Fisik", 0xFFFDF4FF, 0xFF86198F, 7),
    ACCEPTED("Diterima & Lolos", 0xFFDCFCE7, 0xFF166534, 8),
    POINTS_AWARDED("Poin Dicairkan", 0xFFD1FAE5, 0xFF065F46, 9),
    REJECTED("Ditolak", 0xFFFEE2E2, 0xFF991B1B, -1),
    CANCELLED("Dibatalkan", 0xFFF1F5F9, 0xFF64748B, -2)
}

/**
 * Supported delivery & handover methods.
 */
enum class DeliveryMethod(
    val title: String,
    val subtitle: String,
    val icon: String
) {
    PICKUP(
        title = "Kurir Jemput ReUse",
        subtitle = "Kurir resmi ReUse datang ke alamat Anda untuk mengambil barang donasi",
        icon = "🚚"
    ),
    DROP_OFF(
        title = "Drop-off Mandiri di Hub",
        subtitle = "Antar barang langsung ke ReUse Drop Hub resmi terdekat",
        icon = "📍"
    )
}

/**
 * Authorized ReUse Drop-off Hub locations in the database.
 */
data class DropOffHubLocation(
    val id: String,
    val name: String,
    val address: String,
    val operatingHours: String,
    val phone: String
)

/**
 * An item included in a donation package.
 * Supports independent AI analysis, condition grading, and a strict 200 Reuse Points cap per item.
 */
data class DonationItem(
    val id: String,
    val itemName: String,
    val category: String,
    val description: String,
    val quantity: Int = 1,
    val imageUris: List<String> = emptyList(),
    val declaredCondition: String = "Sangat Layak Pakai",
    val aiAssessedCondition: String? = null, // "Excellent", "Very Good", "Good", "Fair", "Poor", "Ineligible"
    val aiConditionScore: Int = 0, // 0-100
    val aiObservedDefects: List<String> = emptyList(),
    val aiObservedHighlights: List<String> = emptyList(),
    val aiMissingInformation: String? = null,
    val aiPhotoQuality: String? = null,
    val aiEligibilityRecommendation: String? = null, // "Layak Didonasikan", "Perlu Perbaikan", "Tidak Memenuhi Syarat"
    val estimatedPoints: Int = 0, // MAX 200 PER ITEM
    val finalPoints: Int = 0, // Awarded only upon verification
    val pointsExplanation: String? = null,
    val isEligible: Boolean = true
)

/**
 * Complete persistent record for a donation order/shipment.
 */
data class DonationRecord(
    val id: String, // e.g. "DON-20261012-7891"
    val donorId: String,
    val donorName: String,
    val items: List<DonationItem>,
    val status: DonationStatus,
    val deliveryMethod: DeliveryMethod,
    val scheduledDate: String,
    val scheduledTimeSlot: String,
    val pickupAddress: String? = null,
    val dropOffHub: DropOffHubLocation? = null,
    val contactName: String,
    val contactPhone: String,
    val deliveryNotes: String = "",
    val totalEstimatedPoints: Int, // Sum of items (each max 200)
    val totalAwardedPoints: Int = 0, // Credited only after physical verification
    val handedOverAt: String? = null,
    val receivedAt: String? = null,
    val verifiedBy: String? = null,
    val verificationNotes: String? = null,
    val rejectionReason: String? = null,
    val rewardTransactionId: String? = null,
    val createdAt: String,
    val updatedAt: String
)

/**
 * Idempotent, transaction-safe record for credited Reuse Points.
 */
data class RewardTransaction(
    val id: String, // e.g. "REW_TX_98124"
    val userId: String,
    val donationId: String,
    val donationItemId: String? = null,
    val points: Int,
    val description: String,
    val status: String = "SUCCESS",
    val timestamp: String,
    val idempotencyKey: String
)

/**
 * Real notification for donation lifecycle events.
 */
data class DonationNotification(
    val id: String,
    val title: String,
    val message: String,
    val donationId: String,
    val timestamp: String,
    val isRead: Boolean = false,
    val type: String // "SCHEDULED", "HANDOVER", "RECEIVED", "ACCEPTED", "REJECTED"
)

/**
 * Result returned by Gemini Vision for a donation item quality assessment.
 */
data class DonationAiInspectionResult(
    val detectedCategory: String,
    val visibleCondition: String, // "Excellent", "Very Good", "Good", "Fair", "Poor", "Ineligible"
    val conditionScore: Int, // 0 - 100
    val observedDefects: List<String> = emptyList(),
    val observedHighlights: List<String> = emptyList(),
    val missingInformation: String = "Fungsi internal & ketahanan fisik menyeluruh tidak dapat dipastikan hanya dari foto dan memerlukan verifikasi saat serah terima.",
    val photoQuality: String = "Foto Jelas & Pencahayaan Baik",
    val eligibilityRecommendation: String = "Layak Didonasikan",
    val estimatedPoints: Int = 150, // MAX 200 per item
    val pointsExplanation: String = "Kondisi fisik barang tampak bersih dan layak pakai untuk disalurkan.",
    val isEligible: Boolean = true
)

/**
 * Predefined authorized ReUse Drop-off Hubs.
 */
val AUTHORIZED_DROP_HUBS = listOf(
    DropOffHubLocation(
        id = "hub_senopati",
        name = "ReUse Drop Hub Jakarta Selatan",
        address = "Jl. Senopati No. 42, Kebayoran Baru, Jakarta Selatan",
        operatingHours = "Senin - Minggu: 08:00 - 20:00 WIB",
        phone = "0812-8888-0101"
    ),
    DropOffHubLocation(
        id = "hub_gandaria",
        name = "ReUse Drop Box Mall Gandaria City",
        address = "Ground Floor (Lobby Barat dekat Eco Point), Kebayoran Lama, Jakarta Selatan",
        operatingHours = "Setiap Hari: 10:00 - 21:00 WIB",
        phone = "0812-8888-0102"
    ),
    DropOffHubLocation(
        id = "hub_kemang",
        name = "ReUse Eco Center Kemang",
        address = "Jl. Kemang Raya No. 18, Mampang Prapatan, Jakarta Selatan",
        operatingHours = "Selasa - Minggu: 09:00 - 19:00 WIB",
        phone = "0812-8888-0103"
    ),
    DropOffHubLocation(
        id = "hub_bsd",
        name = "ReUse Hub BSD Green Office",
        address = "BSD Green Office Park 9, Sampora, Cisauk, Tangerang Selatan",
        operatingHours = "Senin - Jumat: 08:30 - 18:30 WIB",
        phone = "0812-8888-0104"
    )
)

/**
 * Eligible categories for secondhand donation.
 */
val ELIGIBLE_DONATION_CATEGORIES = listOf(
    "Pakaian & Fashion",
    "Elektronik & Gadget",
    "Buku & Alat Tulis",
    "Sepatu & Tas",
    "Peralatan Rumah Tangga",
    "Mainan & Hobi",
    "Furniture Ringan",
    "Aksesoris & Jam",
    "Fotografi & Audio"
)

/**
 * Ineligible categories with clear policy reasons.
 */
val INELIGIBLE_DONATION_ITEMS = listOf(
    "Makanan basah / mudah basi / kemasan rusak" to "Kebijakan higienitas & keamanan konsumsi",
    "Pakaian dalam & pakaian renang bekas" to "Standar sanitasi & higienitas pribadi",
    "Obat-obatan, vitamin, & limbah medis" to "Regulasi farmasi & keselamatan",
    "Barang rusak total / hancur / beracun" to "Hanya menerima barang layak pakai yang aman"
)
