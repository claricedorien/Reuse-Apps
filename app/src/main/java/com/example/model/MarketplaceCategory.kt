package com.example.model

/**
 * ReUse Marketplace Category Model
 * Supports administrative extensible categories and subcategories.
 */
data class MarketplaceCategory(
    val id: String,
    val name: String,
    val iconEmoji: String,
    val shortName: String = name,
    val subcategories: List<String> = emptyList()
)

object CategoryRegistry {
    val categories: List<MarketplaceCategory> = listOf(
        MarketplaceCategory(
            id = "semua",
            name = "Semua",
            iconEmoji = "✨",
            shortName = "Semua",
            subcategories = emptyList()
        ),
        MarketplaceCategory(
            id = "elektronik",
            name = "Elektronik",
            iconEmoji = "⚡",
            shortName = "Elektronik",
            subcategories = listOf("Semua", "Smartphones", "Laptops & Komputer", "Kamera & Fotografi", "Audio & Headphone", "Tablets", "Gaming & Konsol", "Aksesoris Elektronik")
        ),
        MarketplaceCategory(
            id = "smartphones",
            name = "Smartphones",
            iconEmoji = "📱",
            shortName = "Smartphones",
            subcategories = listOf("Semua", "iOS / iPhone", "Android Flagship", "Android Midrange", "Feature Phone")
        ),
        MarketplaceCategory(
            id = "laptops",
            name = "Laptops and computers",
            iconEmoji = "💻",
            shortName = "Laptop & PC",
            subcategories = listOf("Semua", "MacBook", "Ultrabook & Bisnis", "Gaming Laptop", "PC Desktop & Monitor")
        ),
        MarketplaceCategory(
            id = "cameras",
            name = "Cameras and photography equipment",
            iconEmoji = "📷",
            shortName = "Kamera",
            subcategories = listOf("Semua", "Mirrorless", "DSLR", "Kamera Analog", "Action Cam")
        ),
        MarketplaceCategory(
            id = "lenses",
            name = "Camera lenses and accessories",
            iconEmoji = "🔍",
            shortName = "Lensa Kamera",
            subcategories = listOf("Semua", "Lensa Prime", "Lensa Zoom", "Tripod & Gimbal", "Lighting & Flash")
        ),
        MarketplaceCategory(
            id = "headphones",
            name = "Headphones and audio equipment",
            iconEmoji = "🎧",
            shortName = "Audio & Headphone",
            subcategories = listOf("Semua", "Over-Ear Wireless", "True Wireless (TWS)", "IEM & Kabel", "Speaker Portable")
        ),
        MarketplaceCategory(
            id = "tablets",
            name = "Tablets",
            iconEmoji = "📲",
            shortName = "Tablets",
            subcategories = listOf("Semua", "iPad", "Android Tablet", "Stylus & Keyboard Cover")
        ),
        MarketplaceCategory(
            id = "gaming",
            name = "Gaming consoles and gaming accessories",
            iconEmoji = "🎮",
            shortName = "Gaming",
            subcategories = listOf("Semua", "Handheld Console", "Home Console", "Controller & Joy-Con", "Game Cartridge / Disc")
        ),
        MarketplaceCategory(
            id = "fashion",
            name = "Fashion",
            iconEmoji = "👕",
            shortName = "Fashion",
            subcategories = listOf("Semua", "Pakaian Pria", "Pakaian Wanita", "Jaket & Outerwear", "Vintage & Thrift")
        ),
        MarketplaceCategory(
            id = "shoes",
            name = "Shoes",
            iconEmoji = "👟",
            shortName = "Sepatu",
            subcategories = listOf("Semua", "Sneakers", "Sepatu Formal & Kulit", "Sepatu Olahraga", "Sandal")
        ),
        MarketplaceCategory(
            id = "bags",
            name = "Bags and accessories",
            iconEmoji = "🎒",
            shortName = "Tas & Aksesoris",
            subcategories = listOf("Semua", "Backpack & Tas Laptop", "Sling Bag & Waistbag", "Tote Bag", "Dompet & Ikat Pinggang")
        ),
        MarketplaceCategory(
            id = "furniture",
            name = "Furniture",
            iconEmoji = "🪑",
            shortName = "Furniture",
            subcategories = listOf("Semua", "Kursi Ergonomis & Kantor", "Meja Kerja & Belajar", "Rak & Lemari", "Sofa & Lounge")
        ),
        MarketplaceCategory(
            id = "home_appliances",
            name = "Home appliances",
            iconEmoji = "🔌",
            shortName = "Elektronik Rumah",
            subcategories = listOf("Semua", "Air Purifier & Humidifier", "Vacuum Cleaner", "Coffee Maker & Blender", "Microwave & Oven")
        ),
        MarketplaceCategory(
            id = "home_living",
            name = "Home and living",
            iconEmoji = "🏡",
            shortName = "Home & Living",
            subcategories = listOf("Semua", "Dekorasi Kamar", "Peralatan Dapur", "Lampu & Estetika", "Tanaman & Pot")
        ),
        MarketplaceCategory(
            id = "books",
            name = "Books",
            iconEmoji = "📚",
            shortName = "Buku",
            subcategories = listOf("Semua", "Non-Fiksi & Bisnis", "Fiksi & Novel", "Buku Kuliah & Akademik", "Komik & Manga")
        ),
        MarketplaceCategory(
            id = "stationery",
            name = "Stationery",
            iconEmoji = "✏️",
            shortName = "Alat Tulis",
            subcategories = listOf("Semua", "Fountain Pen & Alat Tulis", "Journal & Notebook", "Organisir Meja")
        ),
        MarketplaceCategory(
            id = "sports",
            name = "Sports and outdoor equipment",
            iconEmoji = "⚽",
            shortName = "Olahraga",
            subcategories = listOf("Semua", "Sepeda & Aksesoris", "Camping & Outdoor", "Gym & Fitness", "Raket & Bola")
        ),
        MarketplaceCategory(
            id = "toys",
            name = "Toys and collectibles",
            iconEmoji = "🧸",
            shortName = "Mainan & Hobi",
            subcategories = listOf("Semua", "Action Figure & Gunpla", "Trading Cards", "Diecast & Mobil-mobilan", "Board Games")
        ),
        MarketplaceCategory(
            id = "musical",
            name = "Musical instruments",
            iconEmoji = "🎸",
            shortName = "Alat Musik",
            subcategories = listOf("Semua", "Gitar Akustik & Elektrik", "Keyboard & Piano Digital", "Efek & Amplifier", "Alat Musik Gesek / Tiup")
        ),
        MarketplaceCategory(
            id = "other",
            name = "Other eligible secondhand goods",
            iconEmoji = "📦",
            shortName = "Lainnya",
            subcategories = listOf("Semua", "Hobi & Kerajinan", "Koleksi Antik", "Lainnya")
        )
    )

    /**
     * Helper to match product categories safely
     */
    fun matchesCategory(productCategory: String, selectedCategory: String): Boolean {
        if (selectedCategory.equals("Semua", ignoreCase = true)) return true
        val p = productCategory.trim().lowercase()
        val s = selectedCategory.trim().lowercase()
        if (p == s) return true

        // Check synonym / alias matching
        return when (s) {
            "elektronik" -> p.contains("elektronik") || p.contains("electronic") || p.contains("laptop") || p.contains("phone") || p.contains("kamera") || p.contains("audio") || p.contains("gaming") || p.contains("tablet")
            "smartphones" -> p.contains("phone") || p.contains("hp") || p.contains("smartphone") || p.contains("iphone") || p.contains("android")
            "laptops and computers", "laptops" -> p.contains("laptop") || p.contains("computer") || p.contains("komputer") || p.contains("macbook") || p.contains("pc")
            "cameras and photography equipment", "cameras" -> p.contains("kamera") || p.contains("camera") || p.contains("fotografi")
            "camera lenses and accessories", "lenses" -> p.contains("lensa") || p.contains("lens") || p.contains("tripod")
            "headphones and audio equipment", "headphones" -> p.contains("audio") || p.contains("headphone") || p.contains("earphone") || p.contains("tws") || p.contains("speaker")
            "tablets" -> p.contains("tablet") || p.contains("ipad")
            "gaming consoles and gaming accessories", "gaming" -> p.contains("game") || p.contains("gaming") || p.contains("konsol") || p.contains("nintendo") || p.contains("playstation") || p.contains("switch")
            "fashion" -> p.contains("fashion") || p.contains("pakaian") || p.contains("baju") || p.contains("kemeja") || p.contains("celana") || p.contains("jaket")
            "shoes" -> p.contains("sepatu") || p.contains("shoe") || p.contains("sneaker")
            "bags and accessories", "bags" -> p.contains("tas") || p.contains("bag") || p.contains("dompet") || p.contains("aksesoris") || p.contains("jam") || p.contains("watch")
            "furniture" -> p.contains("furniture") || p.contains("mebel") || p.contains("kursi") || p.contains("meja") || p.contains("lemari") || p.contains("sofa")
            "home appliances" -> p.contains("appliance") || p.contains("peralatan rumah") || p.contains("elektronik rumah")
            "home and living" -> p.contains("home") || p.contains("living") || p.contains("dapur") || p.contains("dekorasi")
            "books" -> p.contains("buku") || p.contains("book") || p.contains("novel") || p.contains("komik")
            "stationery" -> p.contains("alat tulis") || p.contains("stationery") || p.contains("pen")
            "sports and outdoor equipment", "sports" -> p.contains("sport") || p.contains("olahraga") || p.contains("outdoor") || p.contains("sepeda")
            "toys and collectibles", "toys" -> p.contains("toy") || p.contains("mainan") || p.contains("figure") || p.contains("koleksi")
            "musical instruments", "musical" -> p.contains("musik") || p.contains("musical") || p.contains("gitar") || p.contains("piano") || p.contains("alat musik")
            "other eligible secondhand goods", "other", "lainnya" -> true
            else -> p.contains(s) || s.contains(p)
        }
    }
}
