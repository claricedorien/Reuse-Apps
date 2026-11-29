package com.example.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "tree_config")
data class TreeConfigEntity(
    @PrimaryKey
    @ColumnInfo(name = "config_key")
    val configKey: String,
    @ColumnInfo(name = "points_per_tree")
    val pointsPerTree: Int,
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long,
    @ColumnInfo(name = "updated_by")
    val updatedBy: String
)

@Entity(tableName = "planting_campaigns")
data class PlantingCampaignEntity(
    @PrimaryKey
    val id: String,
    @ColumnInfo(name = "campaign_name")
    val campaignName: String,
    @ColumnInfo(name = "partner_name")
    val partnerName: String,
    val location: String,
    @ColumnInfo(name = "species_focus")
    val speciesFocus: String,
    @ColumnInfo(name = "active_status")
    val activeStatus: Boolean,
    @ColumnInfo(name = "is_demo")
    val isDemo: Boolean = false
)

@Entity(
    tableName = "tree_redemptions",
    indices = [
        Index(value = ["user_id"]),
        Index(value = ["idempotency_key"], unique = true),
        Index(value = ["tree_id"], unique = true)
    ]
)
data class TreeRedemptionEntity(
    @PrimaryKey
    val id: String,
    @ColumnInfo(name = "user_id")
    val userId: String,
    @ColumnInfo(name = "points_spent")
    val pointsSpent: Int,
    @ColumnInfo(name = "redemption_date")
    val redemptionDate: String,
    val status: String,
    @ColumnInfo(name = "campaign_id")
    val campaignId: String?,
    @ColumnInfo(name = "tree_id")
    val treeId: String,
    @ColumnInfo(name = "idempotency_key")
    val idempotencyKey: String,
    @ColumnInfo(name = "is_demo")
    val isDemo: Boolean = false,
    @ColumnInfo(name = "created_at")
    val createdAt: Long,
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long
)

@Entity(
    tableName = "planting_records",
    indices = [Index(value = ["tree_redemption_id"], unique = true)]
)
data class PlantingRecordEntity(
    @PrimaryKey
    val id: String,
    @ColumnInfo(name = "tree_redemption_id")
    val treeRedemptionId: String,
    val species: String?,
    @ColumnInfo(name = "planting_date")
    val plantingDate: String?,
    @ColumnInfo(name = "planting_region")
    val plantingRegion: String?,
    val latitude: Double?,
    val longitude: Double?,
    @ColumnInfo(name = "partner_id")
    val partnerId: String?,
    @ColumnInfo(name = "partner_name")
    val partnerName: String?,
    @ColumnInfo(name = "verification_status")
    val verificationStatus: String,
    @ColumnInfo(name = "verified_by")
    val verifiedBy: String?,
    @ColumnInfo(name = "verified_at")
    val verifiedAt: String?,
    @ColumnInfo(name = "is_demo")
    val isDemo: Boolean = false
)

@Entity(
    tableName = "tree_updates",
    indices = [Index(value = ["planting_record_id"])]
)
data class TreeUpdateEntity(
    @PrimaryKey
    val id: String,
    @ColumnInfo(name = "planting_record_id")
    val plantingRecordId: String,
    @ColumnInfo(name = "update_date")
    val updateDate: String,
    val notes: String,
    @ColumnInfo(name = "image_url")
    val imageUrl: String?,
    @ColumnInfo(name = "drawable_res_name")
    val drawableResName: String?,
    @ColumnInfo(name = "verified_by")
    val verifiedBy: String?,
    @ColumnInfo(name = "verification_date")
    val verificationDate: String?,
    @ColumnInfo(name = "growth_stage_label")
    val growthStageLabel: String?,
    @ColumnInfo(name = "is_demo")
    val isDemo: Boolean = false,
    @ColumnInfo(name = "created_at")
    val createdAt: Long
)

@Entity(
    tableName = "tree_audit_logs",
    indices = [Index(value = ["tree_redemption_id"])]
)
data class TreeAuditLogEntity(
    @PrimaryKey
    val id: String,
    @ColumnInfo(name = "tree_redemption_id")
    val treeRedemptionId: String,
    @ColumnInfo(name = "actor_id")
    val actorId: String,
    @ColumnInfo(name = "actor_role")
    val actorRole: String,
    val action: String,
    @ColumnInfo(name = "previous_status")
    val previousStatus: String?,
    @ColumnInfo(name = "new_status")
    val newStatus: String?,
    val details: String,
    val timestamp: String,
    @ColumnInfo(name = "is_demo")
    val isDemo: Boolean = false,
    @ColumnInfo(name = "created_at")
    val createdAt: Long
)

@Entity(tableName = "user_points_wallet")
data class UserPointsWalletEntity(
    @PrimaryKey
    @ColumnInfo(name = "user_id")
    val userId: String,
    @ColumnInfo(name = "available_points")
    val availablePoints: Int,
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long
)

@Entity(
    tableName = "points_ledger",
    indices = [
        Index(value = ["user_id"]),
        Index(value = ["idempotency_key"], unique = true)
    ]
)
data class PointsLedgerEntity(
    @PrimaryKey
    val id: String,
    @ColumnInfo(name = "user_id")
    val userId: String,
    val delta: Int,
    @ColumnInfo(name = "balance_after")
    val balanceAfter: Int,
    val reason: String,
    @ColumnInfo(name = "reference_id")
    val referenceId: String,
    @ColumnInfo(name = "idempotency_key")
    val idempotencyKey: String,
    val timestamp: String,
    @ColumnInfo(name = "created_at")
    val createdAt: Long
)
