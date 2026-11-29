package com.example.data

import com.example.data.local.*
import com.example.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class TreeTrackerRepository(
    private val dao: TreeTrackerDao
) {
    private val redeemMutex = Mutex()

    companion object {
        const val DEFAULT_POINTS_PER_TREE = 500
    }

    fun observePointsPerTree(): Flow<Int> =
        dao.observeConfig().combine(dao.observeCampaigns()) { cfg, _ ->
            cfg?.pointsPerTree ?: DEFAULT_POINTS_PER_TREE
        }

    fun observeWalletPoints(userId: String): Flow<Int?> =
        dao.observeWallet(userId).combine(dao.observeConfig()) { wallet, _ ->
            wallet?.availablePoints
        }

    fun observeCampaigns(): Flow<List<PlantingCampaign>> =
        dao.observeCampaigns().combine(dao.observeConfig()) { list, _ ->
            list.map { it.toModel() }
        }

    fun observeRealContributionsForUser(userId: String): Flow<List<TreeContribution>> {
        return combine(
            dao.observeRealRedemptionsForUser(userId),
            dao.observeAllPlantingRecords(),
            dao.observeCampaigns(),
            dao.observeAllTreeUpdates(),
            dao.observeAllAuditLogs()
        ) { redemptions, records, campaigns, updates, logs ->
            assembleContributions(redemptions, records, campaigns, updates, logs)
        }
    }

    fun observeDemoContributions(): Flow<List<TreeContribution>> {
        return combine(
            dao.observeDemoRedemptions(),
            dao.observeAllPlantingRecords(),
            dao.observeCampaigns(),
            dao.observeAllTreeUpdates(),
            dao.observeAllAuditLogs()
        ) { redemptions, records, campaigns, updates, logs ->
            assembleContributions(redemptions, records, campaigns, updates, logs)
        }
    }

    fun observeAllContributionsForAdmin(isAdminAuthorized: Boolean): Flow<List<TreeContribution>> {
        return combine(
            dao.observeAllRedemptionsForAdmin(),
            dao.observeAllPlantingRecords(),
            dao.observeCampaigns(),
            dao.observeAllTreeUpdates(),
            dao.observeAllAuditLogs()
        ) { redemptions, records, campaigns, updates, logs ->
            if (!isAdminAuthorized) {
                emptyList()
            } else {
                assembleContributions(redemptions, records, campaigns, updates, logs)
            }
        }
    }

    fun observePointsLedger(userId: String): Flow<List<PointsLedgerEntity>> =
        dao.observeLedger(userId)

    suspend fun initializeDefaultsIfNeeded(userId: String, initialPoints: Int) {
        val now = System.currentTimeMillis()
        if (dao.getConfig() == null) {
            dao.upsertConfig(
                TreeConfigEntity(
                    configKey = "default",
                    pointsPerTree = DEFAULT_POINTS_PER_TREE,
                    updatedAt = now,
                    updatedBy = "SYSTEM"
                )
            )
        }

        dao.insertWalletIfAbsent(
            UserPointsWalletEntity(
                userId = userId,
                availablePoints = initialPoints.coerceAtLeast(0),
                updatedAt = now
            )
        )

        // Seed clearly labeled demonstration campaigns (no external partner API connected yet)
        dao.insertCampaignsIgnore(
            listOf(
                PlantingCampaignEntity(
                    id = "camp_demo_mangrove",
                    campaignName = "[DEMO] Coastal Mangrove Restoration",
                    partnerName = "[DEMO] Nusantara Green Initiative",
                    location = "[DEMO] Muara Angke Reserve, Jakarta Utara",
                    speciesFocus = "Rhizophora mucronata (Bakau)",
                    activeStatus = true,
                    isDemo = true
                ),
                PlantingCampaignEntity(
                    id = "camp_demo_highland",
                    campaignName = "[DEMO] Highland Watershed Reforestation",
                    partnerName = "[DEMO] West Java Canopy Collective",
                    location = "[DEMO] Gunung Gede Buffer Zone, Jawa Barat",
                    speciesFocus = "Rasamala & Damar",
                    activeStatus = true,
                    isDemo = true
                )
            )
        )

        // Seed 1 clearly labeled DEMO tracking record for interactive exploration
        if (dao.countDemoRedemptions() == 0) {
            seedDemoShowcaseTree(userId = "demo_showcase")
        }
    }

    suspend fun syncWalletBalance(
        userId: String,
        newBalance: Int,
        reason: String,
        referenceId: String
    ) {
        val now = System.currentTimeMillis()
        val safeBalance = newBalance.coerceAtLeast(0)
        val existing = dao.getWallet(userId)
        if (existing == null) {
            dao.insertWalletIfAbsent(
                UserPointsWalletEntity(userId = userId, availablePoints = safeBalance, updatedAt = now)
            )
        } else if (existing.availablePoints != safeBalance) {
            val delta = safeBalance - existing.availablePoints
            dao.updateWallet(existing.copy(availablePoints = safeBalance, updatedAt = now))
            dao.insertLedgerEntry(
                PointsLedgerEntity(
                    id = "ldg_${UUID.randomUUID().toString().take(8)}",
                    userId = userId,
                    delta = delta,
                    balanceAfter = safeBalance,
                    reason = reason,
                    referenceId = referenceId,
                    idempotencyKey = "sync_${referenceId}_${now}_${UUID.randomUUID().toString().take(4)}",
                    timestamp = formattedNow(),
                    createdAt = now
                )
            )
        }
    }

    suspend fun redeemPointsForTree(
        userId: String,
        idempotencyKey: String
    ): RedeemTreeResult = redeemMutex.withLock {
        val requiredPoints = dao.getConfig()?.pointsPerTree ?: DEFAULT_POINTS_PER_TREE
        val now = System.currentTimeMillis()
        val nextNumber = dao.countRealRedemptions() + 1
        val treeId = "REUSE-TREE-${nextNumber.toString().padStart(4, '0')}"
        val redemptionId = "tr_${UUID.randomUUID().toString().take(10)}"
        val plantingRecordId = "pr_${UUID.randomUUID().toString().take(10)}"
        val ledgerId = "ldg_${UUID.randomUUID().toString().take(10)}"
        val auditId = "aud_${UUID.randomUUID().toString().take(10)}"
        val dateStr = formattedNow()

        when (
            val outcome = dao.redeemPointsAtomically(
                userId = userId,
                requiredPoints = requiredPoints,
                redemptionId = redemptionId,
                treeId = treeId,
                idempotencyKey = idempotencyKey,
                redemptionDate = dateStr,
                plantingRecordId = plantingRecordId,
                ledgerId = ledgerId,
                auditId = auditId,
                nowMillis = now
            )
        ) {
            is AtomicRedeemOutcome.Success -> {
                val record = dao.getPlantingRecordByRedemptionId(redemptionId)?.toModel()
                val contribution = TreeContribution(
                    redemption = outcome.redemption.toModel(),
                    plantingRecord = record,
                    campaign = null,
                    updates = emptyList(),
                    auditLogs = emptyList()
                )
                RedeemTreeResult.Success(contribution, outcome.newBalance)
            }
            is AtomicRedeemOutcome.Insufficient -> {
                RedeemTreeResult.InsufficientPoints(outcome.available, outcome.required)
            }
            is AtomicRedeemOutcome.Duplicate -> {
                RedeemTreeResult.DuplicateRequest("Redemption already processed (${outcome.existingTreeId}).")
            }
            is AtomicRedeemOutcome.Error -> {
                RedeemTreeResult.Error(outcome.message)
            }
        }
    }

    // --- DEMO SANDBOX OPERATIONS (never touch real user points or real planting records) ---

    suspend fun createDemoRedemption(): TreeContribution {
        val now = System.currentTimeMillis()
        val count = dao.countDemoRedemptions() + 1
        val treeId = "REUSE-TREE-DEMO-${count.toString().padStart(2, '0')}"
        val redemptionId = "demo_tr_${UUID.randomUUID().toString().take(8)}"
        val recordId = "demo_pr_${UUID.randomUUID().toString().take(8)}"
        val dateStr = formattedNow()

        val redemption = TreeRedemptionEntity(
            id = redemptionId,
            userId = "demo_user",
            pointsSpent = dao.getConfig()?.pointsPerTree ?: DEFAULT_POINTS_PER_TREE,
            redemptionDate = dateStr,
            status = TreeTrackingStatus.POINTS_REDEEMED.name,
            campaignId = null,
            treeId = treeId,
            idempotencyKey = "demo_idem_${UUID.randomUUID()}",
            isDemo = true,
            createdAt = now,
            updatedAt = now
        )
        dao.insertRedemption(redemption)

        val record = PlantingRecordEntity(
            id = recordId,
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
            isDemo = true
        )
        dao.upsertPlantingRecord(record)

        dao.insertAuditLog(
            TreeAuditLogEntity(
                id = "demo_aud_${UUID.randomUUID().toString().take(8)}",
                treeRedemptionId = redemptionId,
                actorId = "demo_sandbox",
                actorRole = "DEMO",
                action = "DEMO_REDEMPTION_CREATED",
                previousStatus = null,
                newStatus = TreeTrackingStatus.POINTS_REDEEMED.name,
                details = "[DEMO] Simulated point redemption created in Demo Mode. No real points deducted.",
                timestamp = dateStr,
                isDemo = true,
                createdAt = now
            )
        )

        return TreeContribution(
            redemption = redemption.toModel(),
            plantingRecord = record.toModel(),
            campaign = null,
            updates = emptyList(),
            auditLogs = emptyList()
        )
    }

    suspend fun advanceDemoContributionStep(redemptionId: String) {
        val redemption = dao.getRedemptionById(redemptionId) ?: return
        if (!redemption.isDemo) return // Strictly isolated to DEMO records only!
        val record = dao.getPlantingRecordByRedemptionId(redemptionId) ?: return
        val now = System.currentTimeMillis()
        val dateStr = formattedNow()
        val currentStatus = TreeTrackingStatus.fromNameOrDefault(redemption.status)

        when (currentStatus) {
            TreeTrackingStatus.POINTS_REDEEMED -> {
                dao.updateRedemption(
                    redemption.copy(
                        status = TreeTrackingStatus.PLANTING_SCHEDULED.name,
                        campaignId = "camp_demo_mangrove",
                        updatedAt = now
                    )
                )
                dao.upsertPlantingRecord(
                    record.copy(
                        partnerId = "partner_demo_1",
                        partnerName = "[DEMO] Nusantara Green Initiative"
                    )
                )
            }
            TreeTrackingStatus.PLANTING_SCHEDULED -> {
                dao.updateRedemption(
                    redemption.copy(
                        status = TreeTrackingStatus.TREE_PLANTED.name,
                        updatedAt = now
                    )
                )
                dao.upsertPlantingRecord(
                    record.copy(
                        species = "[DEMO] Rhizophora mucronata (Mangrove)",
                        plantingDate = dateStr,
                        plantingRegion = "[DEMO] Muara Angke Reserve, Jakarta Utara",
                        latitude = null, // Do not fabricate real GPS coordinates
                        longitude = null,
                        partnerId = "partner_demo_1",
                        partnerName = "[DEMO] Nusantara Green Initiative",
                        verificationStatus = VerificationStatus.EVIDENCE_SUBMITTED.name
                    )
                )
                dao.insertTreeUpdate(
                    TreeUpdateEntity(
                        id = "demo_upd_${UUID.randomUUID().toString().take(8)}",
                        plantingRecordId = record.id,
                        updateDate = dateStr,
                        notes = "[DEMO] Sapling planted in coastal tidal nursery plot B4 with bamboo protective stake.",
                        imageUrl = null,
                        drawableResName = "img_demo_tree_planting_1795954930492",
                        verifiedBy = null,
                        verificationDate = null,
                        growthStageLabel = "DEMO Seedling",
                        isDemo = true,
                        createdAt = now
                    )
                )
            }
            TreeTrackingStatus.TREE_PLANTED -> {
                dao.updateRedemption(
                    redemption.copy(
                        status = TreeTrackingStatus.PLANTING_VERIFIED.name,
                        updatedAt = now
                    )
                )
                dao.upsertPlantingRecord(
                    record.copy(
                        verificationStatus = VerificationStatus.VERIFIED.name,
                        verifiedBy = "[DEMO] Partner Auditor",
                        verifiedAt = dateStr
                    )
                )
            }
            TreeTrackingStatus.PLANTING_VERIFIED -> {
                dao.updateRedemption(
                    redemption.copy(
                        status = TreeTrackingStatus.GROWTH_UPDATE_AVAILABLE.name,
                        updatedAt = now
                    )
                )
                dao.insertTreeUpdate(
                    TreeUpdateEntity(
                        id = "demo_upd_${UUID.randomUUID().toString().take(8)}",
                        plantingRecordId = record.id,
                        updateDate = dateStr,
                        notes = "[DEMO] Foliage canopy expanding healthily. Root system stabilized in tidal soil.",
                        imageUrl = null,
                        drawableResName = "img_demo_tree_growth_1795954930152",
                        verifiedBy = "[DEMO] Partner Auditor",
                        verificationDate = dateStr,
                        growthStageLabel = "DEMO Growing Tree",
                        isDemo = true,
                        createdAt = now
                    )
                )
            }
            TreeTrackingStatus.GROWTH_UPDATE_AVAILABLE -> Unit
        }
    }

    private suspend fun seedDemoShowcaseTree(userId: String) {
        val now = System.currentTimeMillis()
        val redemptionId = "demo_showcase_01"
        val recordId = "demo_pr_showcase_01"
        dao.insertRedemption(
            TreeRedemptionEntity(
                id = redemptionId,
                userId = userId,
                pointsSpent = 500,
                redemptionDate = "10 Okt 2026, 09:30",
                status = TreeTrackingStatus.GROWTH_UPDATE_AVAILABLE.name,
                campaignId = "camp_demo_mangrove",
                treeId = "REUSE-TREE-DEMO-01",
                idempotencyKey = "demo_seed_01",
                isDemo = true,
                createdAt = now - 86400000L * 5,
                updatedAt = now
            )
        )
        dao.upsertPlantingRecord(
            PlantingRecordEntity(
                id = recordId,
                treeRedemptionId = redemptionId,
                species = "[DEMO] Rhizophora mucronata (Mangrove)",
                plantingDate = "14 Okt 2026",
                plantingRegion = "[DEMO] Muara Angke Coastal Reserve, North Jakarta",
                latitude = null,
                longitude = null,
                partnerId = "partner_demo_1",
                partnerName = "[DEMO] Nusantara Green Initiative",
                verificationStatus = VerificationStatus.VERIFIED.name,
                verifiedBy = "[DEMO] Nusantara Field Coordinator",
                verifiedAt = "15 Okt 2026",
                isDemo = true
            )
        )
        dao.insertTreeUpdate(
            TreeUpdateEntity(
                id = "demo_upd_seed_1",
                plantingRecordId = recordId,
                updateDate = "14 Okt 2026",
                notes = "[DEMO] Field planting completed with biodegradable bamboo support stake.",
                imageUrl = null,
                drawableResName = "img_demo_tree_planting_1795954930492",
                verifiedBy = "[DEMO] Nusantara Field Coordinator",
                verificationDate = "15 Okt 2026",
                growthStageLabel = "DEMO Initial Planting",
                isDemo = true,
                createdAt = now - 86400000L * 3
            )
        )
        dao.insertTreeUpdate(
            TreeUpdateEntity(
                id = "demo_upd_seed_2",
                plantingRecordId = recordId,
                updateDate = "28 Nov 2026",
                notes = "[DEMO] 6-week field check: healthy leaf crown & strong aerial stilt roots.",
                imageUrl = null,
                drawableResName = "img_demo_tree_growth_1795954930152",
                verifiedBy = "[DEMO] Nusantara Field Coordinator",
                verificationDate = "28 Nov 2026",
                growthStageLabel = "DEMO Verified Growth Check",
                isDemo = true,
                createdAt = now - 3600000L
            )
        )
        dao.insertAuditLog(
            TreeAuditLogEntity(
                id = "demo_aud_seed_1",
                treeRedemptionId = redemptionId,
                actorId = "demo_admin",
                actorRole = "DEMO_PARTNER",
                action = "DEMO_GROWTH_UPDATE",
                previousStatus = TreeTrackingStatus.PLANTING_VERIFIED.name,
                newStatus = TreeTrackingStatus.GROWTH_UPDATE_AVAILABLE.name,
                details = "[DEMO] Sample verified planting record for interactive Tree Tracker exploration.",
                timestamp = "28 Nov 2026",
                isDemo = true,
                createdAt = now
            )
        )
    }

    // --- ROLE-GATED ADMIN / PLANTING PARTNER OPERATIONS ---

    suspend fun updatePointsPerTreeConfig(
        newPoints: Int,
        actorId: String,
        isAuthorizedAdmin: Boolean
    ): Result<Int> {
        if (!isAuthorizedAdmin) {
            return Result.failure(SecurityException("Only authorized administrators can change redemption configuration."))
        }
        val safePoints = newPoints.coerceIn(50, 10000)
        dao.upsertConfig(
            TreeConfigEntity(
                configKey = "default",
                pointsPerTree = safePoints,
                updatedAt = System.currentTimeMillis(),
                updatedBy = actorId
            )
        )
        return Result.success(safePoints)
    }

    suspend fun adminAssignCampaignAndSchedule(
        redemptionId: String,
        campaignId: String,
        actorId: String,
        isAuthorizedAdmin: Boolean
    ): Result<TreeTrackingStatus> {
        if (!isAuthorizedAdmin) {
            return Result.failure(SecurityException("Unauthorized: Only admins or planting partners can schedule planting."))
        }
        val redemption = dao.getRedemptionById(redemptionId)
            ?: return Result.failure(IllegalArgumentException("Tree redemption not found."))
        val campaign = dao.getCampaignById(campaignId)
            ?: return Result.failure(IllegalArgumentException("Campaign not found."))

        val now = System.currentTimeMillis()
        val dateStr = formattedNow()
        val prevStatus = redemption.status
        val newStatus = TreeTrackingStatus.PLANTING_SCHEDULED

        dao.updateRedemption(
            redemption.copy(
                campaignId = campaignId,
                status = newStatus.name,
                updatedAt = now
            )
        )

        val record = dao.getPlantingRecordByRedemptionId(redemptionId)
        if (record != null) {
            dao.upsertPlantingRecord(
                record.copy(
                    partnerId = campaign.id,
                    partnerName = campaign.partnerName,
                    plantingRegion = campaign.location
                )
            )
        }

        dao.insertAuditLog(
            TreeAuditLogEntity(
                id = "aud_${UUID.randomUUID().toString().take(8)}",
                treeRedemptionId = redemptionId,
                actorId = actorId,
                actorRole = "ADMIN_PARTNER",
                action = "CAMPAIGN_ASSIGNED",
                previousStatus = prevStatus,
                newStatus = newStatus.name,
                details = "Assigned to campaign '${campaign.campaignName}' (${campaign.partnerName}).",
                timestamp = dateStr,
                isDemo = redemption.isDemo,
                createdAt = now
            )
        )

        return Result.success(newStatus)
    }

    suspend fun adminRecordPlantingAndEvidence(
        redemptionId: String,
        species: String,
        plantingDate: String,
        plantingRegion: String,
        partnerName: String,
        latitude: Double?,
        longitude: Double?,
        observationNotes: String,
        imageUriString: String?,
        demoDrawableName: String?,
        actorId: String,
        isAuthorizedAdmin: Boolean
    ): Result<TreeTrackingStatus> {
        if (!isAuthorizedAdmin) {
            return Result.failure(SecurityException("Unauthorized: Users cannot mark their own trees as planted."))
        }
        val redemption = dao.getRedemptionById(redemptionId)
            ?: return Result.failure(IllegalArgumentException("Tree redemption not found."))
        val record = dao.getPlantingRecordByRedemptionId(redemptionId)
            ?: return Result.failure(IllegalStateException("Planting record missing."))

        val now = System.currentTimeMillis()
        val dateStr = formattedNow()
        val prevStatus = redemption.status
        val newStatus = TreeTrackingStatus.TREE_PLANTED

        dao.updateRedemption(
            redemption.copy(
                status = newStatus.name,
                updatedAt = now
            )
        )

        dao.upsertPlantingRecord(
            record.copy(
                species = species.trim().ifBlank { null },
                plantingDate = plantingDate.trim().ifBlank { dateStr },
                plantingRegion = plantingRegion.trim().ifBlank { null },
                latitude = latitude,
                longitude = longitude,
                partnerName = partnerName.trim().ifBlank { record.partnerName },
                verificationStatus = VerificationStatus.EVIDENCE_SUBMITTED.name
            )
        )

        dao.insertTreeUpdate(
            TreeUpdateEntity(
                id = "upd_${UUID.randomUUID().toString().take(8)}",
                plantingRecordId = record.id,
                updateDate = plantingDate.trim().ifBlank { dateStr },
                notes = observationNotes.trim().ifBlank { "Field planting recorded with submitted evidence." },
                imageUrl = imageUriString,
                drawableResName = demoDrawableName,
                verifiedBy = null,
                verificationDate = null,
                growthStageLabel = "Field Planting Evidence",
                isDemo = redemption.isDemo,
                createdAt = now
            )
        )

        dao.insertAuditLog(
            TreeAuditLogEntity(
                id = "aud_${UUID.randomUUID().toString().take(8)}",
                treeRedemptionId = redemptionId,
                actorId = actorId,
                actorRole = "ADMIN_PARTNER",
                action = "PLANTING_RECORDED",
                previousStatus = prevStatus,
                newStatus = newStatus.name,
                details = "Recorded planting ($species) in $plantingRegion. Evidence submitted for verification.",
                timestamp = dateStr,
                isDemo = redemption.isDemo,
                createdAt = now
            )
        )

        return Result.success(newStatus)
    }

    suspend fun adminVerifyPlanting(
        redemptionId: String,
        actorId: String,
        verificationNotes: String,
        isAuthorizedAdmin: Boolean
    ): Result<TreeTrackingStatus> {
        if (!isAuthorizedAdmin) {
            return Result.failure(SecurityException("Unauthorized: Only administrators or verified partners can approve planting."))
        }
        val redemption = dao.getRedemptionById(redemptionId)
            ?: return Result.failure(IllegalArgumentException("Tree redemption not found."))
        val record = dao.getPlantingRecordByRedemptionId(redemptionId)
            ?: return Result.failure(IllegalStateException("Planting record missing."))

        if (record.species.isNullOrBlank() || record.plantingRegion.isNullOrBlank()) {
            return Result.failure(IllegalStateException("Record species and planting location before verifying."))
        }

        val now = System.currentTimeMillis()
        val dateStr = formattedNow()
        val prevStatus = redemption.status
        val newStatus = TreeTrackingStatus.PLANTING_VERIFIED

        dao.updateRedemption(
            redemption.copy(
                status = newStatus.name,
                updatedAt = now
            )
        )

        dao.upsertPlantingRecord(
            record.copy(
                verificationStatus = VerificationStatus.VERIFIED.name,
                verifiedBy = actorId,
                verifiedAt = dateStr
            )
        )

        dao.insertAuditLog(
            TreeAuditLogEntity(
                id = "aud_${UUID.randomUUID().toString().take(8)}",
                treeRedemptionId = redemptionId,
                actorId = actorId,
                actorRole = "ADMIN_VERIFIER",
                action = "PLANTING_VERIFIED",
                previousStatus = prevStatus,
                newStatus = newStatus.name,
                details = verificationNotes.ifBlank { "Planting evidence reviewed and officially verified." },
                timestamp = dateStr,
                isDemo = redemption.isDemo,
                createdAt = now
            )
        )

        return Result.success(newStatus)
    }

    suspend fun adminPublishGrowthUpdate(
        redemptionId: String,
        notes: String,
        growthStageLabel: String,
        imageUriString: String?,
        demoDrawableName: String?,
        actorId: String,
        isAuthorizedAdmin: Boolean
    ): Result<TreeTrackingStatus> {
        if (!isAuthorizedAdmin) {
            return Result.failure(SecurityException("Unauthorized: Only administrators or planting partners can publish growth updates."))
        }
        val redemption = dao.getRedemptionById(redemptionId)
            ?: return Result.failure(IllegalArgumentException("Tree redemption not found."))
        val record = dao.getPlantingRecordByRedemptionId(redemptionId)
            ?: return Result.failure(IllegalStateException("Planting record missing."))

        val now = System.currentTimeMillis()
        val dateStr = formattedNow()
        val prevStatus = redemption.status
        val newStatus = TreeTrackingStatus.GROWTH_UPDATE_AVAILABLE

        dao.updateRedemption(
            redemption.copy(
                status = newStatus.name,
                updatedAt = now
            )
        )

        dao.insertTreeUpdate(
            TreeUpdateEntity(
                id = "upd_${UUID.randomUUID().toString().take(8)}",
                plantingRecordId = record.id,
                updateDate = dateStr,
                notes = notes.trim().ifBlank { "New verified field growth observation published." },
                imageUrl = imageUriString,
                drawableResName = demoDrawableName,
                verifiedBy = actorId,
                verificationDate = dateStr,
                growthStageLabel = growthStageLabel.trim().ifBlank { "Field Growth Observation" },
                isDemo = redemption.isDemo,
                createdAt = now
            )
        )

        dao.insertAuditLog(
            TreeAuditLogEntity(
                id = "aud_${UUID.randomUUID().toString().take(8)}",
                treeRedemptionId = redemptionId,
                actorId = actorId,
                actorRole = "ADMIN_PARTNER",
                action = "GROWTH_UPDATE_PUBLISHED",
                previousStatus = prevStatus,
                newStatus = newStatus.name,
                details = notes.trim().ifBlank { "Verified growth update published." },
                timestamp = dateStr,
                isDemo = redemption.isDemo,
                createdAt = now
            )
        )

        return Result.success(newStatus)
    }

    private fun assembleContributions(
        redemptions: List<TreeRedemptionEntity>,
        records: List<PlantingRecordEntity>,
        campaigns: List<PlantingCampaignEntity>,
        updates: List<TreeUpdateEntity>,
        logs: List<TreeAuditLogEntity>
    ): List<TreeContribution> {
        val recordsByRedemption = records.associateBy { it.treeRedemptionId }
        val campaignsById = campaigns.associateBy { it.id }
        val updatesByRecord = updates.groupBy { it.plantingRecordId }
        val logsByRedemption = logs.groupBy { it.treeRedemptionId }

        return redemptions.map { entity ->
            val rec = recordsByRedemption[entity.id]
            val camp = entity.campaignId?.let { campaignsById[it] }
            val upd = rec?.let { updatesByRecord[it.id] }.orEmpty()
            val aud = logsByRedemption[entity.id].orEmpty()

            TreeContribution(
                redemption = entity.toModel(),
                plantingRecord = rec?.toModel(),
                campaign = camp?.toModel(),
                updates = upd.map { it.toModel() },
                auditLogs = aud.map { it.toModel() }
            )
        }
    }

    private fun formattedNow(): String {
        return SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.ENGLISH).format(Date())
    }

    private fun PlantingCampaignEntity.toModel() = PlantingCampaign(
        id = id,
        campaignName = campaignName,
        partnerName = partnerName,
        location = location,
        speciesFocus = speciesFocus,
        activeStatus = activeStatus,
        isDemo = isDemo
    )

    private fun TreeRedemptionEntity.toModel() = TreeRedemption(
        id = id,
        userId = userId,
        pointsSpent = pointsSpent,
        redemptionDate = redemptionDate,
        status = TreeTrackingStatus.fromNameOrDefault(status),
        campaignId = campaignId,
        treeId = treeId,
        idempotencyKey = idempotencyKey,
        isDemo = isDemo,
        createdAt = createdAt,
        updatedAt = updatedAt
    )

    private fun PlantingRecordEntity.toModel() = PlantingRecord(
        id = id,
        treeRedemptionId = treeRedemptionId,
        species = species,
        plantingDate = plantingDate,
        plantingRegion = plantingRegion,
        latitude = latitude,
        longitude = longitude,
        partnerId = partnerId,
        partnerName = partnerName,
        verificationStatus = VerificationStatus.fromNameOrDefault(verificationStatus),
        verifiedBy = verifiedBy,
        verifiedAt = verifiedAt,
        isDemo = isDemo
    )

    private fun TreeUpdateEntity.toModel() = TreeUpdate(
        id = id,
        plantingRecordId = plantingRecordId,
        updateDate = updateDate,
        notes = notes,
        imageUrl = imageUrl,
        drawableResName = drawableResName,
        verifiedBy = verifiedBy,
        verificationDate = verificationDate,
        growthStageLabel = growthStageLabel,
        isDemo = isDemo
    )

    private fun TreeAuditLogEntity.toModel() = TreeAuditLog(
        id = id,
        treeRedemptionId = treeRedemptionId,
        actorId = actorId,
        actorRole = actorRole,
        action = action,
        previousStatus = previousStatus,
        newStatus = newStatus,
        details = details,
        timestamp = timestamp,
        isDemo = isDemo
    )
}
