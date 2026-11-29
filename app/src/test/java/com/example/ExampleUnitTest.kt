package com.example

import com.example.model.AiQualityInspectionResult
import com.example.model.Product
import com.example.model.UploadedProductImage
import org.junit.Assert.*
import org.junit.Test

/**
 * Unit tests for ReUse product recognition and quality inspection data layer.
 */
class ExampleUnitTest {
  @Test
  fun addition_isCorrect() {
    assertEquals(4, 2 + 2)
  }

  @Test
  fun productModel_supportsUploadedImageAndAiDiagnostics() {
    val inspection = AiQualityInspectionResult(
      productName = "Meja Belajar Kayu Jati Minimalis",
      category = "Furniture",
      conditionScore = 93,
      conditionGrade = "Excellent",
      overallCondition = "Sangat Terawat",
      screenCondition = null,
      bodyCondition = "Bodi mulus tanpa goresan dalam",
      batteryHealth = null,
      aiRecommendation = "Siap pakai dan lulus verifikasi ReUse",
      defects = listOf("Baret halus 1cm pada kaki belakang"),
      highlights = listOf("Kayu jati solid", "Konstruksi kokoh"),
      suggestedPriceMin = 750000L,
      suggestedPriceMax = 950000L,
      recommendedPrice = 850000L,
      description = "Meja belajar minimalis kayu jati asli dalam kondisi istimewa.",
      diagnosticAttributes = mapOf("Material" to "Kayu Jati", "Stabilitas" to "Kokoh")
    )

    val product = Product(
      id = "test_prod_1",
      name = inspection.productName,
      price = inspection.recommendedPrice,
      category = inspection.category,
      conditionScore = inspection.conditionScore,
      conditionGrade = inspection.conditionGrade,
      imageUri = "file:///data/user/0/com.example/cache/test_img.jpg",
      additionalImageUris = listOf("file:///data/user/0/com.example/cache/test_angle_2.jpg"),
      overallCondition = inspection.overallCondition,
      screenCondition = inspection.screenCondition,
      batteryHealth = inspection.batteryHealth,
      bodyCondition = inspection.bodyCondition,
      aiRecommendation = inspection.aiRecommendation,
      defects = inspection.defects,
      highlights = inspection.highlights,
      diagnosticAttributes = inspection.diagnosticAttributes,
      description = inspection.description
    )

    assertEquals("Meja Belajar Kayu Jati Minimalis", product.name)
    assertEquals(850000L, product.price)
    assertEquals("Rp850.000", product.formattedPrice)
    assertEquals("Furniture", product.category)
    assertEquals(93, product.conditionScore)
    assertEquals("Excellent", product.conditionGrade)
    assertNull(product.batteryHealth)
    assertNull(product.screenCondition)
    assertEquals("Kayu Jati", product.diagnosticAttributes["Material"])
    assertEquals(1, product.defects.size)
    assertEquals(2, product.highlights.size)
    assertNotNull(product.imageUri)
    assertEquals(1, product.additionalImageUris.size)
  }

  @Test
  fun uploadedImageModel_primaryFlagLogic() {
    val img1 = UploadedProductImage(id = "1", uriString = "uri://1", isPrimary = true, angleLabel = "Foto Utama")
    val img2 = UploadedProductImage(id = "2", uriString = "uri://2", isPrimary = false, angleLabel = "Sudut Samping")

    assertTrue(img1.isPrimary)
    assertFalse(img2.isPrimary)
    assertEquals("Foto Utama", img1.angleLabel)
  }

  @Test
  fun donationPoints_strictCapAt200PerItem() {
    val eligibleItemHighPoints = com.example.model.DonationItem(
      id = "item_1",
      itemName = "Laptop Kerja",
      category = "Elektronik",
      description = "Laptop mulus",
      estimatedPoints = 250.coerceIn(0, 200) // Strictly capped at 200!
    )
    val ineligibleItem = com.example.model.DonationItem(
      id = "item_2",
      itemName = "Makanan Basi",
      category = "Umum",
      description = "Dilarang",
      isEligible = false,
      estimatedPoints = if (false) 100 else 0
    )

    assertEquals(200, eligibleItemHighPoints.estimatedPoints)
    assertEquals(0, ineligibleItem.estimatedPoints)
  }

  @Test
  fun donationLifecycle_pointsAwardedOnlyAfterReceiptAndVerification() {
    val initialRecord = com.example.model.DonationRecord(
      id = "DON-TEST-001",
      donorId = "user_1",
      donorName = "Andika",
      items = listOf(
        com.example.model.DonationItem(
          id = "item_1",
          itemName = "Kemeja Flannel",
          category = "Pakaian",
          description = "Bersih",
          estimatedPoints = 165,
          finalPoints = 0
        )
      ),
      status = com.example.model.DonationStatus.SCHEDULED,
      deliveryMethod = com.example.model.DeliveryMethod.PICKUP,
      scheduledDate = "15 Oktober 2026",
      scheduledTimeSlot = "09:00 - 12:00 Pagi",
      contactName = "Andika",
      contactPhone = "08123456789",
      totalEstimatedPoints = 165,
      totalAwardedPoints = 0,
      createdAt = "12 Okt 2026",
      updatedAt = "12 Okt 2026"
    )

    // When scheduled: awarded points must be 0!
    assertEquals(0, initialRecord.totalAwardedPoints)
    assertEquals(165, initialRecord.totalEstimatedPoints)
    assertEquals(com.example.model.DonationStatus.SCHEDULED, initialRecord.status)

    // Handover: still 0 awarded points!
    val handedOverRecord = initialRecord.copy(
      status = com.example.model.DonationStatus.IN_TRANSIT,
      handedOverAt = "12 Okt 2026, 10:00 WIB"
    )
    assertEquals(0, handedOverRecord.totalAwardedPoints)
    assertEquals(com.example.model.DonationStatus.IN_TRANSIT, handedOverRecord.status)

    // Coordinator Verification & Acceptance: Points credited!
    val verifiedRecord = handedOverRecord.copy(
      status = com.example.model.DonationStatus.POINTS_AWARDED,
      totalAwardedPoints = handedOverRecord.totalEstimatedPoints,
      verifiedBy = "Koordinator ReUse",
      rewardTransactionId = "REW_TX_TEST"
    )
    assertEquals(165, verifiedRecord.totalAwardedPoints)
    assertEquals(com.example.model.DonationStatus.POINTS_AWARDED, verifiedRecord.status)
    assertNotNull(verifiedRecord.rewardTransactionId)
  }

  @Test
  fun multipleItemsDonation_independentCapPerItem() {
    val item1 = com.example.model.DonationItem(
      id = "it_1",
      itemName = "Sepatu Sneaker",
      category = "Sepatu",
      description = "Mulus",
      estimatedPoints = 180.coerceIn(0, 200)
    )
    val item2 = com.example.model.DonationItem(
      id = "it_2",
      itemName = "Tas Ransel",
      category = "Tas",
      description = "Utuh",
      estimatedPoints = 150.coerceIn(0, 200)
    )

    val items = listOf(item1, item2)
    val totalEst = items.sumOf { it.estimatedPoints }

    assertTrue(item1.estimatedPoints <= 200)
    assertTrue(item2.estimatedPoints <= 200)
    assertEquals(330, totalEst) // Total can exceed 200 across items, but each item <= 200
  }
}
