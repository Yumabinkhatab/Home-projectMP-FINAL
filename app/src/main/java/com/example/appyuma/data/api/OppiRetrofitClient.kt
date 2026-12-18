package com.example.appyuma.data.api

import android.content.Context
import com.example.appyuma.data.OppiPrefs
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object OppiRetrofitClient {
    const val BASE_URL = "https://piaztuligvtmcbwecitu.supabase.co/rest/v1/"
    const val API_KEY = "sb_publishable_nhAVDLy7IY9Zc7yPqDzXIA_LsleOaO9"

    val service: OppiApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(OppiApiService::class.java)
    }

    suspend fun syncCurrentUserLeaderboard(context: Context): Boolean {
        if (OppiPrefs.isOfflineMode(context)) return false
        val username = OppiPrefs.getUsername(context)
        val xp = OppiPrefs.getXp(context)
        val streak = OppiPrefs.getStreak(context)
        val existing = service.findLeaderboardByUser(API_KEY, "eq.$username")
        val payload = mapOf<String, Any>(
            "username" to username,
            "xp" to xp,
            "streak" to streak
        )
        val resp = if (existing.isNotEmpty()) {
            service.updateLeaderboard(API_KEY, "eq.${existing.first().id}", payload)
        } else {
            service.insertLeaderboard(API_KEY, payload)
        }
        return resp.isSuccessful
    }
}
