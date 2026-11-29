package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        TreeConfigEntity::class,
        PlantingCampaignEntity::class,
        TreeRedemptionEntity::class,
        PlantingRecordEntity::class,
        TreeUpdateEntity::class,
        TreeAuditLogEntity::class,
        UserPointsWalletEntity::class,
        PointsLedgerEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class ReUseDatabase : RoomDatabase() {
    abstract fun treeTrackerDao(): TreeTrackerDao

    companion object {
        @Volatile
        private var INSTANCE: ReUseDatabase? = null

        fun getInstance(context: Context): ReUseDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ReUseDatabase::class.java,
                    "reuse_tree_tracker.db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
