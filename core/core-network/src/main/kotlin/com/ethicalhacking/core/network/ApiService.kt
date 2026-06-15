package com.ethicalhacking.core.network

import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Body
import retrofit2.http.Path

data class DataExportResponse(val downloadUrl: String)

interface ApiService {

    // Leaderboard
    @GET("leaderboard/global")
    suspend fun getGlobalLeaderboard(): List<LeaderboardEntry>

    @GET("leaderboard/league/{league}")
    suspend fun getLeagueLeaderboard(@Path("league") league: String): List<LeaderboardEntry>

    @POST("leaderboard/sync")
    suspend fun syncProgress(@Body body: SyncRequest): SyncResponse
}

data class LeaderboardEntry(
    val userId: String,
    val username: String,
    val avatarEmoji: String,
    val totalXp: Int,
    val league: String,
    val rank: Int,
)

data class SyncRequest(
    val userId: String,
    val totalXp: Int,
    val weeklyXp: Int,
    val streakDays: Int,
    val completedCourses: List<String>,
)

data class SyncResponse(
    val success: Boolean,
    val serverRank: Int,
    val serverLeague: String,
)
