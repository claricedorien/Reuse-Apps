package com.example.model

enum class OrderStatus(val tabTitle: String, val displayStatus: String) {
    BELUM_BAYAR("Belum Bayar", "Menunggu Pembayaran"),
    DIKEMAS("Dikemas", "Sedang Dikemas"),
    DIKIRIM("Dikirim", "Sedang Dikirim"),
    SELESAI("Selesai", "Pesanan Selesai"),
    DIBATALKAN("Dibatalkan", "Pesanan Dibatalkan")
}

data class OrderTimelineStep(
    val title: String,
    val description: String,
    val timestamp: String,
    val isCompleted: Boolean,
    val isCurrent: Boolean
)

data class OrderItem(
    val product: Product,
    val quantity: Int,
    val price: Long
) {
    val formattedPrice: String
        get() = "Rp" + String.format("%,d", price).replace(',', '.')

    val formattedSubtotal: String
        get() = "Rp" + String.format("%,d", price * quantity).replace(',', '.')
}

data class Order(
    val id: String, // e.g. "RU-1024"
    val status: OrderStatus,
    val orderDate: String,
    val items: List<OrderItem>,
    val sellerName: String,
    val sellerRating: Float = 4.8f,
    val sellerLocation: String = "Jakarta Selatan",
    val subtotal: Long,
    val shippingFee: Long = 15000L,
    val escrowFee: Long = 1000L,
    val voucherDiscount: Long = 0L,
    val totalAmount: Long,
    val paymentMethod: String = "BCA Virtual Account (Escrow)",
    val paymentStatus: String = "Lunas",
    val shippingProvider: String? = null,
    val trackingNumber: String? = null,
    val estimatedDelivery: String? = null,
    val recipientName: String = "Andika Pratama",
    val recipientPhone: String = "+62 812-3456-7890",
    val deliveryAddress: String = "Jl. Senopati No. 42, Kebayoran Baru, Jakarta Selatan, 12190",
    val timeline: List<OrderTimelineStep> = emptyList(),
    val reviewRating: Int? = null,
    val reviewComment: String? = null
) {
    val formattedTotal: String
        get() = "Rp" + String.format("%,d", totalAmount).replace(',', '.')

    val formattedSubtotal: String
        get() = "Rp" + String.format("%,d", subtotal).replace(',', '.')

    val formattedShipping: String
        get() = if (shippingFee == 0L) "Gratis" else "Rp" + String.format("%,d", shippingFee).replace(',', '.')

    val formattedEscrowFee: String
        get() = "Rp" + String.format("%,d", escrowFee).replace(',', '.')

    val formattedVoucherDiscount: String
        get() = "-Rp" + String.format("%,d", voucherDiscount).replace(',', '.')

    val totalItemCount: Int
        get() = items.sumOf { it.quantity }

    val primaryProduct: Product?
        get() = items.firstOrNull()?.product
}
