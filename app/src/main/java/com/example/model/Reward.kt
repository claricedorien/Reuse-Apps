package com.example.model

enum class RewardType {
    VOUCHER,
    PRODUK,
    DONASI
}

data class Reward(
    val id: String,
    val title: String,
    val subtitle: String,
    val pointsCost: Int,
    val type: RewardType,
    val discountAmount: Long = 0,
    val isRedeemed: Boolean = false,
    val badge: String = ""
) {
    val formattedPoints: String
        get() = String.format("%,d", pointsCost).replace(',', '.') + " Poin"
}

data class CartItem(
    val product: Product,
    val quantity: Int = 1
)
