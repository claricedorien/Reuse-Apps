package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.model.TreeTrackingStatus
import com.example.model.VerificationStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface TreeTrackerDao {

    // --- Config ---
    @Query("SELECT * FROM tree_config WHERE config_key = 'default' LIMIT 1")
    fun observeConfig(): Flow<TreeConfigEntity?>

    @Query("SELECT * FROM tree_config WHERE config_key = 'default' LIMIT 1")
    suspend fun getConfig(): TreeConfigEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertConfig(config: TreeConfigEntity)

    // --- Campaigns ---
    @Query("SELECT * FROM planting_campaigns ORDER BY is_demo ASC, campaign_name ASC")
    fun observeCampaigns(): Flow<List<PlantingCampaignEntity>>

    @Query("SELECT * FROM planting_campaigns WHERE id = :campaignId LIMIT 1")
    suspend fun getCampaignById(campaignId: String): PlantingCampaignEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCampaignsIgnore(campaigns: List<PlantingCampaignEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCampaign(campaign: PlantingCampaignEntity)

    // --- Wallet & Ledger ---
    @Query("SELECT * FROM user_points_wallet WHERE user_id = :userId LIMIT 1")
    fun observeWallet(userId: String): Flow<UserPointsWalletEntity?>

    @Query("SELECT * FROM user_points_wallet WHERE user_id = :userId LIMIT 1")
    suspend fun getWallet(userId: String): UserPointsWalletEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertWalletIfAbsent(wallet: UserPointsWalletEntity)

    @Update
    suspend fun updateWallet(wallet: UserPointsWalletEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertLedgerEntry(entry: PointsLedgerEntity)

    @Query("SELECT * FROM points_ledger WHERE user_id = :userId ORDER BY created_at DESC")
    fun observeLedger(userId: String): Flow<List<PointsLedgerEntity>>

    // --- User-Scoped Redemptions (Row-level isolation by user_id) ---
    @Query("SELECT * FROM tree_redemptions WHERE user_id = :userId AND is_demo = 0 ORDER BY created_at DESC")
    fun observeRealRedemptionsForUser(userId: String): Flow<List<TreeRedemptionEntity>>

    @Query("SELECT * FROM tree_redemptions WHERE is_demo = 1 ORDER BY created_at DESC")
    fun observeDemoRedemptions(): Flow<List<TreeRedemptionEntity>>

    @Query("SELECT * FROM tree_redemptions ORDER BY is_demo ASC, created_at DESC")
    fun observeAllRedemptionsForAdmin(): Flow<List<TreeRedemptionEntity>>

    @Query("SELECT * FROM tree_redemptions WHERE id = :redemptionId LIMIT 1")
    suspend fun getRedemptionById(redemptionId: String): TreeRedemptionEntity?

    @Query("SELECT * FROM tree_redemptions WHERE idempotency_key = :key LIMIT 1")
    suspend fun getRedemptionByIdempotencyKey(key: String): TreeRedemptionEntity?

    @Query("SELECT COUNT(*) FROM tree_redemptions WHERE is_demo = 0")
    suspend fun countRealRedemptions(): Int

    @Query("SELECT COUNT(*) FROM tree_redemptions WHERE is_demo = 1")
    suspend fun countDemoRedemptions(): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertRedemption(redemption: TreeRedemptionEntity)

    @Update
    suspend fun updateRedemption(redemption: TreeRedemptionEntity)

    // --- Planting Records ---
    @Query("SELECT * FROM planting_records")
    fun observeAllPlantingRecords(): Flow<List<PlantingRecordEntity>>

    @Query("SELECT * FROM planting_records WHERE tree_redemption_id = :redemptionId LIMIT 1")
    suspend fun getPlantingRecordByRedemptionId(redemptionId: String): PlantingRecordEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPlantingRecord(record: PlantingRecordEntity)

    // --- Tree Updates ---
    @Query("SELECT * FROM tree_updates ORDER BY created_at DESC")
    fun observeAllTreeUpdates(): Flow<List<TreeUpdateEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTreeUpdate(update: TreeUpdateEntity)

    // --- Audit Logs ---
    @Query("SELECT * FROM tree_audit_logs ORDER BY created_at DESC")
    fun observeAllAuditLogs(): Flow<List<TreeAuditLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAuditLog(log: TreeAuditLogEntity)

    /**
     * Atomic, idempotent points deduction and tree redemption creation.
     * Prevents negative balances, duplicate claims, and partial writes.
     */
    @Transaction
    suspend fun redeemPointsAtomically(
        userId: String,
        requiredPoints: Int,
        redemptionId: String,
        treeId: String,
        idempotencyKey: String,
        redemptionDate: String,
        plantingRecordId: String,
        ledgerId: String,
        auditId: String,
        nowMillis: Long
    ): AtomicRedeemOutcome {
        if (requiredPoints <= 0) {
            return AtomicRedeemOutcome.Error("Konfigurasi poin pohon tidak valid.")
        }

        // Prevent duplicate submission / replay via idempotency key
        val existing = getRedemptionByIdempotencyKey(idempotencyKey)
        if (existing != null) {
            return AtomicRedeemOutcome.Duplicate(existing.treeId)
        }

        val wallet = getWallet(userId)
            ?: return AtomicRedeemOutcome.Error("Dompet ReUse Points pengguna tidak ditemukan.")

        if (wallet.availablePoints < requiredPoints) {
            return AtomicRedeemOutcome.Insufficient(
                available = wallet.availablePoints,
                required = requiredPoints
            )
        }

        val newBalance = wallet.availablePoints - requiredPoints
        if (newBalance < 0) {
            return AtomicRedeemOutcome.Insufficient(
                available = wallet.availablePoints,
                required = requiredPoints
            )
        }

        // 1. Deduct points atomically
        updateWallet(
            wallet.copy(
                availablePoints = newBalance,
                updatedAt = nowMillis
            )
        )

        // 2. Write immutable points ledger entry
        insertLedgerEntry(
            PointsLedgerEntity(
                id = ledgerId,
                userId = userId,
                delta = -requiredPoints,
                balanceAfter = newBalance,
                reason = "Redeem Plant a Tree ($treeId)",
                referenceId = redemptionId,
                idempotencyKey = idempotencyKey,
                timestamp = redemptionDate,
                createdAt = nowMillis
            )
        )

        // 3. Create Tree Redemption record (starts as POINTS_REDEEMED, never auto-planted)
        val redemption = TreeRedemptionEntity(
            id = redemptionId,
            userId = userId,
            pointsSpent = requiredPoints,
            redemptionDate = redemptionDate,
            status = TreeTrackingStatus.POINTS_REDEEMED.name,
            campaignId = null,
            treeId = treeId,
            idempotencyKey = idempotencyKey,
            isDemo = false,
            createdAt = nowMillis,
            updatedAt = nowMillis
        )
        insertRedemption(redemption)

        // 4. Create initial pending Planting Record (no fake location or evidence)
        upsertPlantingRecord(
            PlantingRecordEntity(
                id = plantingRecordId,
                treeRedemptionId = redemptionId,
                species = null,
                plantingDate = null,
                plantingRegion = null,
                latitude = null,
                longitude = null,
                partnerId = null,
                partnerName = null,
                verificationStatus = VerificationStatus.PENDING.name,
                verifiedBy = null,
                verifiedAt = null,
                isDemo = false
            )
        )

        // 5. Write audit trail
        insertAuditLog(
            TreeAuditLogEntity(
                id = auditId,
                treeRedemptionId = redemptionId,
                actorId = userId,
                actorRole = "USER",
                action = "POINTS_REDEEMED",
                previousStatus = null,
                newStatus = TreeTrackingStatus.POINTS_REDEEMED.name,
                details = "Redeemed $requiredPoints ReUse Points for tree tracking ID $treeId. Planting pending partner assignment.",
                timestamp = redemptionDate,
                isDemo = false,
                createdAt = nowMillis
            )
        )

        return AtomicRedeemOutcome.Success(
            redemption = redemption,
            newBalance = newBalance
        )
    }
}

sealed class AtomicRedeemOutcome {
    data class Success(val redemption: TreeRedemptionEntity, val newBalance: Int) : AtomicRedeemOutcome()
    data class Insufficient(val available: Int, val required: Int) : AtomicRedeemOutcome()
    data class Duplicate(val existingTreeId: String) : AtomicRedeemOutcome()
    data class Error(val message: String) : AtomicRedeemOutcome()
}
