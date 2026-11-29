package com.example.model

enum class SenderType {
    BUYER,
    SELLER,
    REUSE_ASSISTANT,
    SYSTEM_NOTIFICATION
}

data class MerchantChatMessage(
    val id: String,
    val isFromUser: Boolean,
    val text: String,
    val timestamp: String = "Sekarang",
    val offerPrice: Long? = null,
    val offerStatus: String? = null, // "Menunggu", "Diterima", "Ditolak"
    val senderType: SenderType = if (isFromUser) SenderType.BUYER else SenderType.SELLER,
    val isOffPlatformWarning: Boolean = false,
    val isSellerPendingConfirmation: Boolean = false
)

data class MerchantChatThread(
    val conversationId: String,
    val sellerName: String,
    val sellerRating: Float,
    val sellerActiveTime: String,
    val product: Product,
    val messages: List<MerchantChatMessage>,
    val pendingSellerQuestion: String? = null
)
