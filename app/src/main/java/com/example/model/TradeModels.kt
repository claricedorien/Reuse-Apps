package com.example.model

enum class TradeStatus(val label: String, val colorHex: Long) {
    PENDING_SELLER_REVIEW("Menunggu Review Penjual", 0xFFD97706),
    NEGOTIATING("Dalam Negosiasi", 0xFF2563EB),
    COUNTEROFFER_PENDING("Menunggu Respon Tawaran Balik", 0xFF7C3AED),
    ACCEPTED("Tukar Tambah Disepakati", 0xFF16A34A),
    AWAITING_EXCHANGE_CONFIRMATION("Menunggu Konfirmasi Penyerahan", 0xFF0D9488),
    IN_EXCHANGE("Proses Penyerahan Barang", 0xFF0284C7),
    COMPLETED("Tukar Tambah Selesai", 0xFF059669),
    REJECTED("Tawaran Ditolak", 0xFFDC2626),
    CANCELLED("Dibatalkan", 0xFF6B7280)
}

enum class TopUpPayer(val label: String) {
    BUYER("Pembeli menambah uang"),
    SELLER("Penjual menambah uang"),
    NONE("Tukar seimbang (tanpa tambah uang)")
}

data class OfferedTradeItem(
    val id: String,
    val name: String,
    val category: String,
    val brandModel: String = "",
    val approximateAge: String = "",
    val conditionSummary: String = "",
    val knownDefects: String = "",
    val includedAccessories: String = "",
    val estimatedValue: Long = 0L,
    val imageUris: List<String> = emptyList(),
    val isFromListedProducts: Boolean = false,
    val originalProductId: String? = null
) {
    val formattedEstimatedValue: String
        get() = "Rp${String.format("%,d", estimatedValue).replace(',', '.')}"
}

data class TradeAiAssessment(
    val id: String,
    val detectedCategory: String,
    val detectedBrandModel: String,
    val visibleCondition: String, // e.g. "Good visible condition"
    val observedDefects: List<String> = emptyList(),
    val observedHighlights: List<String> = emptyList(),
    val missingInformation: String = "Kondisi baterai & fungsional internal perlu dikonfirmasi langsung oleh pemilik barang.",
    val photoQuality: String = "Foto Jelas & Cukup Pencahayaan",
    val confidenceLevel: String = "Tinggi (Estimasi Visual)",
    val estimatedIndicativeValue: Long = 0L,
    val estimateSource: String = "Estimasi Nilai Indikatif AI ReUse",
    val topUpSuggestionNote: String = "",
    val suggestedTopUpAmount: Long = 0L,
    val suggestedTopUpPayer: TopUpPayer = TopUpPayer.NONE
) {
    val formattedIndicativeValue: String
        get() = "Rp${String.format("%,d", estimatedIndicativeValue).replace(',', '.')}"

    val formattedTopUpAmount: String
        get() = "Rp${String.format("%,d", suggestedTopUpAmount).replace(',', '.')}"
}

data class TradeNegotiationEvent(
    val id: String,
    val senderName: String,
    val isFromBuyer: Boolean,
    val eventType: String, // "INITIAL_PROPOSAL", "COUNTER_OFFER", "TERMS_ACCEPTED", "MESSAGE", "REJECTED", "CANCELLED"
    val offeredTopUpAmount: Long,
    val topUpPayer: TopUpPayer,
    val message: String,
    val timestamp: String
) {
    val formattedAmount: String
        get() = "Rp${String.format("%,d", offeredTopUpAmount).replace(',', '.')}"
}

data class TradeAgreement(
    val id: String,
    val agreedTopUpAmount: Long,
    val topUpPayer: TopUpPayer,
    val termsSummary: String,
    val agreedAt: String,
    val handoverMethod: String = "COD / Ketemu Langsung di Tempat Aman"
) {
    val formattedTopUpAmount: String
        get() = "Rp${String.format("%,d", agreedTopUpAmount).replace(',', '.')}"
}

data class TradeProposal(
    val id: String,
    val targetProduct: Product,
    val offeredItem: OfferedTradeItem,
    val buyerName: String,
    val sellerName: String,
    val status: TradeStatus = TradeStatus.PENDING_SELLER_REVIEW,
    val proposedTopUpAmount: Long = 0L,
    val topUpPayer: TopUpPayer = TopUpPayer.NONE,
    val aiAssessment: TradeAiAssessment? = null,
    val negotiationHistory: List<TradeNegotiationEvent> = emptyList(),
    val buyerAccepted: Boolean = false,
    val sellerAccepted: Boolean = false,
    val buyerConfirmedHandover: Boolean = false,
    val sellerConfirmedHandover: Boolean = false,
    val handoverMethod: String = "COD / Ketemu Langsung (Tempat Aman)",
    val agreement: TradeAgreement? = null,
    val createdAt: String = "Hari ini",
    val updatedAt: String = "Hari ini"
) {
    val formattedProposedTopUp: String
        get() = "Rp${String.format("%,d", proposedTopUpAmount).replace(',', '.')}"
}
