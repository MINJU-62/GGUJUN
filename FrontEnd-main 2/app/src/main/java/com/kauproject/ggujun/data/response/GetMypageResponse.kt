package com.kauproject.ggujun.data.response

data class GetMypageResponse(
    val code: String,
    val `data`: UserData,
    val message: String,
    val success: Boolean
)

data class UserData(
    val latestDiagnosis: LatestDiagnosis,
    val nickname: String,
    val profileImage: String,
    val programInfo: String,
    val providerId: String,
    val subscription: Subscription,
    val userId: Int
)

data class LatestDiagnosis(
    val ageGroup: String,
    val diagnosisDate: String,
    val resultType: String,
    val score: Int
)

data class Subscription(
    val nextBillingDate: String,
    val planName: String,
    val status: String
)