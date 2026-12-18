package com.example.appyuma.data.api

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Query

interface OppiApiService {

    @Headers("Accept-Profile: mobile")
    @GET("oppi_chat")
    suspend fun getChatMessages(
        @Header("apikey") apiKey: String,
        @Query("select") columns: String = "*",
        @Query("order") order: String = "id.asc"
    ): List<RemoteChatMessage>

    @Headers("Content-Profile: mobile")
    @POST("oppi_chat")
    suspend fun postChatMessage(
        @Header("apikey") apiKey: String,
        @Body body: Map<String, String>
    ): Response<Unit>

    @Headers("Accept-Profile: mobile")
    @GET("oppi_leaderboard")
    suspend fun getLeaderboard(
        @Header("apikey") apiKey: String,
        @Query("select") columns: String = "*",
        @Query("order") order: String = "xp.desc"
    ): List<RemoteLeaderboardEntry>

    @Headers("Accept-Profile: mobile")
    @GET("oppi_leaderboard")
    suspend fun findLeaderboardByUser(
        @Header("apikey") apiKey: String,
        @Query("username") usernameFilter: String,
        @Query("select") columns: String = "*"
    ): List<RemoteLeaderboardEntry>

    @Headers("Content-Profile: mobile")
    @POST("oppi_leaderboard")
    suspend fun insertLeaderboard(
        @Header("apikey") apiKey: String,
        @Body body: Map<String, Any>
    ): Response<Unit>

    @Headers("Content-Profile: mobile")
    @PATCH("oppi_leaderboard")
    suspend fun updateLeaderboard(
        @Header("apikey") apiKey: String,
        @Query("id") idFilter: String,
        @Body body: Map<String, Any>
    ): Response<Unit>
}
