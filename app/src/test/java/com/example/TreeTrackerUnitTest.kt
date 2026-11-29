package com.example

import com.example.data.TreeTrackerRepository
import com.example.data.local.*
import com.example.model.*
import com.example.viewmodel.AppScreen
import com.example.viewmodel.ReUseViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

/**
 * Pure JVM unit tests verifying TreeTrackerRepository, atomic/idempotent point deduction,
 * role-gating, user isolation, demo mode isolation, and ReUseViewModel state/stats.
 */
class TreeTrackerUnitTest {

    private lateinit var fakeDao: FakeTreeTrackerDao
    private lateinit var repository: TreeTrackerRepository

    @Before
    fun setUp() {
        fakeDao = FakeTreeTrackerDao()
        repository = TreeTrackerRepository(fakeDao)
    }

    @Test
    fun defaultConfig_is500_andOnlyAuthorizedAdminCanUpdate() = runBlocking {
        repository.initializeDefaultsIfNeeded(userId = "user_a", initialPoints = 1200)
        assertEquals(500, repository.observePointsPerTree().first())

        val unauthorized = repository.updatePointsPerTreeConfig(
            newPoints = 250,
            actorId = "user_a",
            isAuthorizedAdmin = false
        )
        assertTrue(unauthorized.isFailure)
        assertTrue(unauthorized.exceptionOrNull() is SecurityException)
        assertEquals(500, repository.observePointsPerTree().first())

        val authorized = repository.updatePointsPerTreeConfig(
            newPoints = 750,
            actorId = "admin_01",
            isAuthorizedAdmin = true
        )
        assertTrue(authorized.isSuccess)
        assertEquals(750, repository.observePointsPerTree().first())
    }

    @Test
    fun atomicRedemption_deductsOnce_startsPending_andBlocksDuplicateIdempotencyKey() = runBlocking {
        repository.initializeDefaultsIfNeeded(userId = "user_andika", initialPoints = 1000)

        val firstResult = repository.redeemPointsForTree(
            userId = "user_andika",
            idempotencyKey = "idem_key_001"
        )
        assertTrue(firstResult is RedeemTreeResult.Success)
        val success = firstResult as RedeemTreeResult.Success

        assertEquals("REUSE-TREE-0001", success.contribution.redemption.treeId)
        assertEquals(500, success.newBalance)
        assertEquals(TreeTrackingStatus.POINTS_REDEEMED, success.contribution.redemption.status)
        assertEquals(VerificationStatus.PENDING, success.contribution.plantingRecord?.verificationStatus)
        assertNull(success.contribution.plantingRecord?.plantingRegion)
        assertNull(success.contribution.plantingRecord?.species)
        assertFalse(success.contribution.hasVerifiedEvidence)
        assertFalse(success.contribution.hasVerifiedLocation)

        // Duplicate submission with same idempotency key must not deduct again
        val duplicateResult = repository.redeemPointsForTree(
            userId = "user_andika",
            idempotencyKey = "idem_key_001"
        )
        assertTrue(duplicateResult is RedeemTreeResult.DuplicateRequest)
        assertEquals(500, repository.observeWalletPoints("user_andika").first())
        assertEquals(1, repository.observeRealContributionsForUser("user_andika").first().size)
        assertEquals(1, repository.observePointsLedger("user_andika").first().size)
    }

    @Test
    fun insufficientPoints_preventsRedemption_andNeverAllowsNegativeBalance() = runBlocking {
        repository.initializeDefaultsIfNeeded(userId = "user_low", initialPoints = 300)

        val result = repository.redeemPointsForTree(
            userId = "user_low",
            idempotencyKey = "idem_low_001"
        )
        assertTrue(result is RedeemTreeResult.InsufficientPoints)
        val insufficient = result as RedeemTreeResult.InsufficientPoints
        assertEquals(300, insufficient.available)
        assertEquals(500, insufficient.required)

        assertEquals(300, repository.observeWalletPoints("user_low").first())
        assertTrue(repository.observeRealContributionsForUser("user_low").first().isEmpty())
    }

    @Test
    fun userIsolationAndRoleGating_enforceOwnershipAndAdminOnlyVerification() = runBlocking {
        repository.initializeDefaultsIfNeeded(userId = "user_1", initialPoints = 1000)
        repository.initializeDefaultsIfNeeded(userId = "user_2", initialPoints = 1000)

        val r1 = repository.redeemPointsForTree("user_1", "idem_u1") as RedeemTreeResult.Success
        val redemptionId = r1.contribution.redemption.id

        // User 2 cannot see User 1's real contributions
        assertEquals(1, repository.observeRealContributionsForUser("user_1").first().size)
        assertEquals(0, repository.observeRealContributionsForUser("user_2").first().size)

        // Regular user cannot mark own tree planted or verified
        val nonAdminPlant = repository.adminRecordPlantingAndEvidence(
            redemptionId = redemptionId,
            species = "Mangrove",
            plantingDate = "29 Nov 2026",
            plantingRegion = "Jakarta Utara",
            partnerName = "Self",
            latitude = null,
            longitude = null,
            observationNotes = "Attempt",
            imageUriString = null,
            demoDrawableName = null,
            actorId = "user_1",
            isAuthorizedAdmin = false
        )
        assertTrue(nonAdminPlant.isFailure)
        assertTrue(nonAdminPlant.exceptionOrNull() is SecurityException)

        val nonAdminVerify = repository.adminVerifyPlanting(
            redemptionId = redemptionId,
            actorId = "user_1",
            verificationNotes = "Self verify",
            isAuthorizedAdmin = false
        )
        assertTrue(nonAdminVerify.isFailure)
        assertTrue(nonAdminVerify.exceptionOrNull() is SecurityException)

        // Admin schedules, records planting, verifies, and publishes growth update
        val scheduled = repository.adminAssignCampaignAndSchedule(
            redemptionId = redemptionId,
            campaignId = "camp_demo_mangrove",
            actorId = "admin_partner",
            isAuthorizedAdmin = true
        )
        assertTrue(scheduled.isSuccess)
        assertEquals(TreeTrackingStatus.PLANTING_SCHEDULED, scheduled.getOrNull())

        val planted = repository.adminRecordPlantingAndEvidence(
            redemptionId = redemptionId,
            species = "Rhizophora mucronata",
            plantingDate = "29 Nov 2026",
            plantingRegion = "Muara Angke, Jakarta",
            partnerName = "Nusantara Green",
            latitude = -6.105,
            longitude = 106.774,
            observationNotes = "Planted with bamboo guard",
            imageUriString = null,
            demoDrawableName = null,
            actorId = "admin_partner",
            isAuthorizedAdmin = true
        )
        assertTrue(planted.isSuccess)
        assertEquals(TreeTrackingStatus.TREE_PLANTED, planted.getOrNull())

        val verified = repository.adminVerifyPlanting(
            redemptionId = redemptionId,
            actorId = "admin_verifier",
            verificationNotes = "Field photo checked",
            isAuthorizedAdmin = true
        )
        assertTrue(verified.isSuccess)
        assertEquals(TreeTrackingStatus.PLANTING_VERIFIED, verified.getOrNull())

        val growth = repository.adminPublishGrowthUpdate(
            redemptionId = redemptionId,
            notes = "Healthy leaves sprouted",
            growthStageLabel = "Seedling",
            imageUriString = null,
            demoDrawableName = null,
            actorId = "admin_partner",
            isAuthorizedAdmin = true
        )
        assertTrue(growth.isSuccess)
        assertEquals(TreeTrackingStatus.GROWTH_UPDATE_AVAILABLE, growth.getOrNull())

        val finalContribution = repository.observeRealContributionsForUser("user_1").first().first()
        assertEquals(TreeTrackingStatus.GROWTH_UPDATE_AVAILABLE, finalContribution.redemption.status)
        assertEquals(VerificationStatus.VERIFIED, finalContribution.plantingRecord?.verificationStatus)
        assertNotNull(finalContribution.plantingRecord?.latitude)
        assertEquals(2, finalContribution.updates.size)
        assertEquals(5, finalContribution.auditLogs.size)
    }

    @Test
    fun demoMode_remainsIsolatedFromRealWalletAndRealContributions() = runBlocking {
        repository.initializeDefaultsIfNeeded(userId = "user_real", initialPoints = 1000)

        val demo = repository.createDemoRedemption()
        assertTrue(demo.redemption.isDemo)

        repository.advanceDemoContributionStep(demo.redemption.id)
        repository.advanceDemoContributionStep(demo.redemption.id)

        // Real wallet & real contributions remain completely untouched
        assertEquals(1000, repository.observeWalletPoints("user_real").first())
        assertTrue(repository.observeRealContributionsForUser("user_real").first().isEmpty())

        val demoList = repository.observeDemoContributions().first()
        val updatedDemo = demoList.first { it.redemption.id == demo.redemption.id }
        assertEquals(TreeTrackingStatus.TREE_PLANTED, updatedDemo.redemption.status)
        assertTrue(updatedDemo.redemption.isDemo)
    }

    @Test
    fun viewModel_navigationAndStats_preserveRealMetricsOnly() {
        val vm = ReUseViewModel()
        assertEquals(500, vm.uiState.value.treePointsRequired)
        assertEquals(0, vm.uiState.value.treeTrackerStats.totalContributions)
        assertEquals(0, vm.uiState.value.treeTrackerStats.totalPointsRedeemed)

        vm.openMyGreenImpact(demoMode = false)
        assertEquals(AppScreen.MY_GREEN_IMPACT, vm.uiState.value.currentScreen)
        assertFalse(vm.uiState.value.isTreeDemoMode)

        vm.openTreeAdmin()
        assertEquals(AppScreen.TREE_ADMIN, vm.uiState.value.currentScreen)

        vm.navigateBack()
        assertEquals(AppScreen.MY_GREEN_IMPACT, vm.uiState.value.currentScreen)
    }

    @Test
    fun rewardsCatalog_andRedeemReward_coverAllTabsAndPreventDoubleRedeem() {
        val vm = ReUseViewModel()
        val rewards = vm.uiState.value.rewards

        val vouchers = rewards.filter { it.type == RewardType.VOUCHER }
        val produk = rewards.filter { it.type == RewardType.PRODUK }
        val donasi = rewards.filter { it.type == RewardType.DONASI }

        assertTrue(vouchers.size >= 5)
        assertTrue(produk.size >= 4)
        assertTrue(donasi.size >= 4)
        assertTrue(vouchers.any { it.id == "voucher_shopping_bag" })
        assertTrue(vouchers.any { it.id == "voucher_belanja_15k" })

        val bagVoucher = vouchers.first { it.id == "voucher_shopping_bag" }
        val initialPts = vm.uiState.value.userPoints
        vm.redeemReward(bagVoucher)

        assertEquals(initialPts - bagVoucher.pointsCost, vm.uiState.value.userPoints)
        assertEquals(bagVoucher.id, vm.uiState.value.appliedVoucher?.id)
        assertTrue(vm.uiState.value.rewards.first { it.id == bagVoucher.id }.isRedeemed)

        // Second redemption of the same voucher must not deduct points again
        vm.redeemReward(bagVoucher)
        assertEquals(initialPts - bagVoucher.pointsCost, vm.uiState.value.userPoints)
    }
}

private class FakeTreeTrackerDao : TreeTrackerDao {
    private val configFlow = MutableStateFlow<TreeConfigEntity?>(null)
    private val campaignsFlow = MutableStateFlow<List<PlantingCampaignEntity>>(emptyList())
    private val walletsFlow = MutableStateFlow<Map<String, UserPointsWalletEntity>>(emptyMap())
    private val ledgerFlow = MutableStateFlow<List<PointsLedgerEntity>>(emptyList())
    private val redemptionsFlow = MutableStateFlow<List<TreeRedemptionEntity>>(emptyList())
    private val recordsFlow = MutableStateFlow<List<PlantingRecordEntity>>(emptyList())
    private val updatesFlow = MutableStateFlow<List<TreeUpdateEntity>>(emptyList())
    private val logsFlow = MutableStateFlow<List<TreeAuditLogEntity>>(emptyList())

    override fun observeConfig(): Flow<TreeConfigEntity?> = configFlow
    override suspend fun getConfig(): TreeConfigEntity? = configFlow.value
    override suspend fun upsertConfig(config: TreeConfigEntity) {
        configFlow.value = config
    }

    override fun observeCampaigns(): Flow<List<PlantingCampaignEntity>> = campaignsFlow
    override suspend fun getCampaignById(campaignId: String): PlantingCampaignEntity? =
        campaignsFlow.value.find { it.id == campaignId }

    override suspend fun insertCampaignsIgnore(campaigns: List<PlantingCampaignEntity>) {
        val existingIds = campaignsFlow.value.map { it.id }.toSet()
        campaignsFlow.value = campaignsFlow.value + campaigns.filter { it.id !in existingIds }
    }

    override suspend fun upsertCampaign(campaign: PlantingCampaignEntity) {
        campaignsFlow.value = campaignsFlow.value.filterNot { it.id == campaign.id } + campaign
    }

    override fun observeWallet(userId: String): Flow<UserPointsWalletEntity?> =
        walletsFlow.map { it[userId] }

    override suspend fun getWallet(userId: String): UserPointsWalletEntity? = walletsFlow.value[userId]

    override suspend fun insertWalletIfAbsent(wallet: UserPointsWalletEntity) {
        if (!walletsFlow.value.containsKey(wallet.userId)) {
            walletsFlow.value = walletsFlow.value + (wallet.userId to wallet)
        }
    }

    override suspend fun updateWallet(wallet: UserPointsWalletEntity) {
        walletsFlow.value = walletsFlow.value + (wallet.userId to wallet)
    }

    override suspend fun insertLedgerEntry(entry: PointsLedgerEntity) {
        ledgerFlow.value = listOf(entry) + ledgerFlow.value
    }

    override fun observeLedger(userId: String): Flow<List<PointsLedgerEntity>> =
        ledgerFlow.map { list -> list.filter { it.userId == userId } }

    override fun observeRealRedemptionsForUser(userId: String): Flow<List<TreeRedemptionEntity>> =
        redemptionsFlow.map { list -> list.filter { it.userId == userId && !it.isDemo } }

    override fun observeDemoRedemptions(): Flow<List<TreeRedemptionEntity>> =
        redemptionsFlow.map { list -> list.filter { it.isDemo } }

    override fun observeAllRedemptionsForAdmin(): Flow<List<TreeRedemptionEntity>> = redemptionsFlow

    override suspend fun getRedemptionById(redemptionId: String): TreeRedemptionEntity? =
        redemptionsFlow.value.find { it.id == redemptionId }

    override suspend fun getRedemptionByIdempotencyKey(key: String): TreeRedemptionEntity? =
        redemptionsFlow.value.find { it.idempotencyKey == key }

    override suspend fun countRealRedemptions(): Int = redemptionsFlow.value.count { !it.isDemo }
    override suspend fun countDemoRedemptions(): Int = redemptionsFlow.value.count { it.isDemo }

    override suspend fun insertRedemption(redemption: TreeRedemptionEntity) {
        redemptionsFlow.value = listOf(redemption) + redemptionsFlow.value
    }

    override suspend fun updateRedemption(redemption: TreeRedemptionEntity) {
        redemptionsFlow.value = redemptionsFlow.value.map { if (it.id == redemption.id) redemption else it }
    }

    override fun observeAllPlantingRecords(): Flow<List<PlantingRecordEntity>> = recordsFlow
    override suspend fun getPlantingRecordByRedemptionId(redemptionId: String): PlantingRecordEntity? =
        recordsFlow.value.find { it.treeRedemptionId == redemptionId }

    override suspend fun upsertPlantingRecord(record: PlantingRecordEntity) {
        recordsFlow.value = recordsFlow.value.filterNot { it.id == record.id } + record
    }

    override fun observeAllTreeUpdates(): Flow<List<TreeUpdateEntity>> = updatesFlow
    override suspend fun insertTreeUpdate(update: TreeUpdateEntity) {
        updatesFlow.value = listOf(update) + updatesFlow.value
    }

    override fun observeAllAuditLogs(): Flow<List<TreeAuditLogEntity>> = logsFlow
    override suspend fun insertAuditLog(log: TreeAuditLogEntity) {
        logsFlow.value = listOf(log) + logsFlow.value
    }
}
