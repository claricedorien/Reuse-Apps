package com.example.model

data class Donatur(
    val rank: Int,
    val name: String,
    val username: String,
    val points: Int,
    val isCurrentUser: Boolean = false,
    val rankChange: String = "",
    val donatedItemsCount: Int = 18,
    val peopleHelpedCount: Int = 12,
    val bio: String = "Saya percaya setiap barang masih bisa bermanfaat bagi orang lain. Mari berdonasi dan berbagi kebaikan! 🌱",
    val recentDonations: List<DonationHistoryItem> = emptyList()
) {
    val formattedPoints: String
        get() = String.format("%,d", points).replace(',', '.') + " Poin"
}

data class DonationHistoryItem(
    val id: String,
    val title: String,
    val category: String,
    val date: String,
    val pointsEarned: Int,
    val status: String = "Selesai"
)

data class DonationSubmission(
    val itemName: String,
    val category: String,
    val condition: String,
    val description: String,
    val estimatedPoints: Int = 250
)
