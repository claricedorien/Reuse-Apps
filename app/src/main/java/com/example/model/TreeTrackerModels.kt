package com.example.model

enum class TreeTrackingStatus(
    val title: String,
    val stepIndex: Int,
    val description: String
) {
    POINTS_REDEEMED(
        title = "Points Redeemed",
        stepIndex = 0,
        description = "ReUse Points redeemed and unique tracking record created."
    ),
    PLANTING_SCHEDULED(
        title = "Planting Scheduled",
        stepIndex = 1,
        description = "Assigned to a verified planting campaign window."
    ),
    TREE_PLANTED(
        title = "Tree Planted",
        stepIndex = 2,
        description = "Planting partner confirmed field planting and submitted evidence."
    ),
    PLANTING_VERIFIED(
        title = "Planting Verified",
        stepIndex = 3,
        description = "Planting evidence reviewed and officially approved."
    ),
    GROWTH_UPDATE_AVAILABLE(
        title = "Growth Update Available",
        stepIndex = 4,
        description = "Dated field photographs and growth observations published."
    );

    companion object {
        fun fromNameOrDefault(value: String): TreeTrackingStatus {
            return entries.firstOrNull { it.name == value } ?: POINTS_REDEEMED
        }
    }
}

enum class VerificationStatus(val label: String) {
    PENDING("Pending Field Evidence"),
    EVIDENCE_SUBMITTED("Evidence Submitted"),
    VERIFIED("Verified by Partner/Admin");

    companion object {
        fun fromNameOrDefault(value: String): VerificationStatus {
            return entries.firstOrNull { it.name == value } ?: PENDING
        }
    }
}

enum class TreeGrowthStage(
    val stageNumber: Int,
    val title: String,
    val subtitle: String
) {
    SEED(1, "Seed", "A seed rests in rich soil."),
    SPROUT(2, "Sprout", "A tiny green sprout appears."),
    SEEDLING(3, "Seedling", "The stem grows and develops its first leaves."),
    YOUNG_TREE(4, "Young Tree", "Branches and foliage emerge."),
    GROWING_TREE(5, "Growing Tree", "A larger tree appears in a calm green environment.");

    companion object {
        fun illustrativeStageForStatus(status: TreeTrackingStatus): TreeGrowthStage {
            return when (status) {
                TreeTrackingStatus.POINTS_REDEEMED -> SEED
                TreeTrackingStatus.PLANTING_SCHEDULED -> SPROUT
                TreeTrackingStatus.TREE_PLANTED -> SEEDLING
                TreeTrackingStatus.PLANTING_VERIFIED -> YOUNG_TREE
                TreeTrackingStatus.GROWTH_UPDATE_AVAILABLE -> GROWING_TREE
            }
        }
    }
}

data class PlantingCampaign(
    val id: String,
    val campaignName: String,
    val partnerName: String,
    val location: String,
    val speciesFocus: String,
    val activeStatus: Boolean,
    val isDemo: Boolean = false
)

data class TreeRedemption(
    val id: String,
    val userId: String,
    val pointsSpent: Int,
    val redemptionDate: String,
    val status: TreeTrackingStatus,
    val campaignId: String?,
    val treeId: String,
    val idempotencyKey: String,
    val isDemo: Boolean = false,
    val createdAt: Long,
    val updatedAt: Long
)

data class PlantingRecord(
    val id: String,
    val treeRedemptionId: String,
    val species: String?,
    val plantingDate: String?,
    val plantingRegion: String?,
    val latitude: Double?,
    val longitude: Double?,
    val partnerId: String?,
    val partnerName: String?,
    val verificationStatus: VerificationStatus,
    val verifiedBy: String?,
    val verifiedAt: String?,
    val isDemo: Boolean = false
)

data class TreeUpdate(
    val id: String,
    val plantingRecordId: String,
    val updateDate: String,
    val notes: String,
    val imageUrl: String?,
    val drawableResName: String? = null,
    val verifiedBy: String?,
    val verificationDate: String?,
    val growthStageLabel: String?,
    val isDemo: Boolean = false
)

data class TreeAuditLog(
    val id: String,
    val treeRedemptionId: String,
    val actorId: String,
    val actorRole: String,
    val action: String,
    val previousStatus: String?,
    val newStatus: String?,
    val details: String,
    val timestamp: String,
    val isDemo: Boolean = false
)

data class TreeContribution(
    val redemption: TreeRedemption,
    val plantingRecord: PlantingRecord?,
    val campaign: PlantingCampaign?,
    val updates: List<TreeUpdate>,
    val auditLogs: List<TreeAuditLog>
) {
    val latestUpdateText: String
        get() = updates.firstOrNull()?.notes
            ?: if (redemption.status == TreeTrackingStatus.POINTS_REDEEMED) {
                "Your planting contribution is being processed. We'll update your journey once planting is confirmed."
            } else {
                redemption.status.description
            }

    val hasVerifiedLocation: Boolean
        get() = !plantingRecord?.plantingRegion.isNullOrBlank() &&
            plantingRecord?.verificationStatus != VerificationStatus.PENDING

    val hasVerifiedEvidence: Boolean
        get() = plantingRecord?.verificationStatus == VerificationStatus.VERIFIED ||
            updates.any { !it.imageUrl.isNullOrBlank() || !it.drawableResName.isNullOrBlank() }

    val illustrativeStage: TreeGrowthStage
        get() = TreeGrowthStage.illustrativeStageForStatus(redemption.status)
}

data class TreeTrackerStats(
    val totalPointsRedeemed: Int = 0,
    val totalContributions: Int = 0,
    val verifiedPlantedCount: Int = 0,
    val pendingContributionsCount: Int = 0
)

sealed class RedeemTreeResult {
    data class Success(val contribution: TreeContribution, val newBalance: Int) : RedeemTreeResult()
    data class InsufficientPoints(val available: Int, val required: Int) : RedeemTreeResult()
    data class DuplicateRequest(val message: String) : RedeemTreeResult()
    data class Error(val message: String) : RedeemTreeResult()
}
