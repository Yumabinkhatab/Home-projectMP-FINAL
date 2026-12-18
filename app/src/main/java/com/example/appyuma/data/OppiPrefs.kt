package com.example.appyuma.data

import android.content.Context
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object OppiPrefs {

    private const val PREF_NAME = "user_pref"
    const val DAILY_TARGET = 3

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    private fun userKey(context: Context, key: String): String {
        val user = getUsername(context).lowercase(Locale.US)
        return "u_${user}_$key"
    }

    fun isLoggedIn(context: Context): Boolean = prefs(context).getBoolean("isLogin", false)

    fun getUsername(context: Context): String = prefs(context).getString("username", "Pelajar") ?: "Pelajar"

    fun getUserClass(context: Context): String {
        val user = getUsername(context)
        return prefs(context).getString("account_class_$user", "Kelas 11 · Target UTBK")
            ?: "Kelas 11 · Target UTBK"
    }

    fun registerUser(context: Context, username: String, password: String, userClass: String): Boolean {
        val cleanUser = username.trim()
        if (cleanUser.isEmpty() || password.length < 4) return false
        prefs(context).edit()
            .putString("account_pass_$cleanUser", password)
            .putString("account_class_$cleanUser", userClass)
            .putBoolean("isLogin", true)
            .putString("username", cleanUser)
            .putBoolean("tutorial_seen", true)
            .apply()
        ensureDefaults(context)
        return true
    }

    fun loginUser(context: Context, username: String, password: String): Boolean {
        val cleanUser = username.trim()
        if (cleanUser.isEmpty() || password.isEmpty()) return false
        val savedPass = prefs(context).getString("account_pass_$cleanUser", null)
        val valid = if (savedPass != null) savedPass == password else cleanUser == password
        if (!valid) return false
        prefs(context).edit()
            .putBoolean("isLogin", true)
            .putString("username", cleanUser)
            .apply()
        ensureDefaults(context)
        return true
    }

    fun logout(context: Context) {
        prefs(context).edit()
            .putBoolean("isLogin", false)
            .remove("username")
            .apply()
    }

    fun isDiagnosticDone(context: Context): Boolean {
        val user = getUsername(context)
        return prefs(context).getBoolean("diag_done_$user", false)
    }

    fun setDiagnosticDone(context: Context, done: Boolean, level: String = "Menengah") {
        val user = getUsername(context)
        prefs(context).edit()
            .putBoolean("diag_done_$user", done)
            .putString("diag_level_$user", level)
            .apply()
    }

    fun getDiagnosticLevel(context: Context): String {
        val user = getUsername(context)
        return prefs(context).getString("diag_level_$user", "Belum Tes") ?: "Belum Tes"
    }

    fun ensureDefaults(context: Context) {
        val p = prefs(context)
        val seededKey = userKey(context, "oppi_seeded")
        if (!p.getBoolean(seededKey, false)) {
            val starterCompleted = setOf("Bilangan", "Eksponen", "Ide Pokok", "Besaran & Satuan", "Gerak Lurus")
            p.edit()
                .putBoolean(seededKey, true)
                .putInt(userKey(context, "xp"), 120)
                .putInt(userKey(context, "streak"), 3)
                .putString(userKey(context, "last_study_date"), yesterdayKey())
                .putStringSet(userKey(context, "completed_topics"), starterCompleted)
                .putStringSet(userKey(context, "xp_claimed_topics"), starterCompleted)
                .putInt(userKey(context, "acc_Eksponen"), 40)
                .putInt(userKey(context, "acc_Bilangan"), 85)
                .putInt(userKey(context, "acc_Ide Pokok"), 80)
                .putInt(userKey(context, "week_xp_0"), 20)
                .putInt(userKey(context, "week_xp_1"), 40)
                .putInt(userKey(context, "week_xp_2"), 30)
                .putInt(userKey(context, "week_xp_3"), 50)
                .putInt(userKey(context, "week_xp_4"), 25)
                .putInt(userKey(context, "week_xp_5"), 35)
                .putInt(userKey(context, "week_xp_6"), 15)
                .apply()
        }
    }

    fun getXp(context: Context): Int {
        ensureDefaults(context)
        return prefs(context).getInt(userKey(context, "xp"), 0)
    }

    fun addXp(context: Context, amount: Int) {
        if (amount <= 0) return
        ensureDefaults(context)
        val p = prefs(context)
        val todayIndex = getTodayDayIndex()
        val xpKey = userKey(context, "xp")
        val dayKey = userKey(context, "week_xp_$todayIndex")
        val newXp = p.getInt(xpKey, 0) + amount
        val dayXp = p.getInt(dayKey, 0) + amount
        p.edit()
            .putInt(xpKey, newXp)
            .putInt(dayKey, dayXp)
            .apply()
    }

    fun getStreak(context: Context): Int {
        ensureDefaults(context)
        return prefs(context).getInt(userKey(context, "streak"), 1)
    }

    fun getDailyDone(context: Context): Int {
        val p = prefs(context)
        val today = todayKey()
        return if (p.getString(userKey(context, "daily_date"), "") == today) {
            p.getInt(userKey(context, "daily_done"), 0)
        } else {
            0
        }
    }

    fun recordStudyActivity(context: Context, incrementLesson: Boolean = true) {
        ensureDefaults(context)
        val p = prefs(context)
        val today = todayKey()
        val lastDateKey = userKey(context, "last_study_date")
        val streakKey = userKey(context, "streak")
        val dailyDateKey = userKey(context, "daily_date")
        val dailyDoneKey = userKey(context, "daily_done")

        val lastDate = p.getString(lastDateKey, "") ?: ""
        var streak = p.getInt(streakKey, 1)

        if (lastDate != today) {
            streak = when {
                lastDate == yesterdayKey() -> streak + 1
                lastDate.isEmpty() -> maxOf(streak, 1)
                else -> 1
            }
        }

        val currentDone = if (p.getString(dailyDateKey, "") == today) p.getInt(dailyDoneKey, 0) else 0
        val newDone = if (incrementLesson) currentDone + 1 else currentDone

        p.edit()
            .putString(lastDateKey, today)
            .putInt(streakKey, streak)
            .putString(dailyDateKey, today)
            .putInt(dailyDoneKey, newDone)
            .apply()
    }

    fun getWeeklyXp(context: Context): List<Int> {
        ensureDefaults(context)
        val p = prefs(context)
        return (0..6).map { p.getInt(userKey(context, "week_xp_$it"), 0) }
    }

    fun getTodayDayIndex(): Int {
        val day = Calendar.getInstance().get(Calendar.DAY_OF_WEEK)
        return when (day) {
            Calendar.MONDAY -> 0
            Calendar.TUESDAY -> 1
            Calendar.WEDNESDAY -> 2
            Calendar.THURSDAY -> 3
            Calendar.FRIDAY -> 4
            Calendar.SATURDAY -> 5
            else -> 6
        }
    }

    fun getCompletedTopics(context: Context): MutableSet<String> {
        ensureDefaults(context)
        return prefs(context).getStringSet(userKey(context, "completed_topics"), emptySet())?.toMutableSet()
            ?: mutableSetOf()
    }

    fun markTopicCompleted(context: Context, topicTitle: String) {
        if (!OppiData.isPetaTopic(topicTitle)) return
        val set = getCompletedTopics(context)
        set.add(topicTitle)
        prefs(context).edit().putStringSet(userKey(context, "completed_topics"), set).apply()
    }

    fun isTopicXpClaimed(context: Context, topicTitle: String): Boolean {
        ensureDefaults(context)
        val set = prefs(context).getStringSet(userKey(context, "xp_claimed_topics"), emptySet()) ?: emptySet()
        return set.contains(topicTitle)
    }

    fun markTopicXpClaimed(context: Context, topicTitle: String) {
        ensureDefaults(context)
        val key = userKey(context, "xp_claimed_topics")
        val set = prefs(context).getStringSet(key, emptySet())?.toMutableSet() ?: mutableSetOf()
        set.add(topicTitle)
        prefs(context).edit().putStringSet(key, set).apply()
    }

    fun getTopicStatus(context: Context, subject: String, topicTitle: String): String {
        val completed = getCompletedTopics(context)
        if (completed.contains(topicTitle)) return "Selesai"
        val list = OppiData.topicsBySubject[subject].orEmpty()
        val firstIncomplete = list.firstOrNull { !completed.contains(it.title) }
        return if (firstIncomplete?.title == topicTitle) "Sedang belajar" else "Terkunci"
    }

    fun getNextActiveTopic(context: Context): TopicItem {
        val completed = getCompletedTopics(context)
        for (subject in OppiData.subjects) {
            val next = OppiData.topicsBySubject[subject].orEmpty().firstOrNull { !completed.contains(it.title) }
            if (next != null) return next
        }
        return OppiData.allTopics().first()
    }

    fun saveTopicAccuracy(context: Context, topicTitle: String, percent: Int) {
        prefs(context).edit().putInt(userKey(context, "acc_$topicTitle"), percent).apply()
    }

    fun getTopicAccuracy(context: Context, topicTitle: String): Int {
        ensureDefaults(context)
        return prefs(context).getInt(userKey(context, "acc_$topicTitle"), -1)
    }

    fun getSubjectMastery(context: Context, subject: String): Int {
        val topics = OppiData.topicsBySubject[subject].orEmpty()
        if (topics.isEmpty()) return 0
        val completed = getCompletedTopics(context)
        var totalScore = 0
        for (t in topics) {
            val acc = getTopicAccuracy(context, t.title)
            totalScore += when {
                acc >= 0 -> acc
                completed.contains(t.title) -> 80
                else -> 0
            }
        }
        return (totalScore / topics.size).coerceIn(0, 100)
    }

    fun getRemedialSuggestion(context: Context): Pair<String, TopicItem> {
        ensureDefaults(context)
        val topics = OppiData.allTopics()
        var lowestTopic: TopicItem? = null
        var lowestAcc = 80
        for (t in topics) {
            val acc = getTopicAccuracy(context, t.title)
            if (acc in 0 until lowestAcc) {
                lowestAcc = acc
                lowestTopic = t
            }
        }
        return if (lowestTopic != null) {
            "Ulangi topik ${lowestTopic.title}, akurasi $lowestAcc%" to lowestTopic
        } else {
            val next = getNextActiveTopic(context)
            "Lanjutkan topik ${next.title} (${next.subject}) selama 5 menit hari ini!" to next
        }
    }

    fun getBadges(context: Context): List<BadgeItem> {
        val xp = getXp(context)
        val streak = getStreak(context)
        val completedCount = getCompletedTopics(context).size
        val dailyDone = getDailyDone(context)
        val diagDone = isDiagnosticDone(context)
        return listOf(
            BadgeItem("🎯", "Langkah Awal", "Selesaikan Tes Awal", diagDone),
            BadgeItem("🔥", "Streak Aktif", "Capai 3+ hari streak", streak >= 3),
            BadgeItem("🏅", "Konsisten", "Tantangan 5 hari berturut-turut", streak >= 5),
            BadgeItem("⚡", "Pemburu XP", "Kumpulkan 150+ XP", xp >= 150),
            BadgeItem("🏆", "Penjelajah Peta", "Selesaikan 6+ topik", completedCount >= 6),
            BadgeItem("🌟", "Target Harian", "Selesaikan 3 sesi hari ini", dailyDone >= DAILY_TARGET)
        )
    }

    fun getSavedModules(context: Context): MutableSet<String> =
        prefs(context).getStringSet(userKey(context, "saved_modules"), emptySet())?.toMutableSet() ?: mutableSetOf()

    fun isModuleSaved(context: Context, title: String): Boolean =
        getSavedModules(context).contains(title)

    fun toggleSavedModule(context: Context, title: String): Boolean {
        val set = getSavedModules(context)
        val nowSaved = if (set.contains(title)) {
            set.remove(title)
            false
        } else {
            set.add(title)
            true
        }
        prefs(context).edit().putStringSet(userKey(context, "saved_modules"), set).apply()
        return nowSaved
    }

    fun isOfflineMode(context: Context): Boolean = prefs(context).getBoolean("offline_mode", false)

    fun setOfflineMode(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean("offline_mode", enabled).apply()
    }

    fun isReminderEnabled(context: Context): Boolean = prefs(context).getBoolean("reminder_enabled", false)

    fun setReminderEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean("reminder_enabled", enabled).apply()
    }

    fun getReminderHour(context: Context): Int = prefs(context).getInt("reminder_hour", 19)

    fun getReminderMinute(context: Context): Int = prefs(context).getInt("reminder_minute", 0)

    fun setReminderTime(context: Context, hour: Int, minute: Int) {
        prefs(context).edit()
            .putInt("reminder_hour", hour)
            .putInt("reminder_minute", minute)
            .apply()
    }

    private fun todayKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    private fun yesterdayKey(): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -1)
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
    }
}
