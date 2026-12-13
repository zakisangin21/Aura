package com.franceyar.app

import android.content.Context

/** One thing to learn: a word or a short phrase. */
data class Item(
    val id: String,
    val fr: String,
    val fa: String,
    val phrase: Boolean,
    val unit: Int,
    val day: Int
)

/** One daily part of the course. Every 10th day of a unit is an automatic review day. */
class LessonDef(
    val key: String,
    val day: Int,
    val unit: Int,
    val dayInUnit: Int,
    val title: String,
    val note: String,
    val words: List<Item>,
    val phrases: List<Item>,
    val review: Boolean
)

class CourseUnit(
    val n: Int,
    val title: String,
    val sub: String,
    val emoji: String,
    val level: String,
    val days: List<LessonDef>
) {
    /** All words / phrases taught in this unit (review day excluded). */
    val vocab: List<Item> = days.filter { !it.review }.flatMap { it.words }
    val phrases: List<Item> = days.filter { !it.review }.flatMap { it.phrases }
    val firstDay: Int get() = days.firstOrNull()?.day ?: 0
    val lastDay: Int get() = days.lastOrNull()?.day ?: 0
}

private class DayB(val title: String) {
    var note = ""
    val w = mutableListOf<Pair<String, String>>()
    val p = mutableListOf<Pair<String, String>>()
}

private class UnitB(val n: Int, val title: String, val sub: String, val emoji: String, val level: String) {
    val days = mutableListOf<DayB>()
}

/**
 * The whole course, read once from assets/course.txt.
 *
 * File format (one record per line, fields separated by |):
 *   @unit|n|title|subtitle|emoji|level
 *   @day|title
 *   N|note
 *   W|french|persian
 *   P|french|persian
 */
object Course {
    var units: List<CourseUnit> = emptyList()
        private set
    var lessons: List<LessonDef> = emptyList()
        private set
    var byId: Map<String, Item> = emptyMap()
        private set
    private var unitMap: Map<Int, CourseUnit> = emptyMap()

    fun unit(n: Int): CourseUnit = unitMap[n] ?: units.first()

    fun load(ctx: Context) {
        if (units.isNotEmpty()) return
        val text = ctx.applicationContext.assets.open("course.txt")
            .bufferedReader(Charsets.UTF_8).use { it.readText() }
        parse(text)
    }

    private fun parse(text: String) {
        val unitBs = mutableListOf<UnitB>()
        var cu: UnitB? = null
        var cd: DayB? = null
        for (raw in text.lines()) {
            val line = raw.trimEnd('\r')
            if (line.isBlank()) continue
            val f = line.split("|")
            when (f[0]) {
                "@unit" -> if (f.size >= 6) {
                    val n = f[1].trim().toIntOrNull() ?: continue
                    cu = UnitB(n, f[2].trim(), f[3].trim(), f[4].trim(), f[5].trim())
                    unitBs.add(cu)
                    cd = null
                }
                "@day" -> if (cu != null && f.size >= 2) {
                    cd = DayB(f[1].trim())
                    cu.days.add(cd)
                }
                "N" -> if (cd != null && f.size >= 2) cd.note = f[1].trim()
                "W" -> if (cd != null && f.size >= 3) cd.w.add(f[1].trim() to f[2].trim())
                "P" -> if (cd != null && f.size >= 3) cd.p.add(f[1].trim() to f[2].trim())
            }
        }

        val seenW = HashSet<String>()
        val seenP = HashSet<String>()
        val allLessons = mutableListOf<LessonDef>()
        val unitList = mutableListOf<CourseUnit>()
        var day = 1
        for (ub in unitBs) {
            val defs = mutableListOf<LessonDef>()
            var k = 1
            for (db in ub.days) {
                val d = day++
                // Words or phrases that already appeared earlier in the course are skipped.
                val words = db.w.filter { seenW.add(it.first.lowercase()) }
                    .mapIndexed { i, p -> Item("d${d}w$i", p.first, p.second, false, ub.n, d) }
                val phrases = db.p.filter { seenP.add(it.first.lowercase()) }
                    .mapIndexed { i, p -> Item("d${d}p$i", p.first, p.second, true, ub.n, d) }
                defs.add(LessonDef("d$d", d, ub.n, k++, db.title, db.note, words, phrases, false))
            }
            if (defs.isEmpty()) continue
            val d = day++
            defs.add(
                LessonDef(
                    "d$d", d, ub.n, k, "مرور بخش ${ub.title}", "",
                    defs.flatMap { it.words }, defs.flatMap { it.phrases }, true
                )
            )
            val unit = CourseUnit(ub.n, ub.title, ub.sub, ub.emoji, ub.level, defs)
            unitList.add(unit)
            allLessons.addAll(defs)
        }
        units = unitList
        lessons = allLessons
        unitMap = unitList.associateBy { it.n }
        byId = allLessons.filter { !it.review }
            .flatMap { it.words + it.phrases }
            .associateBy { it.id }
    }

    /** A lesson opens when the one before it is finished. */
    fun isUnlocked(def: LessonDef): Boolean {
        val i = lessons.indexOfFirst { it.key == def.key }
        return i <= 0 || lessons[i - 1].key in Progress.done
    }

    /** The first lesson that isn't finished yet, or null when the whole course is done. */
    fun currentLesson(): LessonDef? = lessons.firstOrNull { it.key !in Progress.done }
}
