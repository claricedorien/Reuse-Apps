package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.TreeTrackerRepository
import com.example.data.local.ReUseDatabase
import com.example.model.RedeemTreeResult
import com.example.model.TreeTrackingStatus
import com.example.model.VerificationStatus
import com.example.ui.screens.MyGreenImpactScreen
import com.example.ui.screens.PointsRewardScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.ReUseViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class TreeTrackerTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var context: Context
    private lateinit var db: ReUseDatabase
    private lateinit var repository: TreeTrackerRepository

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, ReUseDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = TreeTrackerRepository(db.treeTrackerDao())
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `default config is 500 points and only authorized admin can update it`() = runBlocking {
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
    fun `atomic redemption deducts points once creates pending planting record and blocks duplicate idempotency key`() = runBlocking {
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

        // Duplicate submission with same idempotency key must not deduct again
        val duplicateResult = repository.redeemPointsForTree(
            userId = "user_andika",
            idempotencyKey = "idem_key_001"
        )
        assertTrue(duplicateResult is RedeemTreeResult.DuplicateRequest)
        assertEquals(500, repository.observeWalletPoints("user_andika").first())
        assertEquals(1, repository.observeRealContributionsForUser("user_andika").first().size)
    }

    @Test
    fun `insufficient points prevents redemption and never creates negative balance`() = runBlocking {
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
    fun `user isolation and role gating enforce ownership and admin-only planting verification`() = runBlocking {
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
    fun `demo mode remains isolated from real wallet and real redemptions`() = runBlocking {
        repository.initializeDefaultsIfNeeded(userId = "user_real", initialPoints = 1000)

        val demo = repository.createDemoRedemption()
        assertTrue(demo.redemption.isDemo)

        // Advance demo contribution through steps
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
    @Config(qualifiers = "w412dp-h915dp")
    fun `points reward screen displays Plant a Tree reward card and Redeem & Plant CTA`() {
        val viewModel = ReUseViewModel()
        composeTestRule.setContent {
            MyApplicationTheme {
                PointsRewardScreen(viewModel = viewModel)
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("reward_card_plant_a_tree").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Plant a Tree").assertIsDisplayed()
        composeTestRule.onNodeWithTag("btn_redeem_and_plant").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("points_reward_list")
            .performScrollToNode(hasTestTag("reward_item_voucher_shopping_bag"))
        composeTestRule.onNodeWithTag("reward_item_voucher_shopping_bag").assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp")
    fun `my green impact screen displays hero copy and illustrative tree growth stage`() {
        val viewModel = ReUseViewModel()
        composeTestRule.setContent {
            MyApplicationTheme {
                MyGreenImpactScreen(viewModel = viewModel)
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("My Green Impact").assertIsDisplayed()
        composeTestRule.onNodeWithText("Your Points Are Growing Something Greater.").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("btn_toggle_reduced_motion").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Illustrative Tree Growth Journey", substring = true).assertExists()
    }
}
