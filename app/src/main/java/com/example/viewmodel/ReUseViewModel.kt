package com.example.viewmodel

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.MockData
import com.example.model.AiQualityInspectionResult
import com.example.model.CartItem
import com.example.model.ChatMessage
import com.example.model.AUTHORIZED_DROP_HUBS
import com.example.model.DeliveryMethod
import com.example.model.DonationAiInspectionResult
import com.example.model.DonationHistoryItem
import com.example.model.DonationItem
import com.example.model.DonationNotification
import com.example.model.DonationRecord
import com.example.model.DonationStatus
import com.example.model.DonationSubmission
import com.example.model.Donatur
import com.example.model.DropOffHubLocation
import com.example.model.RewardTransaction
import com.example.model.MerchantChatMessage
import com.example.model.MerchantChatThread
import com.example.model.Order
import com.example.model.OrderItem
import com.example.model.OrderStatus
import com.example.model.OrderTimelineStep
import com.example.model.Product
import com.example.model.Reward
import com.example.model.SenderType
import com.example.model.UploadedProductImage
import com.example.model.OfferedTradeItem
import com.example.model.TopUpPayer
import com.example.model.TradeAiAssessment
import com.example.model.TradeAgreement
import com.example.model.TradeNegotiationEvent
import com.example.model.TradeProposal
import com.example.model.TradeStatus
import com.example.util.GeminiVisionService
import com.example.util.ImageUploadHelper
import com.example.util.TradeStorageHelper
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

enum class AppScreen {
    SPLASH,
    AUTH,
    HOME,
    EXPLORE,
    AI_ASSISTANT,
    SELL,
    PROFILE,
    PRODUCT_DETAIL,
    DONATION_HUB,
    DONATION_WIZARD,
    DONATION_DETAIL,
    LEADERBOARD,
    DONATUR_PROFILE,
    POINTS_REWARD,
    CART,
    MERCHANT_CHAT,
    MY_ORDERS,
    ORDER_DETAIL,
    TRADE_DISCOVERY,
    TRADE_PROPOSAL,
    TRADE_MANAGEMENT,
    TRADE_DETAIL
}

data class ReUseUiState(
    val currentScreen: AppScreen = AppScreen.SPLASH,
    val previousScreen: AppScreen? = null,
    val backStack: List<AppScreen> = emptyList(),
    val isLoggedIn: Boolean = false,
    val currentUserName: String = "Andika Pratama",
    val currentUserHandle: String = "@andika_reuse",
    val currentUserEmail: String = "andika@reuse.id",
    val selectedProduct: Product? = null,
    val selectedDonatur: Donatur? = null,
    val userPoints: Int = 2450,
    val totalDonatedItems: Int = 18,
    val co2SavedKg: Int = 120,
    val peopleHelped: Int = 36,
    val claimedDailyLogin: Boolean = false,
    val searchQuery: String = "",
    val selectedCategory: String = "Semua",
    val leaderboardTimeframe: String = "Mingguan", // Mingguan, Bulanan, Sepanjang Waktu
    val pointsTab: String = "Voucher", // Voucher, Produk, Donasi
    val allProducts: List<Product> = MockData.sampleProducts,
    val flashSaleProducts: List<Product> = MockData.flashSaleProducts,
    val donaturs: List<Donatur> = MockData.leaderboardDonaturs,
    val rewards: List<Reward> = MockData.rewardsList,
    val cart: List<CartItem> = emptyList(),
    val orders: List<Order> = MockData.sampleOrders,
    val selectedOrderStatus: OrderStatus = OrderStatus.BELUM_BAYAR,
    val selectedOrder: Order? = null,
    val isOrdersLoading: Boolean = false,
    val ordersError: String? = null,
    val isOrderHistoryMode: Boolean = false,
    val chatMessages: List<ChatMessage> = listOf(
        ChatMessage(
            id = "msg_1",
            isFromUser = true,
            text = "Saya butuh laptop untuk kuliah budget 5 juta",
            timestamp = "09:40"
        ),
        ChatMessage(
            id = "msg_2",
            isFromUser = false,
            text = "Baik! Berikut rekomendasi laptop terbaik untuk kebutuhan kuliah dengan budget maksimal 5 juta.",
            timestamp = "09:41",
            recommendations = MockData.sampleProducts.filter { it.price in 4000000L..5000000L }
        )
    ),
    val isAiThinking: Boolean = false,
    val activeChatSeller: String? = null,
    val openedChatFromInbox: Boolean = false,
    val isMerchantTyping: Boolean = false,
    val merchantChats: Map<String, MerchantChatThread> = MockData.sampleProducts.take(3).associate { prod ->
        prod.sellerName to MerchantChatThread(
            conversationId = "conv_${prod.sellerName.replace(" ", "_").lowercase()}_${prod.id}",
            sellerName = prod.sellerName,
            sellerRating = prod.sellerRating,
            sellerActiveTime = prod.sellerActiveTime,
            product = prod,
            messages = listOf(
                MerchantChatMessage(
                    id = "init_${prod.id}",
                    isFromUser = false,
                    text = "Halo kak! Selamat datang di ${prod.sellerName} 👋 Barang ${prod.name} (Kondisi ${prod.conditionScore}/100 ${prod.conditionGrade}) masih ready siap kirim hari ini. Silakan tanya-tanya atau ajukan nego harga ya!",
                    timestamp = "09:30",
                    senderType = SenderType.SELLER
                )
            )
        )
    },
    val toastMessage: String? = null,
    val appliedVoucher: Reward? = null,
    val uploadedImages: List<UploadedProductImage> = emptyList(),
    val isUploadingImage: Boolean = false,
    val imageUploadError: String? = null,
    val isScanningAI: Boolean = false,
    val aiScanCompleted: Boolean = false,
    val aiInspectionResult: AiQualityInspectionResult? = null,
    val aiScanError: String? = null,
    // --- ReUse Donation Management State ---
    val donations: List<DonationRecord> = MockData.sampleDonations,
    val selectedDonation: DonationRecord? = null,
    val isCoordinatorMode: Boolean = false,
    val donationDraftItems: List<DonationItem> = emptyList(),
    val currentDraftItemName: String = "",
    val currentDraftCategory: String = "Pakaian & Fashion",
    val currentDraftQuantity: Int = 1,
    val currentDraftDeclaredCondition: String = "Sangat Layak Pakai",
    val currentDraftDescription: String = "",
    val donationUploadedImages: List<UploadedProductImage> = emptyList(),
    val isUploadingDonationImage: Boolean = false,
    val donationImageUploadError: String? = null,
    val isScanningDonationAI: Boolean = false,
    val currentDonationAiResult: DonationAiInspectionResult? = null,
    val donationAiError: String? = null,
    val selectedDeliveryMethod: DeliveryMethod = DeliveryMethod.PICKUP,
    val donationScheduledDate: String = "",
    val donationScheduledTimeSlot: String = "09:00 - 12:00 Pagi",
    val donationPickupAddress: String = "Jl. Senopati No. 12, Kebayoran Baru, Jakarta Selatan",
    val donationSelectedDropHub: DropOffHubLocation = AUTHORIZED_DROP_HUBS[0],
    val donationContactName: String = "Andika Pratama",
    val donationContactPhone: String = "0812-3456-7890",
    val donationDeliveryNotes: String = "",
    val rewardTransactions: List<RewardTransaction> = MockData.sampleRewardTransactions,
    val donationNotifications: List<DonationNotification> = MockData.sampleDonationNotifications
) {
    val pendingDonationPoints: Int
        get() = donations
            .filter { it.status in listOf(DonationStatus.SCHEDULED, DonationStatus.AWAITING_HANDOVER, DonationStatus.IN_TRANSIT, DonationStatus.RECEIVED, DonationStatus.UNDER_REVIEW) }
            .sumOf { it.totalEstimatedPoints }

    val totalPointsEarnedFromDonations: Int
        get() = rewardTransactions.sumOf { it.points }
}

class ReUseViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(ReUseUiState())
    val uiState: StateFlow<ReUseUiState> = _uiState.asStateFlow()

    fun completeSplash(alreadyLoggedIn: Boolean, savedName: String?, savedEmail: String?, savedHandle: String?) {
        _uiState.update { current ->
            if (alreadyLoggedIn) {
                current.copy(
                    isLoggedIn = true,
                    currentUserName = savedName ?: current.currentUserName,
                    currentUserEmail = savedEmail ?: current.currentUserEmail,
                    currentUserHandle = savedHandle ?: current.currentUserHandle,
                    currentScreen = AppScreen.HOME,
                    backStack = emptyList()
                )
            } else {
                current.copy(
                    isLoggedIn = false,
                    currentScreen = AppScreen.AUTH,
                    backStack = emptyList()
                )
            }
        }
    }

    fun completeAuth(name: String, email: String, handle: String, isNewRegistration: Boolean) {
        _uiState.update { current ->
            val bonusPoints = if (isNewRegistration) 100 else 0
            val welcomeMsg = if (isNewRegistration) {
                "Selamat datang di ReUse, $name! +100 Poin pengguna baru ditambahkan 🎉"
            } else {
                "Selamat datang kembali, $name! 👋"
            }
            current.copy(
                isLoggedIn = true,
                currentUserName = name,
                currentUserEmail = email,
                currentUserHandle = handle,
                userPoints = current.userPoints + bonusPoints,
                currentScreen = AppScreen.HOME,
                backStack = emptyList(),
                toastMessage = welcomeMsg
            )
        }
    }

    fun logout() {
        _uiState.update { current ->
            current.copy(
                isLoggedIn = false,
                currentScreen = AppScreen.AUTH,
                backStack = emptyList(),
                toastMessage = "Berhasil keluar dari akun."
            )
        }
    }

    fun navigateTo(screen: AppScreen) {
        _uiState.update { current ->
            if (current.currentScreen == screen) return@update current
            val newStack = if (screen == AppScreen.HOME) {
                emptyList()
            } else {
                (current.backStack + current.currentScreen).takeLast(15)
            }
            current.copy(
                previousScreen = current.currentScreen,
                backStack = newStack,
                currentScreen = screen
            )
        }
    }

    fun navigateBack() {
        _uiState.update { current ->
            // If user opened a specific merchant chat from the Chat Merchant Inbox,
            // pressing Back returns to the Chat Merchant Inbox first.
            if (current.currentScreen == AppScreen.MERCHANT_CHAT &&
                current.activeChatSeller != null &&
                current.openedChatFromInbox
            ) {
                return@update current.copy(
                    activeChatSeller = null,
                    openedChatFromInbox = false
                )
            }

            // Pop from backStack until we find a screen different from currentScreen
            val trimmedStack = current.backStack.dropLastWhile { it == current.currentScreen }
            val target = trimmedStack.lastOrNull() ?: when (current.currentScreen) {
                AppScreen.DONATION_WIZARD,
                AppScreen.DONATION_DETAIL -> AppScreen.DONATION_HUB
                AppScreen.DONATUR_PROFILE -> AppScreen.LEADERBOARD
                AppScreen.LEADERBOARD -> AppScreen.DONATION_HUB
                else -> AppScreen.HOME
            }
            val remainingStack = if (trimmedStack.isNotEmpty()) trimmedStack.dropLast(1) else emptyList()

            current.copy(
                currentScreen = target,
                previousScreen = remainingStack.lastOrNull(),
                backStack = remainingStack,
                activeChatSeller = if (current.currentScreen == AppScreen.MERCHANT_CHAT) null else current.activeChatSeller,
                openedChatFromInbox = false
            )
        }
    }

    fun openProductDetail(product: Product) {
        _uiState.update { current ->
            val newStack = if (current.currentScreen != AppScreen.PRODUCT_DETAIL) {
                (current.backStack + current.currentScreen).takeLast(15)
            } else current.backStack
            current.copy(
                selectedProduct = product,
                previousScreen = current.currentScreen,
                backStack = newStack,
                currentScreen = AppScreen.PRODUCT_DETAIL
            )
        }
    }

    fun openMerchantChat(product: Product) {
        _uiState.update { current ->
            val seller = product.sellerName
            val existingThread = current.merchantChats[seller]
            val conversationId = existingThread?.conversationId ?: "conv_${seller.replace(" ", "_").lowercase()}_${product.id}"
            val updatedThread = if (existingThread != null) {
                existingThread.copy(product = product)
            } else {
                MerchantChatThread(
                    conversationId = conversationId,
                    sellerName = seller,
                    sellerRating = product.sellerRating,
                    sellerActiveTime = product.sellerActiveTime,
                    product = product,
                    messages = listOf(
                        MerchantChatMessage(
                            id = UUID.randomUUID().toString(),
                            isFromUser = false,
                            text = "Halo kak! Selamat datang di $seller 👋 Barang ${product.name} (Skor AI ${product.conditionScore}/100 - ${product.conditionGrade}) masih ready dan siap dikirim. Ada yang ingin ditanyakan atau mau nego harga?",
                            timestamp = "Sekarang",
                            senderType = SenderType.SELLER
                        )
                    )
                )
            }
            val wasInInbox = current.currentScreen == AppScreen.MERCHANT_CHAT && current.activeChatSeller == null
            val newStack = if (current.currentScreen != AppScreen.MERCHANT_CHAT) {
                (current.backStack + current.currentScreen).takeLast(15)
            } else current.backStack

            current.copy(
                selectedProduct = product,
                activeChatSeller = seller,
                openedChatFromInbox = wasInInbox,
                merchantChats = current.merchantChats + (seller to updatedThread),
                previousScreen = newStack.lastOrNull() ?: AppScreen.HOME,
                backStack = newStack,
                currentScreen = AppScreen.MERCHANT_CHAT
            )
        }
    }

    fun openChatInbox() {
        _uiState.update { current ->
            val newStack = if (current.currentScreen != AppScreen.MERCHANT_CHAT) {
                (current.backStack + current.currentScreen).takeLast(15)
            } else current.backStack

            current.copy(
                activeChatSeller = null,
                openedChatFromInbox = false,
                previousScreen = newStack.lastOrNull() ?: AppScreen.HOME,
                backStack = newStack,
                currentScreen = AppScreen.MERCHANT_CHAT
            )
        }
    }

    fun sendMerchantMessage(text: String) {
        if (text.isBlank()) return
        val seller = _uiState.value.activeChatSeller ?: return
        val thread = _uiState.value.merchantChats[seller] ?: return

        val userMsg = MerchantChatMessage(
            id = UUID.randomUUID().toString(),
            isFromUser = true,
            text = text,
            timestamp = "Sekarang",
            senderType = SenderType.BUYER
        )

        val updatedThread = thread.copy(messages = thread.messages + userMsg)
        _uiState.update { current ->
            current.copy(
                merchantChats = current.merchantChats + (seller to updatedThread),
                isMerchantTyping = true
            )
        }

        viewModelScope.launch {
            delay(850)
            val currentThread = _uiState.value.merchantChats[seller] ?: return@launch
            val prod = currentThread.product

            val reply = com.example.util.MerchantChatEngine.generateReply(
                customerMessage = text,
                product = prod,
                sellerName = seller,
                recentOrders = _uiState.value.orders,
                pendingQuestion = currentThread.pendingSellerQuestion
            )

            _uiState.update { state ->
                val latestThread = state.merchantChats[seller] ?: currentThread
                val updatedWithReplies = latestThread.copy(
                    messages = latestThread.messages + reply.messages,
                    pendingSellerQuestion = reply.updatedPendingQuestion ?: latestThread.pendingSellerQuestion
                )
                state.copy(
                    merchantChats = state.merchantChats + (seller to updatedWithReplies),
                    isMerchantTyping = false
                )
            }
        }
    }

    fun simulateSellerDirectAnswer(sellerAnswer: String) {
        val seller = _uiState.value.activeChatSeller ?: return
        val thread = _uiState.value.merchantChats[seller] ?: return
        val sellerMsg = MerchantChatMessage(
            id = UUID.randomUUID().toString(),
            isFromUser = false,
            text = sellerAnswer,
            timestamp = "Sekarang",
            senderType = SenderType.SELLER
        )
        _uiState.update { state ->
            val latest = state.merchantChats[seller] ?: thread
            state.copy(
                merchantChats = state.merchantChats + (seller to latest.copy(
                    messages = latest.messages + sellerMsg,
                    pendingSellerQuestion = null
                ))
            )
        }
    }

    fun sendMerchantOffer(offerPrice: Long) {
        val seller = _uiState.value.activeChatSeller ?: return
        val thread = _uiState.value.merchantChats[seller] ?: return
        val prod = thread.product
        val formattedOffer = "Rp" + String.format("%,d", offerPrice).replace(',', '.')

        val userOfferMsg = MerchantChatMessage(
            id = UUID.randomUUID().toString(),
            isFromUser = true,
            text = "Saya mengajukan penawaran harga $formattedOffer untuk ${prod.name}.",
            timestamp = "Sekarang",
            offerPrice = offerPrice,
            offerStatus = "Menunggu",
            senderType = SenderType.BUYER
        )

        val updatedThread = thread.copy(messages = thread.messages + userOfferMsg)
        _uiState.update { current ->
            current.copy(
                merchantChats = current.merchantChats + (seller to updatedThread),
                isMerchantTyping = true
            )
        }

        viewModelScope.launch {
            delay(1000)
            val minAcceptablePrice = (prod.price * 0.80).toLong()
            val isAccepted = offerPrice >= minAcceptablePrice
            val counterPrice = (prod.price * 0.90).toLong()
            val formattedCounter = "Rp" + String.format("%,d", counterPrice).replace(',', '.')

            val replyMsg = if (isAccepted) {
                MerchantChatMessage(
                    id = UUID.randomUUID().toString(),
                    isFromUser = false,
                    text = "Tawaran $formattedOffer disetujui! 🎉 Silakan klik tombol Checkout Harga Nego di bawah untuk menyelesaikan pembayaran via Escrow ReUse.",
                    timestamp = "Sekarang",
                    offerPrice = offerPrice,
                    offerStatus = "Diterima",
                    senderType = SenderType.SELLER
                )
            } else {
                MerchantChatMessage(
                    id = UUID.randomUUID().toString(),
                    isFromUser = false,
                    text = "Maaf kak belum dapat kalau di $formattedOffer 🙏 Karena kondisi unit masih ${prod.conditionScore}/100 (${prod.conditionGrade}), paling pas saya lepas di harga $formattedCounter ya kak.",
                    timestamp = "Sekarang",
                    offerPrice = counterPrice,
                    offerStatus = "Diterima",
                    senderType = SenderType.SELLER
                )
            }

            _uiState.update { state ->
                val latestThread = state.merchantChats[seller] ?: updatedThread
                state.copy(
                    merchantChats = state.merchantChats + (seller to latestThread.copy(messages = latestThread.messages + replyMsg)),
                    isMerchantTyping = false
                )
            }
        }
    }

    fun acceptOfferAndCheckout(product: Product, negotiatedPrice: Long) {
        val discountedProduct = product.copy(
            price = negotiatedPrice,
            originalPrice = product.price
        )
        _uiState.update { current ->
            val existing = current.cart.find { it.product.id == product.id }
            val newCart = if (existing != null) {
                current.cart.map {
                    if (it.product.id == product.id) it.copy(product = discountedProduct) else it
                }
            } else {
                current.cart + CartItem(product = discountedProduct, quantity = 1)
            }
            val newStack = if (current.currentScreen != AppScreen.CART) {
                (current.backStack + current.currentScreen).takeLast(15)
            } else current.backStack
            current.copy(
                cart = newCart,
                previousScreen = current.currentScreen,
                backStack = newStack,
                currentScreen = AppScreen.CART,
                toastMessage = "Harga nego diterapkan ke keranjang!"
            )
        }
    }

    fun openDonaturProfile(donatur: Donatur) {
        _uiState.update { current ->
            val newStack = if (current.currentScreen != AppScreen.DONATUR_PROFILE) {
                (current.backStack + current.currentScreen).takeLast(15)
            } else current.backStack
            current.copy(
                selectedDonatur = donatur,
                previousScreen = current.currentScreen,
                backStack = newStack,
                currentScreen = AppScreen.DONATUR_PROFILE
            )
        }
    }

    fun toggleFavorite(productId: String) {
        _uiState.update { current ->
            val updated = current.allProducts.map {
                if (it.id == productId) it.copy(isFavorite = !it.isFavorite) else it
            }
            val updatedSelected = if (current.selectedProduct?.id == productId) {
                current.selectedProduct.copy(isFavorite = !current.selectedProduct.isFavorite)
            } else current.selectedProduct
            current.copy(allProducts = updated, selectedProduct = updatedSelected)
        }
    }

    fun setSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun selectCategory(category: String) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun selectLeaderboardTimeframe(timeframe: String) {
        _uiState.update { it.copy(leaderboardTimeframe = timeframe) }
    }

    fun selectPointsTab(tab: String) {
        _uiState.update { it.copy(pointsTab = tab) }
    }

    fun addToCart(product: Product) {
        _uiState.update { current ->
            val existing = current.cart.find { it.product.id == product.id }
            val newCart = if (existing != null) {
                current.cart.map {
                    if (it.product.id == product.id) it.copy(quantity = it.quantity + 1) else it
                }
            } else {
                current.cart + CartItem(product = product, quantity = 1)
            }
            current.copy(cart = newCart, toastMessage = "Ditambahkan ke keranjang!")
        }
    }

    fun removeFromCart(productId: String) {
        _uiState.update { current ->
            current.copy(cart = current.cart.filterNot { it.product.id == productId })
        }
    }

    fun updateCartQuantity(productId: String, delta: Int) {
        _uiState.update { current ->
            val newCart = current.cart.mapNotNull {
                if (it.product.id == productId) {
                    val newQ = it.quantity + delta
                    if (newQ > 0) it.copy(quantity = newQ) else null
                } else it
            }
            current.copy(cart = newCart)
        }
    }

    fun claimDailyLogin() {
        _uiState.update { current ->
            if (!current.claimedDailyLogin) {
                current.copy(
                    userPoints = current.userPoints + 5,
                    claimedDailyLogin = true,
                    toastMessage = "Berhasil klaim +5 ReUse Points harian!"
                )
            } else {
                current.copy(toastMessage = "Poin harian sudah diklaim hari ini.")
            }
        }
    }

    fun redeemReward(reward: Reward) {
        _uiState.update { current ->
            if (current.userPoints >= reward.pointsCost) {
                val updatedRewards = current.rewards.map {
                    if (it.id == reward.id) it.copy(isRedeemed = true) else it
                }
                current.copy(
                    userPoints = current.userPoints - reward.pointsCost,
                    rewards = updatedRewards,
                    appliedVoucher = if (reward.type == com.example.model.RewardType.VOUCHER) reward else current.appliedVoucher,
                    toastMessage = "Berhasil menukar ${reward.title}!"
                )
            } else {
                current.copy(toastMessage = "Poin tidak mencukupi untuk menukar reward ini.")
            }
        }
    }

    // =========================================================================
    // REUSE DONATE & AI QUALITY ASSESSMENT WORKFLOW
    // =========================================================================

    fun openDonationHub() {
        _uiState.update { current ->
            val newStack = if (current.currentScreen != AppScreen.DONATION_HUB) {
                (current.backStack + current.currentScreen).takeLast(15)
            } else current.backStack
            current.copy(currentScreen = AppScreen.DONATION_HUB, backStack = newStack)
        }
    }

    fun openDonationWizard() {
        _uiState.update { current ->
            val newStack = (current.backStack + current.currentScreen).takeLast(15)
            current.copy(
                currentScreen = AppScreen.DONATION_WIZARD,
                backStack = newStack,
                currentDraftItemName = "",
                currentDraftCategory = "Pakaian & Fashion",
                currentDraftQuantity = 1,
                currentDraftDeclaredCondition = "Sangat Layak Pakai",
                currentDraftDescription = "",
                donationUploadedImages = emptyList(),
                isUploadingDonationImage = false,
                donationImageUploadError = null,
                isScanningDonationAI = false,
                currentDonationAiResult = null,
                donationAiError = null,
                donationDraftItems = emptyList(),
                selectedDeliveryMethod = DeliveryMethod.PICKUP,
                donationScheduledDate = "15 Oktober 2026",
                donationScheduledTimeSlot = "09:00 - 12:00 Pagi",
                donationPickupAddress = "Jl. Senopati No. 12, Kebayoran Baru, Jakarta Selatan",
                donationSelectedDropHub = AUTHORIZED_DROP_HUBS[0],
                donationContactName = current.currentUserName,
                donationContactPhone = "0812-3456-7890",
                donationDeliveryNotes = ""
            )
        }
    }

    fun openDonationDetail(donation: DonationRecord) {
        _uiState.update { current ->
            val newStack = (current.backStack + current.currentScreen).takeLast(15)
            current.copy(
                selectedDonation = donation,
                currentScreen = AppScreen.DONATION_DETAIL,
                backStack = newStack
            )
        }
    }

    fun toggleCoordinatorMode() {
        _uiState.update { it.copy(isCoordinatorMode = !it.isCoordinatorMode) }
    }

    fun updateDraftItemName(name: String) {
        _uiState.update { it.copy(currentDraftItemName = name) }
    }

    fun updateDraftCategory(category: String) {
        _uiState.update { it.copy(currentDraftCategory = category) }
    }

    fun updateDraftQuantity(qty: Int) {
        _uiState.update { it.copy(currentDraftQuantity = qty.coerceAtLeast(1)) }
    }

    fun updateDraftDeclaredCondition(cond: String) {
        _uiState.update { it.copy(currentDraftDeclaredCondition = cond) }
    }

    fun updateDraftDescription(desc: String) {
        _uiState.update { it.copy(currentDraftDescription = desc) }
    }

    fun addDonationUploadedImageUri(context: Context, uri: Uri) {
        val currentImages = _uiState.value.donationUploadedImages
        if (currentImages.size >= 5) {
            _uiState.update { it.copy(donationImageUploadError = "Maksimal 5 foto per barang donasi.") }
            return
        }
        _uiState.update { it.copy(isUploadingDonationImage = true, donationImageUploadError = null) }
        viewModelScope.launch {
            val isFirst = currentImages.isEmpty()
            val label = when (currentImages.size) {
                0 -> "Foto Utama"
                1 -> "Tampak Samping"
                2 -> "Tampak Belakang"
                else -> "Detail Kondisi"
            }
            when (val res = ImageUploadHelper.processUriImage(context, uri, angleLabel = label, isPrimary = isFirst)) {
                is ImageUploadHelper.ImageValidationResult.Success -> {
                    _uiState.update { current ->
                        current.copy(
                            isUploadingDonationImage = false,
                            donationUploadedImages = current.donationUploadedImages + res.uploadedImage,
                            donationImageUploadError = null
                        )
                    }
                }
                is ImageUploadHelper.ImageValidationResult.Error -> {
                    _uiState.update { it.copy(isUploadingDonationImage = false, donationImageUploadError = res.message) }
                }
            }
        }
    }

    fun addDonationCameraImageBitmap(context: Context, bitmap: Bitmap) {
        val currentImages = _uiState.value.donationUploadedImages
        if (currentImages.size >= 5) {
            _uiState.update { it.copy(donationImageUploadError = "Maksimal 5 foto per barang donasi.") }
            return
        }
        _uiState.update { it.copy(isUploadingDonationImage = true, donationImageUploadError = null) }
        viewModelScope.launch {
            val isFirst = currentImages.isEmpty()
            val label = if (isFirst) "Foto Utama (Kamera)" else "Foto Sudut ${currentImages.size + 1}"
            when (val res = ImageUploadHelper.processCameraBitmap(context, bitmap, angleLabel = label, isPrimary = isFirst)) {
                is ImageUploadHelper.ImageValidationResult.Success -> {
                    _uiState.update { current ->
                        current.copy(
                            isUploadingDonationImage = false,
                            donationUploadedImages = current.donationUploadedImages + res.uploadedImage,
                            donationImageUploadError = null
                        )
                    }
                }
                is ImageUploadHelper.ImageValidationResult.Error -> {
                    _uiState.update { it.copy(isUploadingDonationImage = false, donationImageUploadError = res.message) }
                }
            }
        }
    }

    fun addDonationSampleImageResource(context: Context, drawableResId: Int, label: String) {
        val currentImages = _uiState.value.donationUploadedImages
        if (currentImages.size >= 5) {
            _uiState.update { it.copy(donationImageUploadError = "Maksimal 5 foto per barang donasi.") }
            return
        }
        _uiState.update { it.copy(isUploadingDonationImage = true, donationImageUploadError = null) }
        viewModelScope.launch {
            val isFirst = currentImages.isEmpty()
            when (val res = ImageUploadHelper.processDrawableSample(context, drawableResId, label = label, isPrimary = isFirst)) {
                is ImageUploadHelper.ImageValidationResult.Success -> {
                    _uiState.update { current ->
                        current.copy(
                            isUploadingDonationImage = false,
                            donationUploadedImages = current.donationUploadedImages + res.uploadedImage,
                            donationImageUploadError = null
                        )
                    }
                }
                is ImageUploadHelper.ImageValidationResult.Error -> {
                    _uiState.update { it.copy(isUploadingDonationImage = false, donationImageUploadError = res.message) }
                }
            }
        }
    }

    fun removeDonationUploadedImage(id: String) {
        _uiState.update { current ->
            val remaining = current.donationUploadedImages.filterNot { it.id == id }
            val updated = remaining.mapIndexed { index, img ->
                img.copy(
                    isPrimary = index == 0,
                    angleLabel = if (index == 0) "Foto Utama" else img.angleLabel
                )
            }
            current.copy(
                donationUploadedImages = updated,
                currentDonationAiResult = if (updated.isEmpty()) null else current.currentDonationAiResult
            )
        }
    }

    fun runDonationAiInspection(context: Context) {
        val images = _uiState.value.donationUploadedImages
        if (images.isEmpty()) {
            _uiState.update {
                it.copy(
                    donationImageUploadError = "Upload minimal 1 foto barang donasi untuk memulai AI Quality Check."
                )
            }
            return
        }

        val name = _uiState.value.currentDraftItemName
        val cat = _uiState.value.currentDraftCategory
        val cond = _uiState.value.currentDraftDeclaredCondition

        _uiState.update { it.copy(isScanningDonationAI = true, donationAiError = null, donationImageUploadError = null) }

        viewModelScope.launch {
            val bitmaps = images.mapNotNull { ImageUploadHelper.loadBitmapFromUri(context, it.uriString) }
            if (bitmaps.isEmpty()) {
                _uiState.update {
                    it.copy(
                        isScanningDonationAI = false,
                        donationAiError = "Gagal memuat file foto untuk dianalisis. Coba unggah ulang foto."
                    )
                }
                return@launch
            }

            val result = GeminiVisionService.inspectDonationItem(
                bitmaps = bitmaps,
                itemNameHint = name.ifBlank { null },
                userCategoryHint = cat.ifBlank { null },
                declaredConditionHint = cond.ifBlank { null }
            )

            result.onSuccess { inspection ->
                _uiState.update { current ->
                    current.copy(
                        isScanningDonationAI = false,
                        currentDonationAiResult = inspection,
                        currentDraftCategory = inspection.detectedCategory.ifBlank { current.currentDraftCategory },
                        donationAiError = null,
                        toastMessage = "AI Quality Check: ${inspection.visibleCondition} (Estimasi ${inspection.estimatedPoints} Poin)"
                    )
                }
            }.onFailure { error ->
                _uiState.update { current ->
                    current.copy(
                        isScanningDonationAI = false,
                        donationAiError = error.localizedMessage ?: "Terjadi kendala saat menganalisis foto donasi. Pastikan koneksi internet stabil."
                    )
                }
            }
        }
    }

    fun addCurrentItemToDraftDonation() {
        val current = _uiState.value
        val name = current.currentDraftItemName.trim()
        if (name.isBlank() || current.donationUploadedImages.isEmpty()) {
            _uiState.update { it.copy(toastMessage = "Lengkapi nama barang dan upload minimal 1 foto.") }
            return
        }
        val ai = current.currentDonationAiResult
        val newItem = DonationItem(
            id = "item_${UUID.randomUUID().toString().take(8)}",
            itemName = name,
            category = current.currentDraftCategory,
            description = current.currentDraftDescription.ifBlank { "Barang donasi layak pakai." },
            quantity = current.currentDraftQuantity,
            imageUris = current.donationUploadedImages.map { it.uriString },
            declaredCondition = current.currentDraftDeclaredCondition,
            aiAssessedCondition = ai?.visibleCondition ?: "Good",
            aiConditionScore = ai?.conditionScore ?: 75,
            aiObservedDefects = ai?.observedDefects ?: emptyList(),
            aiObservedHighlights = ai?.observedHighlights ?: emptyList(),
            aiMissingInformation = ai?.missingInformation,
            aiPhotoQuality = ai?.photoQuality,
            aiEligibilityRecommendation = ai?.eligibilityRecommendation ?: "Layak Didonasikan",
            estimatedPoints = (ai?.estimatedPoints ?: 120).coerceIn(0, 200), // STRICT CAP 200 PER ITEM
            finalPoints = 0,
            pointsExplanation = ai?.pointsExplanation ?: "Estimasi poin berdasarkan kelayakan fisik barang.",
            isEligible = ai?.isEligible ?: true
        )
        _uiState.update { state ->
            state.copy(
                donationDraftItems = state.donationDraftItems + newItem,
                currentDraftItemName = "",
                currentDraftDescription = "",
                currentDraftQuantity = 1,
                donationUploadedImages = emptyList(),
                currentDonationAiResult = null,
                toastMessage = "Barang '${newItem.itemName}' ditambahkan ke paket donasi!"
            )
        }
    }

    fun removeDraftItem(itemId: String) {
        _uiState.update { current ->
            current.copy(
                donationDraftItems = current.donationDraftItems.filterNot { it.id == itemId }
            )
        }
    }

    fun updateSelectedDeliveryMethod(method: DeliveryMethod) {
        _uiState.update { it.copy(selectedDeliveryMethod = method) }
    }

    fun updateDonationSchedule(date: String, slot: String) {
        _uiState.update { it.copy(donationScheduledDate = date, donationScheduledTimeSlot = slot) }
    }

    fun updateDonationPickupAddress(address: String) {
        _uiState.update { it.copy(donationPickupAddress = address) }
    }

    fun updateDonationSelectedDropHub(hub: DropOffHubLocation) {
        _uiState.update { it.copy(donationSelectedDropHub = hub) }
    }

    fun updateDonationContact(name: String, phone: String, notes: String) {
        _uiState.update {
            it.copy(
                donationContactName = name,
                donationContactPhone = phone,
                donationDeliveryNotes = notes
            )
        }
    }

    fun submitScheduledDonation() {
        val current = _uiState.value
        val itemsToDonate = if (current.donationDraftItems.isNotEmpty()) {
            current.donationDraftItems
        } else if (current.currentDraftItemName.isNotBlank() && current.donationUploadedImages.isNotEmpty()) {
            // Auto wrap single item if user hasn't explicitly tapped "tambah barang lain"
            val ai = current.currentDonationAiResult
            listOf(
                DonationItem(
                    id = "item_${UUID.randomUUID().toString().take(8)}",
                    itemName = current.currentDraftItemName.trim(),
                    category = current.currentDraftCategory,
                    description = current.currentDraftDescription.ifBlank { "Barang donasi layak pakai." },
                    quantity = current.currentDraftQuantity,
                    imageUris = current.donationUploadedImages.map { it.uriString },
                    declaredCondition = current.currentDraftDeclaredCondition,
                    aiAssessedCondition = ai?.visibleCondition ?: "Good",
                    aiConditionScore = ai?.conditionScore ?: 75,
                    aiObservedDefects = ai?.observedDefects ?: emptyList(),
                    aiObservedHighlights = ai?.observedHighlights ?: emptyList(),
                    aiMissingInformation = ai?.missingInformation,
                    aiPhotoQuality = ai?.photoQuality,
                    aiEligibilityRecommendation = ai?.eligibilityRecommendation ?: "Layak Didonasikan",
                    estimatedPoints = (ai?.estimatedPoints ?: 120).coerceIn(0, 200),
                    finalPoints = 0,
                    pointsExplanation = ai?.pointsExplanation ?: "Estimasi poin berdasarkan kelayakan fisik barang.",
                    isEligible = ai?.isEligible ?: true
                )
            )
        } else {
            emptyList()
        }

        if (itemsToDonate.isEmpty()) {
            _uiState.update { it.copy(toastMessage = "Minimal harus ada 1 barang donasi.") }
            return
        }

        val donationId = "DON-${System.currentTimeMillis().toString().takeLast(8)}"
        val totalEstimated = itemsToDonate.sumOf { it.estimatedPoints }
        val date = current.donationScheduledDate.ifBlank { "15 Oktober 2026" }
        val slot = current.donationScheduledTimeSlot.ifBlank { "09:00 - 12:00 Pagi" }

        val newRecord = DonationRecord(
            id = donationId,
            donorId = "user_andika",
            donorName = current.currentUserName,
            items = itemsToDonate,
            status = DonationStatus.SCHEDULED,
            deliveryMethod = current.selectedDeliveryMethod,
            scheduledDate = date,
            scheduledTimeSlot = slot,
            pickupAddress = if (current.selectedDeliveryMethod == DeliveryMethod.PICKUP) current.donationPickupAddress else null,
            dropOffHub = if (current.selectedDeliveryMethod == DeliveryMethod.DROP_OFF) current.donationSelectedDropHub else null,
            contactName = current.donationContactName,
            contactPhone = current.donationContactPhone,
            deliveryNotes = current.donationDeliveryNotes,
            totalEstimatedPoints = totalEstimated,
            totalAwardedPoints = 0, // CRITICAL: Points remain pending until verified!
            createdAt = "Hari ini, 10:00 WIB",
            updatedAt = "Hari ini, 10:00 WIB"
        )

        val newNotification = DonationNotification(
            id = "notif_${UUID.randomUUID().toString().take(8)}",
            title = "Jadwal Donasi Berhasil Dibuat 📦",
            message = "Donasi $donationId dijadwalkan via ${current.selectedDeliveryMethod.title} pada $date ($slot). Estimasi $totalEstimated Poin pending verifikasi.",
            donationId = donationId,
            timestamp = "Baru saja",
            isRead = false,
            type = "SCHEDULED"
        )

        _uiState.update { state ->
            state.copy(
                donations = listOf(newRecord) + state.donations,
                selectedDonation = newRecord,
                donationDraftItems = emptyList(),
                currentDraftItemName = "",
                currentDraftDescription = "",
                donationUploadedImages = emptyList(),
                currentDonationAiResult = null,
                donationNotifications = listOf(newNotification) + state.donationNotifications,
                currentScreen = AppScreen.DONATION_DETAIL,
                toastMessage = "Jadwal donasi berhasil dibuat!"
            )
        }
    }

    fun markDonationHandedOver(donationId: String) {
        _uiState.update { current ->
            val donation = current.donations.find { it.id == donationId } ?: return@update current
            if (donation.status !in listOf(DonationStatus.SCHEDULED, DonationStatus.AWAITING_HANDOVER)) {
                return@update current
            }

            val newStatus = if (donation.deliveryMethod == DeliveryMethod.PICKUP) {
                DonationStatus.IN_TRANSIT
            } else {
                DonationStatus.RECEIVED
            }

            val updatedDonation = donation.copy(
                status = newStatus,
                handedOverAt = "Hari ini, 11:15 WIB",
                updatedAt = "Hari ini, 11:15 WIB"
            )

            val updatedList = current.donations.map {
                if (it.id == donationId) updatedDonation else it
            }

            val notif = DonationNotification(
                id = "notif_${UUID.randomUUID().toString().take(8)}",
                title = "Barang Donasi Telah Diserahkan 🚚",
                message = "Donasi ${donation.id} telah dicatat diserahkan. Menunggu pemeriksaan dan verifikasi fisik koordinator ReUse sebelum poin dicairkan.",
                donationId = donationId,
                timestamp = "Baru saja",
                isRead = false,
                type = "HANDOVER"
            )

            current.copy(
                donations = updatedList,
                selectedDonation = if (current.selectedDonation?.id == donationId) updatedDonation else current.selectedDonation,
                donationNotifications = listOf(notif) + current.donationNotifications,
                toastMessage = "Penyerahan dicatat. Menunggu verifikasi fisik koordinator ReUse!"
            )
        }
    }

    fun coordinatorVerifyAndAcceptDonation(
        donationId: String,
        verifiedBy: String = "Koordinator ReUse",
        notes: String = "Barang donasi sesuai foto, bersih dan layak pakai."
    ) {
        _uiState.update { current ->
            val donation = current.donations.find { it.id == donationId } ?: return@update current
            // Idempotency: Prevent double rewarding
            if (donation.status == DonationStatus.POINTS_AWARDED || donation.status == DonationStatus.ACCEPTED) {
                return@update current.copy(toastMessage = "Donasi ini sudah pernah diverifikasi dan poin telah dicairkan.")
            }

            val pointsToAward = donation.totalEstimatedPoints
            val txId = "REW_TX_${System.currentTimeMillis().toString().takeLast(6)}"

            val rewardTx = RewardTransaction(
                id = txId,
                userId = donation.donorId,
                donationId = donation.id,
                points = pointsToAward,
                description = "Reward Donasi ${donation.items.joinToString { it.itemName }} (Lolos Verifikasi)",
                status = "SUCCESS",
                timestamp = "Hari ini, 12:00 WIB",
                idempotencyKey = "IDEMP_${donation.id}"
            )

            val updatedItems = donation.items.map { it.copy(finalPoints = it.estimatedPoints) }
            val updatedDonation = donation.copy(
                items = updatedItems,
                status = DonationStatus.POINTS_AWARDED,
                totalAwardedPoints = pointsToAward,
                receivedAt = donation.receivedAt ?: "Hari ini, 11:45 WIB",
                verifiedBy = verifiedBy,
                verificationNotes = notes,
                rewardTransactionId = txId,
                updatedAt = "Hari ini, 12:00 WIB"
            )

            val updatedDonations = current.donations.map {
                if (it.id == donationId) updatedDonation else it
            }

            // Update user point wallet balance
            val newPoints = current.userPoints + pointsToAward

            // Update donor stats in leaderboard/profile
            val updatedDonaturs = current.donaturs.map { donatur ->
                if (donatur.isCurrentUser) {
                    donatur.copy(
                        points = donatur.points + pointsToAward,
                        donatedItemsCount = donatur.donatedItemsCount + donation.items.sumOf { it.quantity },
                        peopleHelpedCount = donatur.peopleHelpedCount + donation.items.size
                    )
                } else donatur
            }

            val notif = DonationNotification(
                id = "notif_${UUID.randomUUID().toString().take(8)}",
                title = "Donasi Diterima & Poin Dicairkan! 🎉",
                message = "Donasi ${donation.id} telah lolos verifikasi fisik. +$pointsToAward Poin ReUse berhasil ditambahkan ke dompet Anda!",
                donationId = donationId,
                timestamp = "Baru saja",
                isRead = false,
                type = "ACCEPTED"
            )

            current.copy(
                donations = updatedDonations,
                selectedDonation = if (current.selectedDonation?.id == donationId) updatedDonation else current.selectedDonation,
                userPoints = newPoints,
                totalDonatedItems = current.totalDonatedItems + donation.items.sumOf { it.quantity },
                co2SavedKg = current.co2SavedKg + (donation.items.size * 3),
                peopleHelped = current.peopleHelped + donation.items.size,
                donaturs = updatedDonaturs,
                rewardTransactions = listOf(rewardTx) + current.rewardTransactions,
                donationNotifications = listOf(notif) + current.donationNotifications,
                toastMessage = "Donasi disetujui! +$pointsToAward Poin berhasil dicairkan ke dompet."
            )
        }
    }

    fun coordinatorRejectDonation(
        donationId: String,
        verifiedBy: String = "Koordinator ReUse",
        reason: String
    ) {
        _uiState.update { current ->
            val donation = current.donations.find { it.id == donationId } ?: return@update current
            if (donation.status == DonationStatus.POINTS_AWARDED) {
                return@update current.copy(toastMessage = "Donasi yang sudah dicairkan poinnya tidak dapat ditolak.")
            }

            val updatedDonation = donation.copy(
                status = DonationStatus.REJECTED,
                totalAwardedPoints = 0,
                verifiedBy = verifiedBy,
                rejectionReason = reason,
                updatedAt = "Hari ini, 12:00 WIB"
            )

            val updatedDonations = current.donations.map {
                if (it.id == donationId) updatedDonation else it
            }

            val notif = DonationNotification(
                id = "notif_${UUID.randomUUID().toString().take(8)}",
                title = "Donasi Tidak Memenuhi Syarat ⚠️",
                message = "Donasi ${donation.id} tidak dapat diterima: $reason. Poin tidak diberikan.",
                donationId = donationId,
                timestamp = "Baru saja",
                isRead = false,
                type = "REJECTED"
            )

            current.copy(
                donations = updatedDonations,
                selectedDonation = if (current.selectedDonation?.id == donationId) updatedDonation else current.selectedDonation,
                donationNotifications = listOf(notif) + current.donationNotifications,
                toastMessage = "Donasi ditolak: $reason"
            )
        }
    }

    fun cancelDonation(donationId: String) {
        _uiState.update { current ->
            val donation = current.donations.find { it.id == donationId } ?: return@update current
            if (donation.status !in listOf(DonationStatus.SCHEDULED, DonationStatus.AWAITING_HANDOVER)) {
                return@update current.copy(toastMessage = "Hanya donasi berstatus dijadwalkan yang dapat dibatalkan.")
            }

            val updatedDonation = donation.copy(
                status = DonationStatus.CANCELLED,
                totalEstimatedPoints = 0,
                updatedAt = "Hari ini"
            )

            val updatedDonations = current.donations.map {
                if (it.id == donationId) updatedDonation else it
            }

            current.copy(
                donations = updatedDonations,
                selectedDonation = if (current.selectedDonation?.id == donationId) updatedDonation else current.selectedDonation,
                toastMessage = "Jadwal donasi berhasil dibatalkan."
            )
        }
    }

    // Legacy method maintained for backward compatibility
    fun submitDonation(submission: DonationSubmission) {
        viewModelScope.launch {
            _uiState.update { current ->
                val newHistory = DonationHistoryItem(
                    id = "don_${System.currentTimeMillis()}",
                    title = submission.itemName,
                    category = submission.category,
                    date = "Hari ini",
                    pointsEarned = submission.estimatedPoints,
                    status = "Sedang Diverifikasi"
                )
                val updatedDonaturs = current.donaturs.map { donatur ->
                    if (donatur.isCurrentUser) {
                        donatur.copy(
                            points = donatur.points + submission.estimatedPoints,
                            donatedItemsCount = donatur.donatedItemsCount + 1,
                            peopleHelpedCount = donatur.peopleHelpedCount + 1,
                            recentDonations = listOf(newHistory) + donatur.recentDonations
                        )
                    } else donatur
                }
                current.copy(
                    userPoints = current.userPoints + submission.estimatedPoints,
                    totalDonatedItems = current.totalDonatedItems + 1,
                    co2SavedKg = current.co2SavedKg + 5,
                    peopleHelped = current.peopleHelped + 1,
                    donaturs = updatedDonaturs,
                    toastMessage = "Donasi berhasil dikirim! +${submission.estimatedPoints} Poin ditambahkan."
                )
            }
        }
    }

    fun addUploadedImageUri(context: Context, uri: Uri) {
        val currentImages = _uiState.value.uploadedImages
        if (currentImages.size >= 5) {
            _uiState.update { it.copy(imageUploadError = "Maksimal 5 foto per barang.") }
            return
        }
        _uiState.update { it.copy(isUploadingImage = true, imageUploadError = null) }
        viewModelScope.launch {
            val isFirst = currentImages.isEmpty()
            val label = when (currentImages.size) {
                0 -> "Foto Utama"
                1 -> "Sudut Samping"
                2 -> "Sudut Belakang"
                else -> "Detail / Kondisi"
            }
            when (val res = ImageUploadHelper.processUriImage(context, uri, angleLabel = label, isPrimary = isFirst)) {
                is ImageUploadHelper.ImageValidationResult.Success -> {
                    _uiState.update { current ->
                        current.copy(
                            isUploadingImage = false,
                            uploadedImages = current.uploadedImages + res.uploadedImage,
                            imageUploadError = null
                        )
                    }
                }
                is ImageUploadHelper.ImageValidationResult.Error -> {
                    _uiState.update { it.copy(isUploadingImage = false, imageUploadError = res.message) }
                }
            }
        }
    }

    fun addCameraImageBitmap(context: Context, bitmap: Bitmap) {
        val currentImages = _uiState.value.uploadedImages
        if (currentImages.size >= 5) {
            _uiState.update { it.copy(imageUploadError = "Maksimal 5 foto per barang.") }
            return
        }
        _uiState.update { it.copy(isUploadingImage = true, imageUploadError = null) }
        viewModelScope.launch {
            val isFirst = currentImages.isEmpty()
            val label = when (currentImages.size) {
                0 -> "Foto Utama"
                1 -> "Sudut Samping"
                2 -> "Sudut Belakang"
                else -> "Detail / Kondisi"
            }
            when (val res = ImageUploadHelper.processCameraBitmap(context, bitmap, angleLabel = label, isPrimary = isFirst)) {
                is ImageUploadHelper.ImageValidationResult.Success -> {
                    _uiState.update { current ->
                        current.copy(
                            isUploadingImage = false,
                            uploadedImages = current.uploadedImages + res.uploadedImage,
                            imageUploadError = null
                        )
                    }
                }
                is ImageUploadHelper.ImageValidationResult.Error -> {
                    _uiState.update { it.copy(isUploadingImage = false, imageUploadError = res.message) }
                }
            }
        }
    }

    fun addSampleImageResource(context: Context, drawableResId: Int, label: String) {
        val currentImages = _uiState.value.uploadedImages
        if (currentImages.size >= 5) {
            _uiState.update { it.copy(imageUploadError = "Maksimal 5 foto per barang.") }
            return
        }
        _uiState.update { it.copy(isUploadingImage = true, imageUploadError = null) }
        viewModelScope.launch {
            val isFirst = currentImages.isEmpty()
            when (val res = ImageUploadHelper.processDrawableSample(context, drawableResId, label = label, isPrimary = isFirst)) {
                is ImageUploadHelper.ImageValidationResult.Success -> {
                    _uiState.update { current ->
                        current.copy(
                            isUploadingImage = false,
                            uploadedImages = current.uploadedImages + res.uploadedImage,
                            imageUploadError = null
                        )
                    }
                }
                is ImageUploadHelper.ImageValidationResult.Error -> {
                    _uiState.update { it.copy(isUploadingImage = false, imageUploadError = res.message) }
                }
            }
        }
    }

    fun removeUploadedImage(id: String) {
        _uiState.update { current ->
            val remaining = current.uploadedImages.filterNot { it.id == id }
            val updated = remaining.mapIndexed { index, img ->
                img.copy(
                    isPrimary = index == 0,
                    angleLabel = if (index == 0) "Foto Utama" else img.angleLabel
                )
            }
            current.copy(
                uploadedImages = updated,
                aiScanCompleted = if (updated.isEmpty()) false else current.aiScanCompleted,
                aiInspectionResult = if (updated.isEmpty()) null else current.aiInspectionResult
            )
        }
    }

    fun setPrimaryUploadedImage(id: String) {
        _uiState.update { current ->
            val updated = current.uploadedImages.map { img ->
                if (img.id == id) {
                    img.copy(isPrimary = true, angleLabel = "Foto Utama")
                } else {
                    img.copy(isPrimary = false)
                }
            }
            current.copy(uploadedImages = updated)
        }
    }

    fun runAiQualityInspection(context: Context) {
        val images = _uiState.value.uploadedImages
        if (images.isEmpty()) {
            _uiState.update {
                it.copy(
                    imageUploadError = "Upload minimal 1 foto barang untuk memulai AI Quality Check."
                )
            }
            return
        }

        _uiState.update { it.copy(isScanningAI = true, aiScanError = null, imageUploadError = null) }

        viewModelScope.launch {
            val bitmaps = images.mapNotNull { ImageUploadHelper.loadBitmapFromUri(context, it.uriString) }
            if (bitmaps.isEmpty()) {
                _uiState.update {
                    it.copy(
                        isScanningAI = false,
                        aiScanError = "Gagal memuat file foto untuk dianalisis. Coba unggah ulang foto."
                    )
                }
                return@launch
            }

            val result = GeminiVisionService.inspectProductImages(bitmaps)
            result.onSuccess { inspection ->
                _uiState.update { current ->
                    current.copy(
                        isScanningAI = false,
                        aiScanCompleted = true,
                        aiInspectionResult = inspection,
                        aiScanError = null,
                        toastMessage = "AI Quality Check selesai! Skor: ${inspection.conditionScore}/100"
                    )
                }
            }.onFailure { error ->
                _uiState.update { current ->
                    current.copy(
                        isScanningAI = false,
                        aiScanCompleted = false,
                        aiScanError = error.localizedMessage ?: "Terjadi kendala saat menganalisis foto. Pastikan koneksi internet stabil."
                    )
                }
            }
        }
    }

    fun resetSellFlow() {
        _uiState.update {
            it.copy(
                uploadedImages = emptyList(),
                isUploadingImage = false,
                imageUploadError = null,
                isScanningAI = false,
                aiScanCompleted = false,
                aiInspectionResult = null,
                aiScanError = null
            )
        }
    }

    fun addNewProduct(product: Product) {
        _uiState.update { current ->
            current.copy(
                allProducts = listOf(product) + current.allProducts,
                toastMessage = "Barang berhasil diverifikasi AI dan diterbitkan!",
                uploadedImages = emptyList(),
                isUploadingImage = false,
                imageUploadError = null,
                isScanningAI = false,
                aiScanCompleted = false,
                aiInspectionResult = null,
                aiScanError = null
            )
        }
    }

    fun sendChatMessage(text: String) {
        if (text.isBlank()) return

        val userMessage = ChatMessage(
            id = UUID.randomUUID().toString(),
            isFromUser = true,
            text = text,
            timestamp = "Sekarang"
        )

        _uiState.update { it.copy(chatMessages = it.chatMessages + userMessage, isAiThinking = true) }

        viewModelScope.launch {
            delay(1000) // realistic assistant thinking latency
            val lower = text.lowercase()
            val matchedProducts = when {
                lower.contains("laptop") || lower.contains("kuliah") || lower.contains("notebook") -> {
                    _uiState.value.allProducts.filter { it.name.contains("book", true) || it.name.contains("laptop", true) || it.name.contains("thinkpad", true) || it.name.contains("pavilion", true) }
                }
                lower.contains("audio") || lower.contains("headphone") || lower.contains("sony") || lower.contains("earbud") -> {
                    _uiState.value.allProducts.filter { it.name.contains("sony", true) || it.name.contains("wh", true) }
                }
                lower.contains("baju") || lower.contains("fashion") || lower.contains("kemeja") -> {
                    _uiState.value.allProducts.filter { it.category == "Fashion" }
                }
                lower.contains("meja") || lower.contains("kursi") || lower.contains("furniture") -> {
                    _uiState.value.allProducts.filter { it.category == "Furniture" }
                }
                lower.contains("game") || lower.contains("switch") || lower.contains("nintendo") -> {
                    _uiState.value.allProducts.filter { it.name.contains("switch", true) }
                }
                lower.contains("donasi") || lower.contains("poin") -> {
                    emptyList()
                }
                else -> {
                    _uiState.value.allProducts.take(3)
                }
            }

            val replyText = when {
                matchedProducts.isNotEmpty() ->
                    "Berdasarkan analisis AI ReUse, berikut ${matchedProducts.size} pilihan barang bekas berkualitas terbaik yang sesuai dengan kriteria dan budget kamu. Semua telah lulus verifikasi kondisi AI Quality Check!"
                lower.contains("donasi") ->
                    "Kamu bisa berdonasi barang layak pakai melalui menu Donasi di ReUse! Setiap barang yang didonasikan menghasilkan 100-500 ReUse Points dan menaikkan peringkatmu di Leaderboard Donasi 🌱"
                lower.contains("poin") ->
                    "ReUse Points saat ini adalah ${_uiState.value.userPoints} Poin. Kamu bisa menukarkannya dengan Voucher Diskon, Gratis Ongkir, atau Produk eksklusif di tab ReUse Points."
                else ->
                    "Halo! Saya AI Assistant ReUse. Saya siap membantu kamu mencari barang bekas idaman, menganalisis kualitas komponen secara instan, atau panduan donasi dan tukar tambah."
            }

            val aiMessage = ChatMessage(
                id = UUID.randomUUID().toString(),
                isFromUser = false,
                text = replyText,
                timestamp = "Sekarang",
                recommendations = matchedProducts
            )

            _uiState.update { it.copy(chatMessages = it.chatMessages + aiMessage, isAiThinking = false) }
        }
    }

    fun clearToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    fun openOrders(status: OrderStatus = OrderStatus.BELUM_BAYAR, isHistory: Boolean = false) {
        _uiState.update { current ->
            val newStack = if (current.currentScreen != AppScreen.MY_ORDERS) {
                (current.backStack + current.currentScreen).takeLast(15)
            } else current.backStack

            current.copy(
                selectedOrderStatus = if (isHistory) OrderStatus.SELESAI else status,
                isOrderHistoryMode = isHistory,
                previousScreen = current.currentScreen,
                backStack = newStack,
                currentScreen = AppScreen.MY_ORDERS
            )
        }
    }

    fun selectOrderStatus(status: OrderStatus) {
        _uiState.update { it.copy(selectedOrderStatus = status, isOrderHistoryMode = false) }
    }

    fun openOrderDetail(order: Order) {
        _uiState.update { current ->
            val newStack = if (current.currentScreen != AppScreen.ORDER_DETAIL) {
                (current.backStack + current.currentScreen).takeLast(15)
            } else current.backStack

            current.copy(
                selectedOrder = order,
                previousScreen = current.currentScreen,
                backStack = newStack,
                currentScreen = AppScreen.ORDER_DETAIL
            )
        }
    }

    fun openOrderDetailById(orderId: String) {
        val order = _uiState.value.orders.find { it.id == orderId }
        if (order != null) {
            openOrderDetail(order)
        }
    }

    fun payOrder(orderId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isOrdersLoading = true) }
            delay(800) // simulated payment verification
            _uiState.update { current ->
                val updatedOrders = current.orders.map { order ->
                    if (order.id == orderId) {
                        order.copy(
                            status = OrderStatus.DIKEMAS,
                            paymentStatus = "Lunas (Dana Diamankan di Escrow)",
                            timeline = listOf(
                                OrderTimelineStep("Pesanan Dibuat", "Pesanan dibuat", order.orderDate, isCompleted = true, isCurrent = false),
                                OrderTimelineStep("Pembayaran Berhasil", "Dana Rp${String.format("%,d", order.totalAmount).replace(',', '.')} diamankan di Escrow ReUse", "Baru saja", isCompleted = true, isCurrent = false),
                                OrderTimelineStep("Sedang Dikemas Penjual", "Penjual telah menerima konfirmasi dan sedang menyiapkan paket", "Baru saja", isCompleted = true, isCurrent = true),
                                OrderTimelineStep("Dalam Pengiriman", "Kurir membawa pesanan", "-", isCompleted = false, isCurrent = false),
                                OrderTimelineStep("Pesanan Selesai", "Konfirmasi penerimaan barang", "-", isCompleted = false, isCurrent = false)
                            )
                        )
                    } else order
                }
                val updatedSelected = if (current.selectedOrder?.id == orderId) {
                    updatedOrders.find { it.id == orderId }
                } else current.selectedOrder

                current.copy(
                    orders = updatedOrders,
                    selectedOrder = updatedSelected,
                    userPoints = current.userPoints + 50,
                    isOrdersLoading = false,
                    toastMessage = "Pembayaran berhasil! Pesanan #${orderId} kini sedang dikemas penjual."
                )
            }
        }
    }

    fun cancelOrder(orderId: String) {
        _uiState.update { current ->
            val updatedOrders = current.orders.map { order ->
                if (order.id == orderId) {
                    order.copy(
                        status = OrderStatus.DIBATALKAN,
                        paymentStatus = "Dibatalkan",
                        timeline = order.timeline + OrderTimelineStep("Pesanan Dibatalkan", "Pesanan dibatalkan oleh pembeli", "Baru saja", isCompleted = true, isCurrent = true)
                    )
                } else order
            }
            val updatedSelected = if (current.selectedOrder?.id == orderId) {
                updatedOrders.find { it.id == orderId }
            } else current.selectedOrder

            current.copy(
                orders = updatedOrders,
                selectedOrder = updatedSelected,
                toastMessage = "Pesanan #${orderId} berhasil dibatalkan."
            )
        }
    }

    fun confirmOrderReceived(orderId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isOrdersLoading = true) }
            delay(600)
            _uiState.update { current ->
                val updatedOrders = current.orders.map { order ->
                    if (order.id == orderId) {
                        order.copy(
                            status = OrderStatus.SELESAI,
                            paymentStatus = "Lunas & Dana Diteruskan ke Penjual",
                            timeline = order.timeline.map { it.copy(isCompleted = true, isCurrent = false) } +
                                OrderTimelineStep("Pesanan Selesai", "Barang diterima pembeli & dana Escrow diteruskan ke penjual", "Hari ini", isCompleted = true, isCurrent = true)
                        )
                    } else order
                }
                val updatedSelected = if (current.selectedOrder?.id == orderId) {
                    updatedOrders.find { it.id == orderId }
                } else current.selectedOrder

                current.copy(
                    orders = updatedOrders,
                    selectedOrder = updatedSelected,
                    userPoints = current.userPoints + 100, // completion bonus
                    co2SavedKg = current.co2SavedKg + 10,
                    isOrdersLoading = false,
                    toastMessage = "Pesanan #${orderId} selesai! +100 ReUse Points ditambahkan 🎉"
                )
            }
        }
    }

    fun submitOrderReview(orderId: String, rating: Int, comment: String) {
        _uiState.update { current ->
            val updatedOrders = current.orders.map { order ->
                if (order.id == orderId) {
                    order.copy(
                        reviewRating = rating,
                        reviewComment = comment
                    )
                } else order
            }
            val updatedSelected = if (current.selectedOrder?.id == orderId) {
                updatedOrders.find { it.id == orderId }
            } else current.selectedOrder

            current.copy(
                orders = updatedOrders,
                selectedOrder = updatedSelected,
                userPoints = current.userPoints + 10, // review bonus
                toastMessage = "Terima kasih atas ulasanmu! +10 Poin ditambahkan ⭐"
            )
        }
    }

    fun retryLoadOrders() {
        viewModelScope.launch {
            _uiState.update { it.copy(isOrdersLoading = true, ordersError = null) }
            delay(600)
            _uiState.update { it.copy(isOrdersLoading = false) }
        }
    }

    fun completeCheckout() {
        _uiState.update { current ->
            val cartItems = current.cart
            val subtotal = cartItems.fold(0L) { acc, item -> acc + (item.product.price * item.quantity) }
            val discount = current.appliedVoucher?.discountAmount ?: 0L
            val shipping = if (current.appliedVoucher?.title?.contains("Ongkir", true) == true) 0L else 15000L
            val total = (subtotal - discount + shipping + 1000L).coerceAtLeast(0L)

            val orderNumber = "RU-${1025 + current.orders.size}"
            val primarySeller = cartItems.firstOrNull()?.product?.sellerName ?: "ReUse Official Store"
            val primarySellerRating = cartItems.firstOrNull()?.product?.sellerRating ?: 4.8f
            val primarySellerLocation = cartItems.firstOrNull()?.product?.location ?: "Jakarta Selatan"

            val newOrder = Order(
                id = orderNumber,
                status = OrderStatus.DIKEMAS,
                orderDate = "Hari ini, Baru saja",
                items = cartItems.map { OrderItem(product = it.product, quantity = it.quantity, price = it.product.price) },
                sellerName = primarySeller,
                sellerRating = primarySellerRating,
                sellerLocation = primarySellerLocation,
                subtotal = subtotal,
                shippingFee = shipping,
                escrowFee = 1000L,
                voucherDiscount = discount,
                totalAmount = total,
                paymentMethod = "BCA Virtual Account (ReUse Escrow)",
                paymentStatus = "Lunas (Dana Diamankan di Escrow)",
                shippingProvider = "JNE Regular (Asuransi ReUse)",
                trackingNumber = "JP-PENDING-PICKUP",
                estimatedDelivery = "2 - 3 Hari Kerja",
                recipientName = current.currentUserName,
                recipientPhone = "+62 812-3456-7890",
                deliveryAddress = "Jl. Senopati No. 42, Kebayoran Baru, Jakarta Selatan, 12190",
                timeline = listOf(
                    OrderTimelineStep("Pesanan Dibuat", "Pesanan dibuat dari keranjang", "Baru saja", isCompleted = true, isCurrent = false),
                    OrderTimelineStep("Pembayaran Berhasil", "Dana diamankan dalam sistem Escrow ReUse", "Baru saja", isCompleted = true, isCurrent = false),
                    OrderTimelineStep("Sedang Dikemas Penjual", "Penjual sedang menyiapkan barang", "Baru saja", isCompleted = true, isCurrent = true),
                    OrderTimelineStep("Dalam Pengiriman", "Kurir ekspedisi mengambil paket", "-", isCompleted = false, isCurrent = false),
                    OrderTimelineStep("Pesanan Selesai", "Barang diterima pembeli", "-", isCompleted = false, isCurrent = false)
                )
            )

            val newStack = if (current.currentScreen != AppScreen.MY_ORDERS) {
                (current.backStack + current.currentScreen).takeLast(15)
            } else current.backStack

            current.copy(
                cart = emptyList(),
                appliedVoucher = null,
                orders = listOf(newOrder) + current.orders,
                selectedOrderStatus = OrderStatus.DIKEMAS,
                selectedOrder = newOrder,
                userPoints = current.userPoints + 50, // earn points from transaction
                previousScreen = current.currentScreen,
                backStack = newStack,
                currentScreen = AppScreen.MY_ORDERS,
                toastMessage = "Pesanan #$orderNumber berhasil dibuat! Dana diamankan dalam sistem Escrow ReUse."
            )
        }
    }
}
