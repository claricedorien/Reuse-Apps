package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CategoryRegistry
import com.example.model.ListingStatus
import com.example.model.Product
import com.example.ui.components.ProductCard
import com.example.ui.theme.*
import com.example.viewmodel.AppScreen
import com.example.viewmodel.ReUseViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class ExploreSortOption(val label: String) {
    RELEVANCE("Paling Relevan"),
    PRICE_LOW("Harga Terendah"),
    PRICE_HIGH("Harga Tertinggi"),
    CONDITION_HIGH("Kondisi Fisik Terbaik"),
    NEWEST("Terbaru")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExploreScreen(
    viewModel: ReUseViewModel,
    modifier: Modifier = Modifier
) {
    val uiState = viewModel.uiState.collectAsState().value
    val coroutineScope = rememberCoroutineScope()

    val categories = remember { CategoryRegistry.categories }

    var selectedMinCondition by remember { mutableIntStateOf(0) }
    var selectedSubcategory by remember { mutableStateOf("Semua") }
    var selectedSortOption by remember { mutableStateOf(ExploreSortOption.RELEVANCE) }
    var isTradeOnly by remember { mutableStateOf(false) }
    var isAiVerifiedOnly by remember { mutableStateOf(false) }
    var showFilterSheet by remember { mutableStateOf(false) }

    // Pagination State
    val pageSize = 8
    var visibleItemCount by remember { mutableIntStateOf(pageSize) }
    var isLoadingMore by remember { mutableStateOf(false) }

    // When filters change, reset pagination cursor
    LaunchedEffect(
        uiState.selectedCategory,
        selectedSubcategory,
        uiState.searchQuery,
        selectedMinCondition,
        selectedSortOption,
        isTradeOnly,
        isAiVerifiedOnly
    ) {
        visibleItemCount = pageSize
    }

    // Active Category object
    val activeCategoryObj = remember(uiState.selectedCategory) {
        categories.find { it.name.equals(uiState.selectedCategory, ignoreCase = true) }
            ?: categories.first()
    }

    // Dynamic Filtered Products
    val eligibleActiveProducts = remember(
        uiState.allProducts,
        uiState.selectedCategory,
        selectedSubcategory,
        uiState.searchQuery,
        selectedMinCondition,
        selectedSortOption,
        isTradeOnly,
        isAiVerifiedOnly
    ) {
        uiState.allProducts.filter { product ->
            // Availability Rule: Only active eligible listings
            val isActive = product.listingStatus == ListingStatus.ACTIVE

            // Category Matching
            val matchesCategory = CategoryRegistry.matchesCategory(product.category, uiState.selectedCategory)

            // Subcategory Matching
            val matchesSubcategory = if (selectedSubcategory == "Semua" || selectedSubcategory.isBlank()) {
                true
            } else {
                product.subcategory?.equals(selectedSubcategory, ignoreCase = true) == true ||
                product.category.contains(selectedSubcategory, ignoreCase = true) ||
                product.name.contains(selectedSubcategory, ignoreCase = true)
            }

            // Search Query
            val query = uiState.searchQuery.trim().lowercase()
            val matchesSearch = if (query.isBlank()) {
                true
            } else {
                product.name.lowercase().contains(query) ||
                product.category.lowercase().contains(query) ||
                product.subcategory?.lowercase()?.contains(query) == true ||
                product.brand?.lowercase()?.contains(query) == true ||
                product.model?.lowercase()?.contains(query) == true ||
                product.description.lowercase().contains(query)
            }

            // Condition Score
            val matchesCondition = product.conditionScore >= selectedMinCondition

            // Trade Availability
            val matchesTrade = !isTradeOnly || product.isTradeAvailable

            // AI Verification
            val matchesAi = !isAiVerifiedOnly || product.isAiVerified

            isActive && matchesCategory && matchesSubcategory && matchesSearch && matchesCondition && matchesTrade && matchesAi
        }.let { list ->
            when (selectedSortOption) {
                ExploreSortOption.RELEVANCE -> list
                ExploreSortOption.PRICE_LOW -> list.sortedBy { it.price }
                ExploreSortOption.PRICE_HIGH -> list.sortedByDescending { it.price }
                ExploreSortOption.CONDITION_HIGH -> list.sortedByDescending { it.conditionScore }
                ExploreSortOption.NEWEST -> list.sortedByDescending { it.createdAt }
            }
        }
    }

    val pagedProducts = remember(eligibleActiveProducts, visibleItemCount) {
        eligibleActiveProducts.take(visibleItemCount)
    }

    val hasMoreProducts = visibleItemCount < eligibleActiveProducts.size

    fun loadMoreProducts() {
        if (!isLoadingMore && hasMoreProducts) {
            isLoadingMore = true
            coroutineScope.launch {
                delay(400) // realistic smooth cursor paging delay
                visibleItemCount = (visibleItemCount + pageSize).coerceAtMost(eligibleActiveProducts.size)
                isLoadingMore = false
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ReUseBackground)
            .statusBarsPadding()
    ) {
        // Search & Navigation Top Bar
        Surface(
            color = ReUseSurface,
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { viewModel.navigateBack() },
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("btn_back_explore")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali",
                            tint = ReUseTextPrimary
                        )
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    OutlinedTextField(
                        value = uiState.searchQuery,
                        onValueChange = { viewModel.setSearchQuery(it) },
                        placeholder = { Text("Cari brand, model, barang...", fontSize = 14.sp) },
                        leadingIcon = {
                            Icon(imageVector = Icons.Default.Search, contentDescription = null, tint = ReUseTextMuted)
                        },
                        trailingIcon = {
                            if (uiState.searchQuery.isNotEmpty()) {
                                IconButton(onClick = { viewModel.setSearchQuery("") }) {
                                    Icon(imageVector = Icons.Default.Clear, contentDescription = "Hapus", tint = ReUseTextMuted)
                                }
                            }
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color(0xFFF8FAFC),
                            unfocusedContainerColor = Color(0xFFF8FAFC),
                            focusedBorderColor = ReUsePrimary,
                            unfocusedBorderColor = ReUseCardBorder
                        ),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("explore_search_input")
                    )

                    Spacer(modifier = Modifier.width(4.dp))

                    IconButton(
                        onClick = { showFilterSheet = true },
                        modifier = Modifier.testTag("btn_filter_explore")
                    ) {
                        BadgedBox(
                            badge = {
                                val activeFilterCount = (if (selectedMinCondition > 0) 1 else 0) +
                                        (if (isTradeOnly) 1 else 0) +
                                        (if (isAiVerifiedOnly) 1 else 0) +
                                        (if (selectedSortOption != ExploreSortOption.RELEVANCE) 1 else 0)
                                if (activeFilterCount > 0) {
                                    Badge(containerColor = ReUsePrimary) {
                                        Text("$activeFilterCount", fontSize = 9.sp)
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.FilterList,
                                contentDescription = "Filter",
                                tint = ReUseTextPrimary
                            )
                        }
                    }

                    IconButton(
                        onClick = { viewModel.navigateTo(AppScreen.CART) },
                        modifier = Modifier.testTag("btn_cart_explore")
                    ) {
                        val cartCount = uiState.cart.fold(0) { acc, item -> acc + item.quantity }
                        BadgedBox(
                            badge = {
                                if (cartCount > 0) {
                                    Badge(
                                        containerColor = ReUseGreen,
                                        modifier = Modifier.offset(x = (-2).dp, y = 2.dp)
                                    ) {
                                        Text("$cartCount", fontSize = 9.sp)
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ShoppingCart,
                                contentDescription = "Keranjang",
                                tint = ReUseTextPrimary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Horizontally Scrollable Categories Bar
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(horizontal = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(categories) { cat ->
                        val isSelected = uiState.selectedCategory.equals(cat.name, ignoreCase = true)
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                viewModel.selectCategory(cat.name)
                                selectedSubcategory = "Semua"
                            },
                            label = {
                                Text(
                                    text = "${cat.iconEmoji} ${cat.shortName}",
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ReUsePrimary,
                                selectedLabelColor = Color.White,
                                containerColor = Color(0xFFF1F5F9),
                                labelColor = ReUseTextSecondary
                            )
                        )
                    }
                }

                // Subcategory Filter Chips (when active category has subcategories)
                if (activeCategoryObj.subcategories.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(activeCategoryObj.subcategories) { subcat ->
                            val isSubSelected = selectedSubcategory == subcat
                            FilterChip(
                                selected = isSubSelected,
                                onClick = { selectedSubcategory = subcat },
                                label = {
                                    Text(
                                        text = subcat,
                                        fontSize = 11.sp,
                                        maxLines = 1
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Color(0xFFEFF6FF),
                                    selectedLabelColor = Color(0xFF1D4ED8),
                                    containerColor = Color(0xFFFAFAFA),
                                    labelColor = ReUseTextMuted
                                )
                            )
                        }
                    }
                }

                // AI Condition and Quick Toggles Bar
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    item {
                        Text(
                            text = "Filter Cepat:",
                            fontSize = 11.sp,
                            color = ReUseTextMuted,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    item {
                        FilterChip(
                            selected = selectedMinCondition == 90,
                            onClick = { selectedMinCondition = if (selectedMinCondition == 90) 0 else 90 },
                            label = { Text("90+ Excellent", fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(0xFFE8F5E9),
                                selectedLabelColor = Color(0xFF1B5E20)
                            )
                        )
                    }

                    item {
                        FilterChip(
                            selected = selectedMinCondition == 80,
                            onClick = { selectedMinCondition = if (selectedMinCondition == 80) 0 else 80 },
                            label = { Text("80+ Very Good", fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(0xFFE0F2FE),
                                selectedLabelColor = Color(0xFF0369A1)
                            )
                        )
                    }

                    item {
                        FilterChip(
                            selected = isTradeOnly,
                            onClick = { isTradeOnly = !isTradeOnly },
                            label = { Text("Bisa Tukar Tambah", fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(0xFFF3E8FF),
                                selectedLabelColor = Color(0xFF6D28D9)
                            )
                        )
                    }

                    item {
                        FilterChip(
                            selected = isAiVerifiedOnly,
                            onClick = { isAiVerifiedOnly = !isAiVerifiedOnly },
                            label = { Text("AI Verified Saja", fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(0xFFDCFCE7),
                                selectedLabelColor = Color(0xFF15803D)
                            )
                        )
                    }
                }
            }
        }

        // Total result indicator
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Menampilkan ${pagedProducts.size} dari ${eligibleActiveProducts.size} barang",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = ReUseTextSecondary
            )

            Text(
                text = selectedSortOption.label,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = ReUsePrimary,
                modifier = Modifier.clickable { showFilterSheet = true }
            )
        }

        // Product Grid with Pagination
        if (eligibleActiveProducts.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🔍", fontSize = 48.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Barang tidak ditemukan",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = ReUseTextPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Coba ubah kata kunci pencarian atau sesuaikan filter kategori.",
                        fontSize = 13.sp,
                        color = ReUseTextSecondary
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            viewModel.selectCategory("Semua")
                            selectedSubcategory = "Semua"
                            viewModel.setSearchQuery("")
                            selectedMinCondition = 0
                            isTradeOnly = false
                            isAiVerifiedOnly = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ReUsePrimary),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Reset Semua Filter", fontSize = 13.sp)
                    }
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 85.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(pagedProducts, key = { it.id }) { product ->
                    ProductCard(
                        product = product,
                        onClick = { viewModel.openProductDetail(product) },
                        onFavoriteClick = { viewModel.toggleFavorite(product.id) }
                    )
                }

                // Pagination Load More Card / Trigger
                if (hasMoreProducts) {
                    item(span = { GridItemSpan(2) }) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isLoadingMore) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    CircularProgressIndicator(
                                        color = ReUsePrimary,
                                        modifier = Modifier.size(20.dp),
                                        strokeWidth = 2.dp
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Memuat barang lainnya...", fontSize = 12.sp, color = ReUseTextSecondary)
                                }
                            } else {
                                OutlinedButton(
                                    onClick = { loadMoreProducts() },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ReUsePrimary),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, ReUsePrimary),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(44.dp)
                                        .testTag("btn_load_more_explore")
                                ) {
                                    Text(
                                        text = "Muat Lebih Banyak (${eligibleActiveProducts.size - visibleItemCount} tersisa)",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Modal Bottom Sheet for Sorting & Advanced Filters
    if (showFilterSheet) {
        ModalBottomSheet(
            onDismissRequest = { showFilterSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Text(
                    text = "Filter & Urutkan Katalog",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = ReUseTextPrimary
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Urutkan Berdasarkan:",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ReUseTextSecondary
                )
                Spacer(modifier = Modifier.height(8.dp))

                ExploreSortOption.values().forEach { option ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedSortOption = option }
                            .padding(vertical = 6.dp)
                    ) {
                        RadioButton(
                            selected = selectedSortOption == option,
                            onClick = { selectedSortOption = option }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = option.label,
                            fontSize = 14.sp,
                            color = ReUseTextPrimary,
                            fontWeight = if (selectedSortOption == option) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = { showFilterSheet = false },
                    colors = ButtonDefaults.buttonColors(containerColor = ReUsePrimary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("Terapkan", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
