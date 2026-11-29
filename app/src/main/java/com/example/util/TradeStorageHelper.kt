package com.example.util

import android.content.Context
import android.util.Log
import com.example.data.MockData
import com.example.model.*
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

object TradeStorageHelper {
    private const val TAG = "TradeStorageHelper"
    private const val PROPOSALS_FILE = "trade_proposals.json"
    private const val CUSTOM_PRODUCTS_FILE = "custom_products.json"

    fun loadTradeProposals(context: Context): List<TradeProposal> {
        return try {
            val file = File(context.filesDir, PROPOSALS_FILE)
            if (!file.exists()) {
                saveTradeProposals(context, MockData.sampleTradeProposals)
                return MockData.sampleTradeProposals
            }

            val jsonStr = file.readText()
            if (jsonStr.isBlank()) return MockData.sampleTradeProposals

            val array = JSONArray(jsonStr)
            val list = mutableListOf<TradeProposal>()
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                list.add(parseProposal(obj))
            }
            if (list.isEmpty()) MockData.sampleTradeProposals else list
        } catch (e: Exception) {
            Log.e(TAG, "Error loading trade proposals", e)
            MockData.sampleTradeProposals
        }
    }

    fun saveTradeProposals(context: Context, proposals: List<TradeProposal>) {
        try {
            val array = JSONArray()
            proposals.forEach { proposal ->
                array.put(serializeProposal(proposal))
            }
            val file = File(context.filesDir, PROPOSALS_FILE)
            file.writeText(array.toString(2))
        } catch (e: Exception) {
            Log.e(TAG, "Error saving trade proposals", e)
        }
    }

    private fun serializeProposal(p: TradeProposal): JSONObject {
        val obj = JSONObject()
        obj.put("id", p.id)
        obj.put("targetProductId", p.targetProduct.id)
        obj.put("targetProductName", p.targetProduct.name)
        obj.put("targetProductPrice", p.targetProduct.price)
        obj.put("targetProductCategory", p.targetProduct.category)
        obj.put("targetProductSeller", p.targetProduct.sellerName)
        obj.put("targetProductImageUri", p.targetProduct.imageUri ?: "")
        obj.put("targetProductImageResId", p.targetProduct.imageResId ?: -1)

        val itemObj = JSONObject()
        itemObj.put("id", p.offeredItem.id)
        itemObj.put("name", p.offeredItem.name)
        itemObj.put("category", p.offeredItem.category)
        itemObj.put("brandModel", p.offeredItem.brandModel)
        itemObj.put("approximateAge", p.offeredItem.approximateAge)
        itemObj.put("conditionSummary", p.offeredItem.conditionSummary)
        itemObj.put("knownDefects", p.offeredItem.knownDefects)
        itemObj.put("includedAccessories", p.offeredItem.includedAccessories)
        itemObj.put("estimatedValue", p.offeredItem.estimatedValue)
        val imgArray = JSONArray()
        p.offeredItem.imageUris.forEach { imgArray.put(it) }
        itemObj.put("imageUris", imgArray)
        itemObj.put("isFromListedProducts", p.offeredItem.isFromListedProducts)
        itemObj.put("originalProductId", p.offeredItem.originalProductId ?: "")
        obj.put("offeredItem", itemObj)

        obj.put("buyerName", p.buyerName)
        obj.put("sellerName", p.sellerName)
        obj.put("status", p.status.name)
        obj.put("proposedTopUpAmount", p.proposedTopUpAmount)
        obj.put("topUpPayer", p.topUpPayer.name)
        obj.put("buyerAccepted", p.buyerAccepted)
        obj.put("sellerAccepted", p.sellerAccepted)
        obj.put("buyerConfirmedHandover", p.buyerConfirmedHandover)
        obj.put("sellerConfirmedHandover", p.sellerConfirmedHandover)
        obj.put("handoverMethod", p.handoverMethod)
        obj.put("createdAt", p.createdAt)
        obj.put("updatedAt", p.updatedAt)

        if (p.aiAssessment != null) {
            val ai = p.aiAssessment
            val aiObj = JSONObject()
            aiObj.put("id", ai.id)
            aiObj.put("detectedCategory", ai.detectedCategory)
            aiObj.put("detectedBrandModel", ai.detectedBrandModel)
            aiObj.put("visibleCondition", ai.visibleCondition)
            val defArr = JSONArray()
            ai.observedDefects.forEach { defArr.put(it) }
            aiObj.put("observedDefects", defArr)
            val hlArr = JSONArray()
            ai.observedHighlights.forEach { hlArr.put(it) }
            aiObj.put("observedHighlights", hlArr)
            aiObj.put("missingInformation", ai.missingInformation)
            aiObj.put("photoQuality", ai.photoQuality)
            aiObj.put("confidenceLevel", ai.confidenceLevel)
            aiObj.put("estimatedIndicativeValue", ai.estimatedIndicativeValue)
            aiObj.put("estimateSource", ai.estimateSource)
            aiObj.put("topUpSuggestionNote", ai.topUpSuggestionNote)
            aiObj.put("suggestedTopUpAmount", ai.suggestedTopUpAmount)
            aiObj.put("suggestedTopUpPayer", ai.suggestedTopUpPayer.name)
            obj.put("aiAssessment", aiObj)
        }

        val histArray = JSONArray()
        p.negotiationHistory.forEach { ev ->
            val evObj = JSONObject()
            evObj.put("id", ev.id)
            evObj.put("senderName", ev.senderName)
            evObj.put("isFromBuyer", ev.isFromBuyer)
            evObj.put("eventType", ev.eventType)
            evObj.put("offeredTopUpAmount", ev.offeredTopUpAmount)
            evObj.put("topUpPayer", ev.topUpPayer.name)
            evObj.put("message", ev.message)
            evObj.put("timestamp", ev.timestamp)
            histArray.put(evObj)
        }
        obj.put("negotiationHistory", histArray)

        if (p.agreement != null) {
            val ag = p.agreement
            val agObj = JSONObject()
            agObj.put("id", ag.id)
            agObj.put("agreedTopUpAmount", ag.agreedTopUpAmount)
            agObj.put("topUpPayer", ag.topUpPayer.name)
            agObj.put("termsSummary", ag.termsSummary)
            agObj.put("agreedAt", ag.agreedAt)
            agObj.put("handoverMethod", ag.handoverMethod)
            obj.put("agreement", agObj)
        }

        return obj
    }

    private fun parseProposal(obj: JSONObject): TradeProposal {
        val targetId = obj.optString("targetProductId", "")
        val foundProduct = MockData.sampleProducts.find { it.id == targetId }
        val targetProduct = foundProduct ?: Product(
            id = targetId,
            name = obj.optString("targetProductName", "Target Item"),
            price = obj.optLong("targetProductPrice", 1000000L),
            category = obj.optString("targetProductCategory", "Elektronik"),
            conditionScore = 90,
            sellerName = obj.optString("targetProductSeller", "Seller"),
            imageUri = obj.optString("targetProductImageUri").takeIf { it.isNotBlank() },
            imageResId = if (obj.optInt("targetProductImageResId", -1) != -1) obj.getInt("targetProductImageResId") else null
        )

        val itemObj = obj.getJSONObject("offeredItem")
        val imgArray = itemObj.optJSONArray("imageUris")
        val imageUris = mutableListOf<String>()
        if (imgArray != null) {
            for (i in 0 until imgArray.length()) imageUris.add(imgArray.getString(i))
        }

        val offeredItem = OfferedTradeItem(
            id = itemObj.optString("id", "item_1"),
            name = itemObj.optString("name", "Barang Tawaran"),
            category = itemObj.optString("category", "Elektronik"),
            brandModel = itemObj.optString("brandModel", ""),
            approximateAge = itemObj.optString("approximateAge", ""),
            conditionSummary = itemObj.optString("conditionSummary", ""),
            knownDefects = itemObj.optString("knownDefects", ""),
            includedAccessories = itemObj.optString("includedAccessories", ""),
            estimatedValue = itemObj.optLong("estimatedValue", 0L),
            imageUris = imageUris,
            isFromListedProducts = itemObj.optBoolean("isFromListedProducts", false),
            originalProductId = itemObj.optString("originalProductId").takeIf { it.isNotBlank() }
        )

        var aiAssessment: TradeAiAssessment? = null
        if (obj.has("aiAssessment")) {
            val aiObj = obj.getJSONObject("aiAssessment")
            val defArr = aiObj.optJSONArray("observedDefects")
            val defs = mutableListOf<String>()
            if (defArr != null) {
                for (i in 0 until defArr.length()) defs.add(defArr.getString(i))
            }
            val hlArr = aiObj.optJSONArray("observedHighlights")
            val hls = mutableListOf<String>()
            if (hlArr != null) {
                for (i in 0 until hlArr.length()) hls.add(hlArr.getString(i))
            }
            aiAssessment = TradeAiAssessment(
                id = aiObj.optString("id", "ai_1"),
                detectedCategory = aiObj.optString("detectedCategory", "Elektronik"),
                detectedBrandModel = aiObj.optString("detectedBrandModel", "Barang Tawaran"),
                visibleCondition = aiObj.optString("visibleCondition", "Good visible condition"),
                observedDefects = defs,
                observedHighlights = hls,
                missingInformation = aiObj.optString("missingInformation", "Kondisi baterai & fungsional internal perlu dikonfirmasi pemilik."),
                photoQuality = aiObj.optString("photoQuality", "Foto Jelas"),
                confidenceLevel = aiObj.optString("confidenceLevel", "Tinggi (Estimasi Visual)"),
                estimatedIndicativeValue = aiObj.optLong("estimatedIndicativeValue", 0L),
                estimateSource = aiObj.optString("estimateSource", "Estimasi Nilai Indikatif AI ReUse"),
                topUpSuggestionNote = aiObj.optString("topUpSuggestionNote", ""),
                suggestedTopUpAmount = aiObj.optLong("suggestedTopUpAmount", 0L),
                suggestedTopUpPayer = try {
                    TopUpPayer.valueOf(aiObj.optString("suggestedTopUpPayer", "NONE"))
                } catch (e: Exception) {
                    TopUpPayer.NONE
                }
            )
        }

        val histArray = obj.optJSONArray("negotiationHistory")
        val negotiationHistory = mutableListOf<TradeNegotiationEvent>()
        if (histArray != null) {
            for (i in 0 until histArray.length()) {
                val ev = histArray.getJSONObject(i)
                negotiationHistory.add(
                    TradeNegotiationEvent(
                        id = ev.optString("id", "ev_$i"),
                        senderName = ev.optString("senderName", ""),
                        isFromBuyer = ev.optBoolean("isFromBuyer", true),
                        eventType = ev.optString("eventType", "MESSAGE"),
                        offeredTopUpAmount = ev.optLong("offeredTopUpAmount", 0L),
                        topUpPayer = try {
                            TopUpPayer.valueOf(ev.optString("topUpPayer", "NONE"))
                        } catch (e: Exception) {
                            TopUpPayer.NONE
                        },
                        message = ev.optString("message", ""),
                        timestamp = ev.optString("timestamp", "")
                    )
                )
            }
        }

        var agreement: TradeAgreement? = null
        if (obj.has("agreement")) {
            val agObj = obj.getJSONObject("agreement")
            agreement = TradeAgreement(
                id = agObj.optString("id", "ag_1"),
                agreedTopUpAmount = agObj.optLong("agreedTopUpAmount", 0L),
                topUpPayer = try {
                    TopUpPayer.valueOf(agObj.optString("topUpPayer", "NONE"))
                } catch (e: Exception) {
                    TopUpPayer.NONE
                },
                termsSummary = agObj.optString("termsSummary", ""),
                agreedAt = agObj.optString("agreedAt", ""),
                handoverMethod = agObj.optString("handoverMethod", "COD / Ketemu Langsung")
            )
        }

        val statusStr = obj.optString("status", TradeStatus.PENDING_SELLER_REVIEW.name)
        val status = try {
            TradeStatus.valueOf(statusStr)
        } catch (e: Exception) {
            TradeStatus.PENDING_SELLER_REVIEW
        }

        val payerStr = obj.optString("topUpPayer", TopUpPayer.NONE.name)
        val topUpPayer = try {
            TopUpPayer.valueOf(payerStr)
        } catch (e: Exception) {
            TopUpPayer.NONE
        }

        return TradeProposal(
            id = obj.getString("id"),
            targetProduct = targetProduct,
            offeredItem = offeredItem,
            buyerName = obj.optString("buyerName", "Buyer"),
            sellerName = obj.optString("sellerName", "Seller"),
            status = status,
            proposedTopUpAmount = obj.optLong("proposedTopUpAmount", 0L),
            topUpPayer = topUpPayer,
            aiAssessment = aiAssessment,
            negotiationHistory = negotiationHistory,
            buyerAccepted = obj.optBoolean("buyerAccepted", false),
            sellerAccepted = obj.optBoolean("sellerAccepted", false),
            buyerConfirmedHandover = obj.optBoolean("buyerConfirmedHandover", false),
            sellerConfirmedHandover = obj.optBoolean("sellerConfirmedHandover", false),
            handoverMethod = obj.optString("handoverMethod", "COD / Ketemu Langsung (Tempat Aman)"),
            agreement = agreement,
            createdAt = obj.optString("createdAt", "Hari ini"),
            updatedAt = obj.optString("updatedAt", "Hari ini")
        )
    }
}
