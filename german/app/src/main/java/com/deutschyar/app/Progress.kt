package com.deutschyar.app

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate

/** Spaced-repetition record for one word or phrase. */
data class ItemStat(val box: Int, val due: Long, val seen: Int, val wrong: Int)

/** Everything the learner has achieved, kept in memory as Compose state and saved on the phone. */
object Progress {
    const val MAX_HEARTS = 5
    const val REGEN_MS = 20L * 60L * 1000L // one heart back every 20 minutes

    val done = mutableStateListOf<String>()
    val xpByDay = mutableStateMapOf<String, Int>()
    val stats = mutableStateMapOf<String, ItemStat>()
    val doneOn = mutableStateMapOf<String, String>() // lesson key -> date it was first finished

    var hearts by mutableIntStateOf(MAX_HEARTS)
    var heartsStamp by mutableLongStateOf(0L)
    var dailyGoal by mutableIntStateOf(20)
    var totalXp by mutableIntStateOf(0)
    var oneADay by mutableStateOf(false) // optional: only one NEW lesson per calendar day

    // Claude settings (stored separately so they can be left out of backups).
    var apiKey by mutableStateOf("")
    var model by mutableStateOf(DEFAULT_MODEL)

    const val DEFAULT_MODEL = "claude-haiku-5-5"

    private var main: SharedPreferences? = null
    private var secret: SharedPreferences? = null
    private var loaded = false

    private val intervals = longArrayOf(0, 1, 2, 4, 8, 16)

    fun load(ctx: Context) {
        if (loaded) return
        val app = ctx.applicationContext
        main = app.getSharedPreferences("progress", Context.MODE_PRIVATE)
        secret = app.getSharedPreferences("secret", Context.MODE_PRIVATE)
        apiKey = secret?.getString("apiKey", "") ?: ""
        model = secret?.getString("model", DEFAULT_MODEL)?.ifBlank { DEFAULT_MODEL } ?: DEFAULT_MODEL

        val text = main?.getString("data", null)
        if (text != null) {
            try {
                val o = JSONObject(text)
                done.clear()
                o.optJSONArray("done")?.let { a ->
                    for (i in 0 until a.length()) done.add(a.getString(i))
                }
                xpByDay.clear()
                o.optJSONObject("xpByDay")?.let { x ->
                    val keys = x.keys()
                    while (keys.hasNext()) {
                        val k = keys.next()
                        xpByDay[k] = x.getInt(k)
                    }
                }
                stats.clear()
                o.optJSONObject("stats")?.let { s ->
                    val keys = s.keys()
                    while (keys.hasNext()) {
                        val k = keys.next()
                        val a = s.getJSONArray(k)
                        stats[k] = ItemStat(a.getInt(0), a.getLong(1), a.getInt(2), a.getInt(3))
                    }
                }
                doneOn.clear()
                o.optJSONObject("doneOn")?.let { d ->
                    val keys = d.keys()
                    while (keys.hasNext()) {
                        val k = keys.next()
                        doneOn[k] = d.getString(k)
                    }
                }
                oneADay = o.optBoolean("oneADay", false)
                hearts = o.optInt("hearts", MAX_HEARTS).coerceIn(0, MAX_HEARTS)
                heartsStamp = o.optLong("heartsStamp", 0L)
                dailyGoal = o.optInt("dailyGoal", 20)
                totalXp = o.optInt("totalXp", 0)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        loaded = true
        refreshHearts()
    }

    fun save() {
        if (!loaded) return
        try {
            val o = JSONObject()
            o.put("done", JSONArray(done.toList()))
            val x = JSONObject()
            xpByDay.forEach { (k, v) -> x.put(k, v) }
            o.put("xpByDay", x)
            val s = JSONObject()
            stats.forEach { (k, v) ->
                s.put(k, JSONArray(listOf(v.box, v.due, v.seen, v.wrong)))
            }
            o.put("stats", s)
            val dn = JSONObject()
            doneOn.forEach { (k, v) -> dn.put(k, v) }
            o.put("doneOn", dn)
            o.put("oneADay", oneADay)
            o.put("hearts", hearts)
            o.put("heartsStamp", heartsStamp)
            o.put("dailyGoal", dailyGoal)
            o.put("totalXp", totalXp)
            main?.edit()?.putString("data", o.toString())?.apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun saveClaudeSettings(key: String, modelName: String) {
        apiKey = key.trim()
        model = modelName.trim().ifBlank { DEFAULT_MODEL }
        secret?.edit()?.putString("apiKey", apiKey)?.putString("model", model)?.apply()
    }

    fun resetAll() {
        done.clear()
        doneOn.clear()
        xpByDay.clear()
        stats.clear()
        hearts = MAX_HEARTS
        heartsStamp = 0L
        totalXp = 0
        save()
    }

    // ---------------- hearts ----------------

    fun refreshHearts(now: Long = System.currentTimeMillis()) {
        if (hearts >= MAX_HEARTS) return
        val gained = ((now - heartsStamp) / REGEN_MS).toInt()
        if (gained > 0) {
            hearts = minOf(MAX_HEARTS, hearts + gained)
            heartsStamp = if (hearts >= MAX_HEARTS) now else heartsStamp + gained * REGEN_MS
            save()
        }
    }

    fun loseHeart() {
        refreshHearts()
        if (hearts >= MAX_HEARTS) heartsStamp = System.currentTimeMillis()
        hearts = maxOf(0, hearts - 1)
        save()
    }

    fun addHeart() {
        refreshHearts()
        if (hearts < MAX_HEARTS) {
            hearts += 1
            if (hearts >= MAX_HEARTS) heartsStamp = 0L
            save()
        }
    }

    fun msToNextHeart(now: Long): Long =
        if (hearts >= MAX_HEARTS) 0L else maxOf(0L, heartsStamp + REGEN_MS - now)

    // ---------------- XP & streak ----------------

    fun today(): String = LocalDate.now().toString()

    fun xpToday(): Int = xpByDay[today()] ?: 0

    fun addXp(xp: Int) {
        val d = today()
        xpByDay[d] = (xpByDay[d] ?: 0) + xp
        totalXp += xp
    }

    fun streak(): Int {
        var d = LocalDate.now()
        if ((xpByDay[d.toString()] ?: 0) == 0) d = d.minusDays(1)
        var n = 0
        while (n < 3650 && (xpByDay[d.toString()] ?: 0) > 0) {
            n++
            d = d.minusDays(1)
        }
        return n
    }

    /** Lessons finished for the first time today. */
    fun newToday(): Int = doneOn.values.count { it == today() }

    /** With the "one new lesson per day" option on, a new lesson waits for tomorrow once today's is done. */
    fun waitsForTomorrow(def: LessonDef): Boolean =
        oneADay && def.key !in done && newToday() >= 1

    /** Drops saved data that no longer matches the course (for example from an older version of the app). */
    fun prune() {
        stats.keys.filter { Course.byId[it] == null }.forEach { stats.remove(it) }
        done.removeAll { k -> Course.lessons.none { it.key == k } }
        doneOn.keys.filter { k -> k !in done }.forEach { doneOn.remove(it) }
    }

    fun finishLesson(key: String?, xp: Int) {
        if (key != null && key !in done) {
            done.add(key)
            doneOn[key] = today()
        }
        addXp(xp)
        save()
    }

    fun finishPractice(xp: Int) {
        addXp(xp)
        addHeart()
        save()
    }

    // ---------------- spaced repetition ----------------

    fun recordItem(id: String, correct: Boolean) {
        val today = LocalDate.now().toEpochDay()
        val s = stats[id] ?: ItemStat(0, today, 0, 0)
        stats[id] = if (correct) {
            val nb = minOf(5, s.box + 1)
            ItemStat(nb, today + intervals[nb], s.seen + 1, s.wrong)
        } else {
            ItemStat(0, today, s.seen + 1, s.wrong + 1)
        }
    }

    fun dueCount(): Int {
        val today = LocalDate.now().toEpochDay()
        return stats.values.count { it.due <= today }
    }

    /** Words that need review first (weakest and most overdue), topped up with other learned words. */
    fun practiceItems(n: Int): List<Item> {
        val today = LocalDate.now().toEpochDay()
        val due = stats.entries
            .filter { it.value.due <= today }
            .sortedWith(compareBy({ it.value.box }, { it.value.due }))
            .mapNotNull { Course.byId[it.key] }
        val result = due.take(n).toMutableList()
        if (result.size < n) {
            val rest = stats.keys.mapNotNull { Course.byId[it] }.filter { it !in result }.shuffled()
            result.addAll(rest.take(n - result.size))
        }
        return result
    }

    fun weakItems(n: Int): List<Item> =
        stats.entries
            .filter { it.value.wrong > 0 }
            .sortedByDescending { it.value.wrong }
            .mapNotNull { Course.byId[it.key] }
            .take(n)
}
