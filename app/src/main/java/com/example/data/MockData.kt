package com.example.data

import com.example.R
import com.example.model.AUTHORIZED_DROP_HUBS
import com.example.model.DeliveryMethod
import com.example.model.DonationHistoryItem
import com.example.model.DonationItem
import com.example.model.DonationNotification
import com.example.model.DonationRecord
import com.example.model.DonationStatus
import com.example.model.Donatur
import com.example.model.RewardTransaction
import com.example.model.Order
import com.example.model.OrderItem
import com.example.model.OrderStatus
import com.example.model.OrderTimelineStep
import com.example.model.Product
import com.example.model.Reward
import com.example.model.RewardType
import com.example.model.TopUpPayer
import com.example.model.TradeAiAssessment
import com.example.model.TradeNegotiationEvent
import com.example.model.TradeProposal
import com.example.model.TradeStatus
import com.example.model.OfferedTradeItem

object MockData {
    val sampleProducts = listOf(
        Product(
            id = "macbook_air_m1",
            name = "MacBook Air M1 2020",
            brand = "Apple",
            model = "MacBook Air M1",
            subcategory = "MacBook",
            price = 6500000L,
            originalPrice = 9000000L,
            category = "Laptops and computers",
            conditionScore = 91,
            aiMatch = 98,
            isAiVerified = true,
            location = "Jakarta Selatan",
            rating = 4.8f,
            reviewCount = 128,
            soldCount = 237,
            imageResId = R.drawable.img_macbook_hero,
            overallCondition = "Excellent",
            batteryHealth = "Good (85%)",
            screenCondition = "Excellent",
            bodyCondition = "Minor scratches",
            aiRecommendation = "No replacement needed",
            sellerName = "TokoPedia Store",
            sellerRating = 4.8f,
            sellerActiveTime = "Aktif 2 jam lalu",
            description = "MacBook Air M1 2020 8GB/256GB Space Gray. Pemakaian pribadi untuk kuliah, kondisi sangat mulus 91/100, baterai CC 180 health 85%. iCloud bebas reset, kelengkapan fullset original box dan charger Type-C 30W. Lulus AI Quality Check bebas kerusakan tersembunyi.",
            isFavorite = false,
            isFlashSale = false,
            isTradeAvailable = true,
            tradePreferredCategories = listOf("Elektronik", "Smartphones", "Laptops and computers"),
            tradeNote = "Tertarik tukar tambah dengan iPhone 12/13 atau kamera mirrorless. Terbuka nego top-up.",
            tradePricePreference = "Tukar tambah + uang"
        ),
        Product(
            id = "sony_wh1000xm4",
            name = "Sony WH-1000XM4",
            brand = "Sony",
            model = "WH-1000XM4",
            subcategory = "Over-Ear Wireless",
            price = 1250000L,
            originalPrice = 2500000L,
            category = "Headphones and audio equipment",
            conditionScore = 88,
            aiMatch = 92,
            isAiVerified = true,
            location = "Jakarta Pusat",
            rating = 4.9f,
            reviewCount = 89,
            soldCount = 154,
            imageResId = R.drawable.img_sony_headphones_1791272304529,
            overallCondition = "Very Good",
            batteryHealth = "Excellent (92%)",
            screenCondition = "N/A",
            bodyCondition = "Light pad wear",
            aiRecommendation = "Ear cushions in good condition",
            sellerName = "AudioHolic Second",
            sellerRating = 4.9f,
            sellerActiveTime = "Aktif 10 menit lalu",
            description = "Headphone ANC legendaris Sony WH-1000XM4 warna Hitam. Active Noise Cancellation bekerja prima, suara jernih bass mantap. Baterai tahan 28 jam. Kelengkapan case audio original dan kabel aux.",
            isFavorite = false,
            isFlashSale = false
        ),
        Product(
            id = "lenovo_thinkpad_e14",
            name = "Lenovo ThinkPad E14",
            brand = "Lenovo",
            model = "ThinkPad E14 Gen 2",
            subcategory = "Ultrabook & Bisnis",
            price = 4950000L,
            originalPrice = 7500000L,
            category = "Laptops and computers",
            conditionScore = 89,
            aiMatch = 93,
            isAiVerified = true,
            location = "Jakarta Pusat",
            rating = 4.8f,
            reviewCount = 67,
            soldCount = 112,
            imageResId = R.drawable.img_thinkpad_laptop_1791272380177,
            overallCondition = "Very Good",
            batteryHealth = "Good (84%)",
            screenCondition = "Very Good",
            bodyCondition = "Standard palmrest wear",
            aiRecommendation = "Military-grade durability, keyboard excellent",
            sellerName = "ThinkSecond Store",
            sellerRating = 4.8f,
            sellerActiveTime = "Aktif 3 jam lalu",
            description = "ThinkPad E14 Gen 2 Ryzen 5 4500U, RAM 16GB Dual Channel, SSD 512GB. Durabilitas tangguh, keyboard ThinkPad ternyaman. TrackPoint normal, fingerprint aktif.",
            isFavorite = false,
            isTradeAvailable = true,
            tradePreferredCategories = listOf("Elektronik", "Smartphones", "Laptops and computers"),
            tradeNote = "Bisa tukar tambah dengan iPad Air atau smartphone Android flagship sepadan.",
            tradePricePreference = "Terbuka negosiasi"
        ),
        Product(
            id = "nintendo_switch_oled",
            name = "Nintendo Switch OLED White",
            brand = "Nintendo",
            model = "Switch OLED",
            subcategory = "Handheld Console",
            price = 3100000L,
            originalPrice = 4500000L,
            category = "Gaming consoles and gaming accessories",
            conditionScore = 94,
            aiMatch = 89,
            isAiVerified = true,
            location = "Bandung",
            rating = 4.9f,
            reviewCount = 58,
            soldCount = 93,
            imageResId = R.drawable.img_nintendo_switch_1791272351091,
            overallCondition = "Excellent",
            batteryHealth = "Excellent (95%)",
            screenCondition = "Immaculate OLED",
            bodyCondition = "Near new",
            aiRecommendation = "Joy-Con zero drift verified",
            sellerName = "GamersNest ID",
            sellerRating = 4.9f,
            sellerActiveTime = "Aktif 30 menit lalu",
            description = "Nintendo Switch OLED White edition. Layar OLED super jernih tanpa goresan, sudah pasang tempered glass. Joycon responsive tanpa drift sama sekali.",
            isFavorite = false,
            isTradeAvailable = true,
            tradePreferredCategories = listOf("Gaming consoles and gaming accessories", "Smartphones"),
            tradeNote = "Ingin tukar dengan PS4 Pro atau Steam Deck (siap tambah uang).",
            tradePricePreference = "Tukar barang sepadan atau top-up"
        ),
        Product(
            id = "uniqlo_flannel",
            name = "Kemeja Flannel Tartan Uniqlo",
            brand = "Uniqlo",
            model = "Flannel Tartan Regular Fit",
            subcategory = "Pakaian Pria",
            price = 120000L,
            originalPrice = 399000L,
            category = "Fashion",
            conditionScore = 95,
            aiMatch = 85,
            isAiVerified = true,
            location = "Jakarta Selatan",
            rating = 4.8f,
            reviewCount = 19,
            soldCount = 34,
            imageResId = R.drawable.img_uniqlo_flannel_1791272364720,
            overallCondition = "Like New",
            batteryHealth = "N/A",
            screenCondition = "N/A",
            bodyCondition = "Kain utuh, warna pekat",
            aiRecommendation = "100% Cotton, no stain or tears",
            sellerName = "ThriftVibes",
            sellerRating = 4.8f,
            sellerActiveTime = "Aktif hari ini",
            description = "Kemeja Flannel Uniqlo Size L, motif kotak navy hijau. Pemakaian baru 2-3 kali, kondisi seperti baru 95/100, sudah di-laundry bersih siap pakai.",
            isFavorite = false
        ),
        Product(
            id = "kursi_ergonomis",
            name = "Kursi Kerja Ergonomis Mesh",
            brand = "Pexio / Sihoo Style",
            model = "Ergonomic High Back Mesh",
            subcategory = "Kursi Ergonomis & Kantor",
            price = 750000L,
            originalPrice = 1450000L,
            category = "Furniture",
            conditionScore = 87,
            aiMatch = 88,
            isAiVerified = true,
            location = "Tangerang",
            rating = 4.7f,
            reviewCount = 27,
            soldCount = 45,
            imageResId = R.drawable.img_ergonomic_chair_1791272402380,
            overallCondition = "Very Good",
            batteryHealth = "N/A",
            screenCondition = "N/A",
            bodyCondition = "Hydraulic & wheels smooth",
            aiRecommendation = "Lumbar support intact and adjustable",
            sellerName = "OfficeRenew",
            sellerRating = 4.7f,
            sellerActiveTime = "Aktif 4 jam lalu",
            description = "Kursi kantor ergonomis bahan jaring breathable dengan sandaran kepala adjustable dan lumbar support. Hidrolik naik turun lancar.",
            isFavorite = false,
            isTradeAvailable = true,
            tradePreferredCategories = listOf("Furniture", "Laptops and computers"),
            tradeNote = "Bisa barter dengan meja kerja minimalis atau monitor komputer.",
            tradePricePreference = "Bisa tukar barang sepadan"
        ),
        Product(
            id = "apple_watch_s6",
            name = "Apple Watch Series 6 44mm",
            brand = "Apple",
            model = "Series 6 GPS 44mm",
            subcategory = "Smartphones",
            price = 2100000L,
            originalPrice = 3200000L,
            category = "Smartphones",
            conditionScore = 90,
            aiMatch = 94,
            isAiVerified = true,
            location = "Jakarta Barat",
            rating = 4.8f,
            reviewCount = 45,
            soldCount = 89,
            imageResId = R.drawable.img_apple_watch_1791272320544,
            overallCondition = "Excellent",
            batteryHealth = "Good (86%)",
            screenCondition = "Clean OLED",
            bodyCondition = "Minor bezel wear",
            aiRecommendation = "Sensors (ECG/SpO2) 100% verified",
            sellerName = "WatchPoint",
            sellerRating = 4.8f,
            sellerActiveTime = "Aktif sekarang",
            description = "Apple Watch Series 6 Space Gray 44mm GPS. Sensor kesehatan normal. Strap silicone original hitam + magnetic charger.",
            isFavorite = false
        ),
        Product(
            id = "logitech_mx_master_3",
            name = "Logitech MX Master 3",
            brand = "Logitech",
            model = "MX Master 3 Wireless",
            subcategory = "Laptops & Komputer",
            price = 850000L,
            originalPrice = 1350000L,
            category = "Laptops and computers",
            conditionScore = 92,
            aiMatch = 96,
            isAiVerified = true,
            location = "Jakarta Selatan",
            rating = 4.9f,
            reviewCount = 63,
            soldCount = 110,
            imageResId = R.drawable.img_logitech_mouse_1791272336385,
            overallCondition = "Excellent",
            batteryHealth = "Good (90%)",
            screenCondition = "N/A",
            bodyCondition = "Clean rubber grip",
            aiRecommendation = "MagSpeed wheel & gesture button smooth",
            sellerName = "DeskSetup Id",
            sellerRating = 4.9f,
            sellerActiveTime = "Aktif 1 jam lalu",
            description = "Mouse produktivitas nomor satu Logitech MX Master 3 warna Graphite. Koneksi Bluetooth & Unifying lancar, baterai awet 2 bulan sekali cas.",
            isFavorite = false
        )
    )

    val flashSaleProducts = listOf(
        Product(
            id = "flash_apple_watch",
            name = "Apple Watch Series 6 44mm",
            price = 2100000L,
            originalPrice = 3200000L,
            category = "Elektronik",
            conditionScore = 90,
            aiMatch = 94,
            isAiVerified = true,
            location = "Jakarta Barat",
            rating = 4.8f,
            reviewCount = 45,
            soldCount = 89,
            imageResId = R.drawable.img_apple_watch_1791272320544,
            overallCondition = "Excellent",
            batteryHealth = "Good (86%)",
            screenCondition = "Clean OLED",
            bodyCondition = "Minor bezel wear",
            aiRecommendation = "Sensors (ECG/SpO2) 100% verified",
            sellerName = "WatchPoint",
            sellerRating = 4.8f,
            sellerActiveTime = "Aktif sekarang",
            description = "Apple Watch Series 6 Space Gray 44mm GPS. Sensor kesehatan normal. Strap silicone original hitam + magnetic charger.",
            isFlashSale = true,
            discountPercent = 34
        ),
        Product(
            id = "flash_logitech_mx",
            name = "Logitech MX Master 3",
            price = 850000L,
            originalPrice = 1350000L,
            category = "Elektronik",
            conditionScore = 92,
            aiMatch = 96,
            isAiVerified = true,
            location = "Jakarta Selatan",
            rating = 4.9f,
            reviewCount = 63,
            soldCount = 110,
            imageResId = R.drawable.img_logitech_mouse_1791272336385,
            overallCondition = "Excellent",
            batteryHealth = "Good (90%)",
            screenCondition = "N/A",
            bodyCondition = "Clean rubber grip",
            aiRecommendation = "MagSpeed wheel & gesture button smooth",
            sellerName = "DeskSetup Id",
            sellerRating = 4.9f,
            sellerActiveTime = "Aktif 1 jam lalu",
            description = "Mouse produktivitas nomor satu Logitech MX Master 3 warna Graphite. Koneksi Bluetooth & Unifying lancar, baterai awet 2 bulan sekali cas.",
            isFlashSale = true,
            discountPercent = 37
        )
    )

    val leaderboardDonaturs = listOf(
        Donatur(
            rank = 1,
            name = "Rizky Pratama",
            username = "@rizkypratama",
            points = 2560,
            donatedItemsCount = 42,
            peopleHelpedCount = 15,
            bio = "Saya percaya setiap barang masih bisa bermanfaat bagi orang lain. Mari berdonasi dan berbagi kebaikan! 🌱",
            recentDonations = listOf(
                DonationHistoryItem("d1", "Buku Pelajaran SMA Lengkap", "Buku", "12 Mei 2024", 350, "Selesai"),
                DonationHistoryItem("d2", "Pakaian Layak Pakai 1 Kardus", "Fashion", "28 Apr 2024", 500, "Selesai"),
                DonationHistoryItem("d3", "Meja Belajar Lipat Kayu", "Furniture", "14 Mar 2024", 450, "Selesai")
            )
        ),
        Donatur(
            rank = 2,
            name = "Siti A.",
            username = "@siti_aminah",
            points = 1250,
            donatedItemsCount = 26,
            peopleHelpedCount = 9,
            bio = "Peduli lingkungan dan sesama melalui donasi barang ReUse 💚"
        ),
        Donatur(
            rank = 3,
            name = "Dewi L.",
            username = "@dewilestari",
            points = 980,
            donatedItemsCount = 19,
            peopleHelpedCount = 7,
            bio = "Minimalist living, berbagi barang bermanfaat untuk sekitar."
        ),
        Donatur(
            rank = 4,
            name = "Andi Wijaya",
            username = "@andiwijaya",
            points = 850,
            donatedItemsCount = 14,
            peopleHelpedCount = 6
        ),
        Donatur(
            rank = 5,
            name = "Nabila Putri",
            username = "@nabilaputri",
            points = 720,
            donatedItemsCount = 11,
            peopleHelpedCount = 5
        ),
        Donatur(
            rank = 6,
            name = "Budi Santoso",
            username = "@budisantoso",
            points = 650,
            donatedItemsCount = 10,
            peopleHelpedCount = 4
        ),
        Donatur(
            rank = 7,
            name = "Maya Sari",
            username = "@mayasari",
            points = 560,
            donatedItemsCount = 8,
            peopleHelpedCount = 3
        ),
        Donatur(
            rank = 12,
            name = "Kamu (Andika)",
            username = "@andika_reuse",
            points = 2450,
            isCurrentUser = true,
            rankChange = "Naik 3 peringkat ⬆",
            donatedItemsCount = 18,
            peopleHelpedCount = 12,
            bio = "Aktif mendukung ekonomi sirkular dan donasi barang bekas berkualitas 🌿",
            recentDonations = listOf(
                DonationHistoryItem("d_u1", "Laptop Lama Core i3", "Elektronik", "01 Sep 2026", 500, "Selesai"),
                DonationHistoryItem("d_u2", "Koleksi Novel & Buku Ensiklopedia", "Buku", "18 Agu 2026", 300, "Selesai"),
                DonationHistoryItem("d_u3", "Jaket Gunung & Pakaian Hangat", "Fashion", "05 Agu 2026", 250, "Selesai")
            )
        )
    )

    val rewardsList = listOf(
        // --- VOUCHER ---
        Reward(
            id = "voucher_shopping_bag",
            title = "Voucher Tukar Shopping Bag ReUse",
            subtitle = "Gratis 1 Eco Canvas Shopping Bag di ReUse Hub & mitra",
            pointsCost = 300,
            type = RewardType.VOUCHER,
            discountAmount = 25000L,
            badge = "BAG"
        ),
        Reward(
            id = "voucher_belanja_15k",
            title = "Voucher Belanja Rp15.000",
            subtitle = "Potongan langsung min. belanja Rp40.000 di semua kategori",
            pointsCost = 600,
            type = RewardType.VOUCHER,
            discountAmount = 15000L,
            badge = "15RB"
        ),
        Reward(
            id = "voucher_ongkir",
            title = "Voucher Gratis Ongkir",
            subtitle = "Seluruh Indonesia tanpa minimal belanja",
            pointsCost = 750,
            type = RewardType.VOUCHER,
            discountAmount = 15000L,
            badge = "FREE"
        ),
        Reward(
            id = "voucher_10k",
            title = "Voucher Diskon Rp10.000",
            subtitle = "Min. belanja Rp50.000 di semua toko ReUse",
            pointsCost = 1000,
            type = RewardType.VOUCHER,
            discountAmount = 10000L,
            badge = "10RB"
        ),
        Reward(
            id = "voucher_belanja_50k",
            title = "Voucher Belanja Fashion Rp50.000",
            subtitle = "Min. belanja Rp150.000 kategori Fashion, Sepatu & Aksesoris",
            pointsCost = 1800,
            type = RewardType.VOUCHER,
            discountAmount = 50000L,
            badge = "50RB"
        ),
        Reward(
            id = "voucher_25k",
            title = "Voucher Diskon Rp25.000",
            subtitle = "Min. belanja Rp100.000 kategori Elektronik & Gadget",
            pointsCost = 2000,
            type = RewardType.VOUCHER,
            discountAmount = 25000L,
            badge = "25RB"
        ),

        // --- PRODUK ---
        Reward(
            id = "reward_shopping_bag",
            title = "ReUse Eco Shopping Bag Kanvas",
            subtitle = "Tas belanja lipat bahan kanvas daur ulang, kuat hingga 15kg",
            pointsCost = 400,
            type = RewardType.PRODUK,
            badge = "BAG"
        ),
        Reward(
            id = "reward_cutlery_set",
            title = "Set Alat Makan Bambu & Pouch",
            subtitle = "Sendok, garpu, sumpit & sedotan stainless dalam pouch katun",
            pointsCost = 650,
            type = RewardType.PRODUK,
            badge = "ECO"
        ),
        Reward(
            id = "reward_pouch_gadget",
            title = "Organizer Pouch Laptop & Kabel",
            subtitle = "Bahan kain RPET daur ulang botol plastik, tahan percikan air",
            pointsCost = 1200,
            type = RewardType.PRODUK,
            badge = "POUCH"
        ),
        Reward(
            id = "reward_tumbler",
            title = "Tumbler Stainless Steel 500ml",
            subtitle = "Menjaga suhu panas/dingin hingga 12 jam",
            pointsCost = 2500,
            type = RewardType.PRODUK,
            badge = "ECO"
        ),
        Reward(
            id = "reward_earbuds",
            title = "Earbuds TWS Wireless",
            subtitle = "Audio jernih, Bluetooth 5.3, casing eco-friendly",
            pointsCost = 5000,
            type = RewardType.PRODUK,
            badge = "TWS"
        ),

        // --- DONASI ---
        Reward(
            id = "reward_donasi_buku",
            title = "Donasi 1 Paket Buku Anak",
            subtitle = "Disalurkan ke taman baca & perpustakaan komunitas daerah",
            pointsCost = 400,
            type = RewardType.DONASI,
            badge = "BOOK"
        ),
        Reward(
            id = "reward_donasi_makanan",
            title = "Donasi Paket Pangan Keluarga",
            subtitle = "Bantu 1 keluarga prasejahtera melalui mitra pangan ReUse",
            pointsCost = 800,
            type = RewardType.DONASI,
            badge = "CARE"
        ),
        Reward(
            id = "reward_donasi_listrik",
            title = "Donasi Lampu Tenaga Surya",
            subtitle = "Penerangan ramah lingkungan untuk sekolah di wilayah terpencil",
            pointsCost = 1100,
            type = RewardType.DONASI,
            badge = "SOLAR"
        ),
        Reward(
            id = "reward_pohon",
            title = "Donasi Tanam 1 Pohon Mangrove",
            subtitle = "Ditanam atas namamu di pesisir Jawa & sertifikat digital",
            pointsCost = 1500,
            type = RewardType.DONASI,
            badge = "TREE"
        ),
        Reward(
            id = "reward_donasi_sampah",
            title = "Aksi Bersih Sungai & Pesisir",
            subtitle = "Mendanai pembersihan 10kg sampah plastik di sungai & pantai",
            pointsCost = 1800,
            type = RewardType.DONASI,
            badge = "CLEAN"
        )
    )

    val sampleOrders = listOf(
        Order(
            id = "RU-1024",
            status = OrderStatus.DIKEMAS,
            orderDate = "06 Okt 2026, 11:20 WIB",
            items = listOf(
                OrderItem(
                    product = sampleProducts[0], // MacBook Air M1
                    quantity = 1,
                    price = 6500000L
                )
            ),
            sellerName = "TokoPedia Store",
            sellerRating = 4.8f,
            sellerLocation = "Jakarta Selatan",
            subtotal = 6500000L,
            shippingFee = 25000L,
            escrowFee = 1000L,
            voucherDiscount = 10000L,
            totalAmount = 6516000L,
            paymentMethod = "BCA Virtual Account (Escrow)",
            paymentStatus = "Lunas (Dana Diamankan di Escrow)",
            shippingProvider = "JNE Regular (Asuransi ReUse)",
            trackingNumber = "JP-PENDING-PICKUP",
            estimatedDelivery = "08 - 09 Oktober 2026",
            recipientName = "Andika Pratama",
            recipientPhone = "+62 812-3456-7890",
            deliveryAddress = "Jl. Senopati No. 42, Kebayoran Baru, Jakarta Selatan, 12190",
            timeline = listOf(
                OrderTimelineStep("Pesanan Dibuat", "Pesanan berhasil dibuat oleh pembeli", "06 Okt, 11:20 WIB", isCompleted = true, isCurrent = false),
                OrderTimelineStep("Pembayaran Terverifikasi", "Dana aman disimpan di sistem Escrow ReUse", "06 Okt, 11:22 WIB", isCompleted = true, isCurrent = false),
                OrderTimelineStep("Sedang Dikemas Penjual", "Penjual sedang menyiapkan barang & kemasan bubble wrap tebal", "06 Okt, 12:00 WIB", isCompleted = true, isCurrent = true),
                OrderTimelineStep("Dalam Pengiriman", "Paket diserahkan kepada jasa ekspedisi", "-", isCompleted = false, isCurrent = false),
                OrderTimelineStep("Pesanan Selesai", "Barang diterima & pembeli mengonfirmasi kondisi sesuai AI Report", "-", isCompleted = false, isCurrent = false)
            )
        ),
        Order(
            id = "RU-1023",
            status = OrderStatus.BELUM_BAYAR,
            orderDate = "06 Okt 2026, 13:45 WIB",
            items = listOf(
                OrderItem(
                    product = sampleProducts[5], // Nintendo Switch OLED
                    quantity = 1,
                    price = 3100000L
                )
            ),
            sellerName = "GamersNest ID",
            sellerRating = 4.9f,
            sellerLocation = "Bandung",
            subtotal = 3100000L,
            shippingFee = 20000L,
            escrowFee = 1000L,
            voucherDiscount = 0L,
            totalAmount = 3121000L,
            paymentMethod = "BCA Virtual Account",
            paymentStatus = "Menunggu Pembayaran (Berlaku 24 Jam)",
            shippingProvider = "SiCepat BEST",
            estimatedDelivery = "08 - 10 Oktober 2026",
            recipientName = "Andika Pratama",
            recipientPhone = "+62 812-3456-7890",
            deliveryAddress = "Jl. Senopati No. 42, Kebayoran Baru, Jakarta Selatan, 12190",
            timeline = listOf(
                OrderTimelineStep("Pesanan Dibuat", "Silakan selesaikan pembayaran ke No. VA: 827108123456789", "06 Okt, 13:45 WIB", isCompleted = true, isCurrent = true),
                OrderTimelineStep("Pembayaran Terverifikasi", "Menunggu konfirmasi pembayaran otomatis", "-", isCompleted = false, isCurrent = false),
                OrderTimelineStep("Sedang Dikemas", "Penjual menyiapkan paket", "-", isCompleted = false, isCurrent = false),
                OrderTimelineStep("Dalam Pengiriman", "Kurir membawa pesananmu", "-", isCompleted = false, isCurrent = false),
                OrderTimelineStep("Pesanan Selesai", "Barang diterima pembeli", "-", isCompleted = false, isCurrent = false)
            )
        ),
        Order(
            id = "RU-1022",
            status = OrderStatus.DIKIRIM,
            orderDate = "05 Okt 2026, 16:10 WIB",
            items = listOf(
                OrderItem(
                    product = sampleProducts[1], // Sony WH-1000XM4
                    quantity = 1,
                    price = 1250000L
                )
            ),
            sellerName = "AudioHolic Second",
            sellerRating = 4.9f,
            sellerLocation = "Jakarta Pusat",
            subtotal = 1250000L,
            shippingFee = 15000L,
            escrowFee = 1000L,
            voucherDiscount = 15000L, // Free Ongkir
            totalAmount = 1251000L,
            paymentMethod = "GoPay (ReUse Escrow)",
            paymentStatus = "Lunas (Dana Ditahan Escrow)",
            shippingProvider = "JNE Regular",
            trackingNumber = "JP123456789",
            estimatedDelivery = "07 - 08 Oktober 2026",
            recipientName = "Andika Pratama",
            recipientPhone = "+62 812-3456-7890",
            deliveryAddress = "Jl. Senopati No. 42, Kebayoran Baru, Jakarta Selatan, 12190",
            timeline = listOf(
                OrderTimelineStep("Pesanan Dibuat", "Pesanan dibuat dan diverifikasi", "05 Okt, 16:10 WIB", isCompleted = true, isCurrent = false),
                OrderTimelineStep("Pembayaran Terverifikasi", "Dana berhasil diamankan di Escrow", "05 Okt, 16:12 WIB", isCompleted = true, isCurrent = false),
                OrderTimelineStep("Sedang Dikemas", "Barang telah lulus QC akhir seller", "05 Okt, 18:00 WIB", isCompleted = true, isCurrent = false),
                OrderTimelineStep("Dalam Pengiriman", "Paket sedang dibawa kurir JNE [Jakarta Hub]", "06 Okt, 08:30 WIB", isCompleted = true, isCurrent = true),
                OrderTimelineStep("Pesanan Selesai", "Konfirmasi penerimaan oleh pembeli", "-", isCompleted = false, isCurrent = false)
            )
        ),
        Order(
            id = "RU-1018",
            status = OrderStatus.SELESAI,
            orderDate = "28 Sep 2026, 10:00 WIB",
            items = listOf(
                OrderItem(
                    product = sampleProducts[3], // Lenovo ThinkPad E14
                    quantity = 1,
                    price = 4950000L
                )
            ),
            sellerName = "ThinkSecond Store",
            sellerRating = 4.8f,
            sellerLocation = "Jakarta Pusat",
            subtotal = 4950000L,
            shippingFee = 25000L,
            escrowFee = 1000L,
            voucherDiscount = 25000L,
            totalAmount = 4951000L,
            paymentMethod = "BCA Virtual Account (Escrow)",
            paymentStatus = "Lunas & Dana Diteruskan ke Penjual",
            shippingProvider = "SiCepat BEST",
            trackingNumber = "SC987654321",
            estimatedDelivery = "30 September 2026",
            recipientName = "Andika Pratama",
            recipientPhone = "+62 812-3456-7890",
            deliveryAddress = "Jl. Senopati No. 42, Kebayoran Baru, Jakarta Selatan, 12190",
            reviewRating = 5,
            reviewComment = "Barang sangat sesuai dengan AI Condition Report! Baterai awet dan fisik mulus banget. ReUse Escrow bikin belanja secondhand aman.",
            timeline = listOf(
                OrderTimelineStep("Pesanan Dibuat", "Pesanan dibuat", "28 Sep, 10:00 WIB", isCompleted = true, isCurrent = false),
                OrderTimelineStep("Pembayaran Terverifikasi", "Pembayaran Escrow diverifikasi", "28 Sep, 10:05 WIB", isCompleted = true, isCurrent = false),
                OrderTimelineStep("Sedang Dikemas", "Dikemas rapi & di-bubble wrap", "28 Sep, 13:00 WIB", isCompleted = true, isCurrent = false),
                OrderTimelineStep("Dalam Pengiriman", "Kurir SiCepat mengantar paket", "29 Sep, 09:15 WIB", isCompleted = true, isCurrent = false),
                OrderTimelineStep("Pesanan Selesai", "Barang diterima pembeli & dana diteruskan ke seller", "30 Sep, 14:20 WIB", isCompleted = true, isCurrent = true)
            )
        ),
        Order(
            id = "RU-1015",
            status = OrderStatus.SELESAI,
            orderDate = "15 Sep 2026, 09:30 WIB",
            items = listOf(
                OrderItem(
                    product = sampleProducts[6], // Kemeja Flannel Uniqlo
                    quantity = 1,
                    price = 120000L
                )
            ),
            sellerName = "ThriftVibes",
            sellerRating = 4.8f,
            sellerLocation = "Jakarta Selatan",
            subtotal = 120000L,
            shippingFee = 10000L,
            escrowFee = 1000L,
            voucherDiscount = 0L,
            totalAmount = 131000L,
            paymentMethod = "GoPay (Escrow)",
            paymentStatus = "Lunas",
            shippingProvider = "Anteraja Reguler",
            trackingNumber = "AR1122334455",
            estimatedDelivery = "17 September 2026",
            recipientName = "Andika Pratama",
            recipientPhone = "+62 812-3456-7890",
            deliveryAddress = "Jl. Senopati No. 42, Kebayoran Baru, Jakarta Selatan, 12190",
            reviewRating = 5,
            reviewComment = "Kemeja wangi dan bersih seperti baru. AI Score 95/100 akurat.",
            timeline = listOf(
                OrderTimelineStep("Pesanan Dibuat", "Pesanan dibuat", "15 Sep, 09:30 WIB", isCompleted = true, isCurrent = false),
                OrderTimelineStep("Pembayaran Terverifikasi", "Pembayaran diterima", "15 Sep, 09:32 WIB", isCompleted = true, isCurrent = false),
                OrderTimelineStep("Sedang Dikemas", "Dipacking oleh seller", "15 Sep, 11:00 WIB", isCompleted = true, isCurrent = false),
                OrderTimelineStep("Dalam Pengiriman", "Sedang dikirim kurir", "16 Sep, 10:00 WIB", isCompleted = true, isCurrent = false),
                OrderTimelineStep("Pesanan Selesai", "Diterima pembeli dengan baik", "17 Sep, 13:45 WIB", isCompleted = true, isCurrent = true)
            )
        )
    )

    val sampleTradeProposals = listOf(
        TradeProposal(
            id = "trade_prop_101",
            targetProduct = sampleProducts[0], // MacBook Air M1 (Rp6,500,000)
            offeredItem = OfferedTradeItem(
                id = "offered_iphone_12",
                name = "iPhone 12 128GB Blue",
                category = "Phones",
                brandModel = "Apple iPhone 12",
                approximateAge = "2 tahun",
                conditionSummary = "Bodi mulus 90%, TrueTone aktif",
                knownDefects = "Baret mikro pemakaian halus di bezel",
                includedAccessories = "Kabel lightning original & box",
                estimatedValue = 4000000L,
                imageUris = emptyList()
            ),
            buyerName = "Dimas Surya",
            sellerName = "TokoPedia Store",
            status = TradeStatus.PENDING_SELLER_REVIEW,
            proposedTopUpAmount = 2500000L,
            topUpPayer = TopUpPayer.BUYER,
            aiAssessment = TradeAiAssessment(
                id = "ai_trade_101",
                detectedCategory = "Phones",
                detectedBrandModel = "Apple iPhone 12",
                visibleCondition = "Good visible condition",
                observedDefects = listOf("Goresan halus mikro pada sudut bezel bawah"),
                observedHighlights = listOf("Layar mulus tanpa retak", "Kaca belakang utuh", "Kamera bersih"),
                missingInformation = "Kondisi battery health dan fungsi FaceID perlu dikonfirmasi langsung oleh pemilik.",
                photoQuality = "Foto Jelas & Cukup Pencahayaan",
                confidenceLevel = "Tinggi (Estimasi Visual)",
                estimatedIndicativeValue = 4000000L,
                topUpSuggestionNote = "Berdasarkan nilai acuan MacBook Air (Rp6.500.000) vs iPhone 12 (Rp4.000.000), nilai barang tawaran sekitar Rp2.500.000 di bawah target. Kamu disarankan menambah uang sekitar Rp2.500.000.",
                suggestedTopUpAmount = 2500000L,
                suggestedTopUpPayer = TopUpPayer.BUYER
            ),
            negotiationHistory = listOf(
                TradeNegotiationEvent(
                    id = "neg_1",
                    senderName = "Dimas Surya",
                    isFromBuyer = true,
                    eventType = "INITIAL_PROPOSAL",
                    offeredTopUpAmount = 2500000L,
                    topUpPayer = TopUpPayer.BUYER,
                    message = "Halo kak! Saya ingin mengajukan tukar tambah iPhone 12 128GB Blue mulus + uang tunai top-up Rp2.500.000 untuk MacBook Air M1-nya. Apakah bersedia?",
                    timestamp = "10:30"
                )
            ),
            createdAt = "Hari ini, 10:30 WIB",
            updatedAt = "Hari ini, 10:30 WIB"
        ),
        TradeProposal(
            id = "trade_prop_102",
            targetProduct = sampleProducts[3], // ThinkPad E14 (Rp4,950,000)
            offeredItem = OfferedTradeItem(
                id = "offered_ipad_9",
                name = "iPad 9th Gen 64GB Silver",
                category = "Elektronik",
                brandModel = "Apple iPad 9",
                approximateAge = "1.5 tahun",
                conditionSummary = "Fisik 92/100, pemakaian santai",
                knownDefects = "Bekas pemakaian case tipis di belakang",
                includedAccessories = "Box original & charger 20W",
                estimatedValue = 3300000L,
                imageUris = emptyList()
            ),
            buyerName = "Andika Pratama",
            sellerName = "ThinkSecond Store",
            status = TradeStatus.COUNTEROFFER_PENDING,
            proposedTopUpAmount = 1650000L,
            topUpPayer = TopUpPayer.BUYER,
            aiAssessment = TradeAiAssessment(
                id = "ai_trade_102",
                detectedCategory = "Elektronik",
                detectedBrandModel = "Apple iPad 9th Gen",
                visibleCondition = "Good visible condition",
                observedDefects = listOf("Baret halus di sudut casing belakang"),
                observedHighlights = listOf("Layar retina mulus", "Tombol TouchID utuh", "Port lightning bersih"),
                missingInformation = "Kapasitas battery health perlu dikonfirmasi pemilik barang.",
                photoQuality = "Foto Jelas",
                confidenceLevel = "Tinggi (Estimasi Visual)",
                estimatedIndicativeValue = 3300000L,
                topUpSuggestionNote = "Nilai barang tawaran (iPad 9: Rp3.300.000) vs ThinkPad (Rp4.950.000) memiliki selisih sekitar Rp1.650.000.",
                suggestedTopUpAmount = 1650000L,
                suggestedTopUpPayer = TopUpPayer.BUYER
            ),
            negotiationHistory = listOf(
                TradeNegotiationEvent(
                    id = "neg_2_1",
                    senderName = "Andika Pratama",
                    isFromBuyer = true,
                    eventType = "INITIAL_PROPOSAL",
                    offeredTopUpAmount = 1400000L,
                    topUpPayer = TopUpPayer.BUYER,
                    message = "Halo ThinkSecond, saya ingin tukar tambah iPad 9 64GB saya + top up Rp1.400.000 untuk ThinkPad E14. Tertarik kak?",
                    timestamp = "Kemarin, 14:15"
                ),
                TradeNegotiationEvent(
                    id = "neg_2_2",
                    senderName = "ThinkSecond Store",
                    isFromBuyer = false,
                    eventType = "COUNTER_OFFER",
                    offeredTopUpAmount = 1650000L,
                    topUpPayer = TopUpPayer.BUYER,
                    message = "Halo Andika! Terima kasih tawarannya. Kondisi iPad menarik, tapi untuk ThinkPad E14 RAM 16GB ini, kami bisa lepas jika top-up disesuaikan menjadi Rp1.650.000 ya kak. Gimana?",
                    timestamp = "Kemarin, 16:30"
                )
            ),
            createdAt = "Kemarin, 14:15 WIB",
            updatedAt = "Kemarin, 16:30 WIB"
        )
    )

    val sampleDonations = listOf(
        DonationRecord(
            id = "DON-20261011-8120",
            donorId = "user_andika",
            donorName = "Andika Pratama",
            items = listOf(
                DonationItem(
                    id = "item_don_1",
                    itemName = "Kursi Belajar Ergonomis Mesh Hitam",
                    category = "Furniture Ringan",
                    description = "Kursi belajar jaring mesh, hidrolik naik turun normal, roda lancar.",
                    quantity = 1,
                    declaredCondition = "Sangat Layak Pakai",
                    aiAssessedCondition = "Very Good",
                    aiConditionScore = 86,
                    aiObservedDefects = listOf("Sedikit debu pada bagian roda bawah"),
                    aiObservedHighlights = listOf("Kain mesh utuh tanpa sobek", "Rangka kokoh", "Busa dudukan tebal"),
                    aiMissingInformation = "Daya tahan hidrolik beban maksimal perlu konfirmasi langsung saat serah terima.",
                    aiPhotoQuality = "Foto Jelas & Pencahayaan Baik",
                    aiEligibilityRecommendation = "Layak Didonasikan",
                    estimatedPoints = 165,
                    finalPoints = 0,
                    pointsExplanation = "Kondisi fisik kursi sangat terawat dan siap pakai untuk ruang belajar siswa.",
                    isEligible = true
                )
            ),
            status = DonationStatus.SCHEDULED,
            deliveryMethod = DeliveryMethod.PICKUP,
            scheduledDate = "15 Oktober 2026",
            scheduledTimeSlot = "09:00 - 12:00 Pagi",
            pickupAddress = "Jl. Senopati No. 12, Kebayoran Baru, Jakarta Selatan",
            dropOffHub = null,
            contactName = "Andika Pratama",
            contactPhone = "0812-3456-7890",
            deliveryNotes = "Mohon telepon kurir sebelum tiba. Barang sudah dikemas plastik rapi.",
            totalEstimatedPoints = 165,
            totalAwardedPoints = 0,
            handedOverAt = null,
            receivedAt = null,
            verifiedBy = null,
            verificationNotes = null,
            rejectionReason = null,
            rewardTransactionId = null,
            createdAt = "11 Okt 2026, 14:20 WIB",
            updatedAt = "11 Okt 2026, 14:20 WIB"
        ),
        DonationRecord(
            id = "DON-20261009-4591",
            donorId = "user_andika",
            donorName = "Andika Pratama",
            items = listOf(
                DonationItem(
                    id = "item_don_2",
                    itemName = "Koleksi Ensiklopedia & Buku Cerita Anak",
                    category = "Buku & Alat Tulis",
                    description = "5 set buku ensiklopedia bergambar untuk anak SD/SMP.",
                    quantity = 5,
                    declaredCondition = "Sangat Layak Pakai",
                    aiAssessedCondition = "Good",
                    aiConditionScore = 78,
                    aiObservedDefects = listOf("Sedikit menguning di tepi halaman luar"),
                    aiObservedHighlights = listOf("Halaman lengkap tidak ada yang robek", "Jilid buku kuat"),
                    aiMissingInformation = "Keutuhan seluruh halaman bagian dalam diverifikasi saat serah terima fisik.",
                    aiPhotoQuality = "Foto Jelas & Cukup Pencahayaan",
                    aiEligibilityRecommendation = "Layak Didonasikan",
                    estimatedPoints = 120,
                    finalPoints = 0,
                    pointsExplanation = "Buku edukasi anak sangat bermanfaat untuk perpustakaan komunitas.",
                    isEligible = true
                )
            ),
            status = DonationStatus.IN_TRANSIT,
            deliveryMethod = DeliveryMethod.DROP_OFF,
            scheduledDate = "12 Oktober 2026",
            scheduledTimeSlot = "13:00 - 16:00 Siang",
            pickupAddress = null,
            dropOffHub = AUTHORIZED_DROP_HUBS[0],
            contactName = "Andika Pratama",
            contactPhone = "0812-3456-7890",
            deliveryNotes = "Akan diantar langsung ke drop box ReUse Hub Senopati.",
            totalEstimatedPoints = 120,
            totalAwardedPoints = 0,
            handedOverAt = "12 Okt 2026, 10:30 WIB",
            receivedAt = null,
            verifiedBy = null,
            verificationNotes = null,
            rejectionReason = null,
            rewardTransactionId = null,
            createdAt = "09 Okt 2026, 09:15 WIB",
            updatedAt = "12 Okt 2026, 10:30 WIB"
        ),
        DonationRecord(
            id = "DON-20260928-1033",
            donorId = "user_andika",
            donorName = "Andika Pratama",
            items = listOf(
                DonationItem(
                    id = "item_don_3",
                    itemName = "Smartwatch Fitness Tracker Mulus",
                    category = "Aksesoris & Jam",
                    description = "Smartwatch komplit charger, tali strap cadangan, fungsi normal.",
                    quantity = 1,
                    declaredCondition = "Sangat Layak Pakai",
                    aiAssessedCondition = "Excellent",
                    aiConditionScore = 93,
                    aiObservedDefects = emptyList(),
                    aiObservedHighlights = listOf("Layar bersih tanpa goresan", "Strap utuh bersih", "Kabel charger lengkap"),
                    aiMissingInformation = "Kesehatan baterai telah diuji menyala saat penyerahan di hub.",
                    aiPhotoQuality = "Foto Sangat Jelas & Detail",
                    aiEligibilityRecommendation = "Layak Didonasikan",
                    estimatedPoints = 190,
                    finalPoints = 190,
                    pointsExplanation = "Kondisi mulus sempurna dengan aksesoris lengkap siap pakai.",
                    isEligible = true
                )
            ),
            status = DonationStatus.POINTS_AWARDED,
            deliveryMethod = DeliveryMethod.DROP_OFF,
            scheduledDate = "28 September 2026",
            scheduledTimeSlot = "10:00 - 12:00 Pagi",
            pickupAddress = null,
            dropOffHub = AUTHORIZED_DROP_HUBS[1],
            contactName = "Andika Pratama",
            contactPhone = "0812-3456-7890",
            deliveryNotes = "Diserahkan ke petugas ReUse Gandaria City.",
            totalEstimatedPoints = 190,
            totalAwardedPoints = 190,
            handedOverAt = "28 Sep 2026, 11:00 WIB",
            receivedAt = "28 Sep 2026, 11:30 WIB",
            verifiedBy = "Koordinator Rian (ReUse Hub Gandaria)",
            verificationNotes = "Barang sesuai foto pengajuan. Layar mulus dan charger berfungsi normal.",
            rejectionReason = null,
            rewardTransactionId = "REW_TX_9201",
            createdAt = "26 Sep 2026, 16:00 WIB",
            updatedAt = "28 Sep 2026, 11:45 WIB"
        ),
        DonationRecord(
            id = "DON-20260915-7721",
            donorId = "user_andika",
            donorName = "Andika Pratama",
            items = listOf(
                DonationItem(
                    id = "item_don_4",
                    itemName = "Jaket Parka Outdoor Anti-Air",
                    category = "Pakaian & Fashion",
                    description = "Jaket parka tebal warna navy, resleting YKK lancar, bersih sudah dicuci.",
                    quantity = 1,
                    declaredCondition = "Sangat Layak Pakai",
                    aiAssessedCondition = "Very Good",
                    aiConditionScore = 84,
                    aiObservedDefects = listOf("Sedikit kerutan pemakaian normal"),
                    aiObservedHighlights = listOf("Kain waterproof utuh", "Resleting dan kancing lengkap"),
                    aiMissingInformation = "Kondisi jahitan dalam telah diverifikasi petugas kurir.",
                    aiPhotoQuality = "Foto Jelas",
                    aiEligibilityRecommendation = "Layak Didonasikan",
                    estimatedPoints = 160,
                    finalPoints = 160,
                    pointsExplanation = "Pakaian hangat berkualitas tinggi sangat dibutuhkan korban bencana/penerima manfaat.",
                    isEligible = true
                )
            ),
            status = DonationStatus.POINTS_AWARDED,
            deliveryMethod = DeliveryMethod.PICKUP,
            scheduledDate = "15 September 2026",
            scheduledTimeSlot = "14:00 - 17:00 Sore",
            pickupAddress = "Jl. Senopati No. 12, Kebayoran Baru, Jakarta Selatan",
            dropOffHub = null,
            contactName = "Andika Pratama",
            contactPhone = "0812-3456-7890",
            deliveryNotes = "Penjemputan tepat waktu.",
            totalEstimatedPoints = 160,
            totalAwardedPoints = 160,
            handedOverAt = "15 Sep 2026, 15:10 WIB",
            receivedAt = "15 Sep 2026, 17:00 WIB",
            verifiedBy = "Koordinator Siti (ReUse Logistics)",
            verificationNotes = "Jaket bersih wangi, bahan bagus dan resleting lancar.",
            rejectionReason = null,
            rewardTransactionId = "REW_TX_8412",
            createdAt = "14 Sep 2026, 10:00 WIB",
            updatedAt = "15 Sep 2026, 17:15 WIB"
        )
    )

    val sampleRewardTransactions = listOf(
        RewardTransaction(
            id = "REW_TX_9201",
            userId = "user_andika",
            donationId = "DON-20260928-1033",
            donationItemId = "item_don_3",
            points = 190,
            description = "Reward Donasi Smartwatch Fitness Tracker (Kondisi Excellent)",
            status = "SUCCESS",
            timestamp = "28 Sep 2026, 11:45 WIB",
            idempotencyKey = "IDEMP_DON-20260928-1033_item_don_3"
        ),
        RewardTransaction(
            id = "REW_TX_8412",
            userId = "user_andika",
            donationId = "DON-20260915-7721",
            donationItemId = "item_don_4",
            points = 160,
            description = "Reward Donasi Jaket Parka Outdoor (Kondisi Very Good)",
            status = "SUCCESS",
            timestamp = "15 Sep 2026, 17:15 WIB",
            idempotencyKey = "IDEMP_DON-20260915-7721_item_don_4"
        )
    )

    val sampleDonationNotifications = listOf(
        DonationNotification(
            id = "notif_don_1",
            title = "Poin Donasi Berhasil Dicairkan! 🎉",
            message = "Donasi Smartwatch (DON-20260928-1033) telah lolos verifikasi fisik. +190 Poin ReUse berhasil ditambahkan ke dompet Anda.",
            donationId = "DON-20260928-1033",
            timestamp = "28 Sep 2026",
            isRead = true,
            type = "ACCEPTED"
        ),
        DonationNotification(
            id = "notif_don_2",
            title = "Jadwal Penjemputan Donasi Dibuat 🚚",
            message = "Donasi Kursi Belajar (DON-20261011-8120) dijadwalkan dijemput kurir pada 15 Oktober 2026 (09:00 - 12:00 WIB).",
            donationId = "DON-20261011-8120",
            timestamp = "11 Okt 2026",
            isRead = false,
            type = "SCHEDULED"
        ),
        DonationNotification(
            id = "notif_don_3",
            title = "Barang Donasi Diserahkan 📍",
            message = "Donasi Buku (DON-20261009-4591) telah ditandai diserahkan. Menunggu konfirmasi penerimaan fisik di ReUse Hub Senopati.",
            donationId = "DON-20261009-4591",
            timestamp = "12 Okt 2026",
            isRead = false,
            type = "HANDOVER"
        )
    )
}
