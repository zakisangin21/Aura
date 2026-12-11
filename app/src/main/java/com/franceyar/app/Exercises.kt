package com.franceyar.app

import kotlin.random.Random

/** One question in a lesson. */
sealed class Ex {
    abstract val itemId: String

    /** Multiple choice. [frPrompt] is true when the prompt is French (so it can be read aloud). */
    class Pick(
        override val itemId: String,
        val prompt: String,
        val frPrompt: Boolean,
        val label: String,
        val options: List<String>,
        val answer: String
    ) : Ex()

    /** Listen to French and choose what you heard. */
    class Listen(
        override val itemId: String,
        val speak: String,
        val options: List<String>,
        val answer: String
    ) : Ex()

    /** Tap matching French / Persian pairs. */
    class Match(override val itemId: String, val pairs: List<Item>) : Ex()

    /** Build a French sentence from word tiles. */
    class Tiles(
        override val itemId: String,
        val promptFa: String,
        val answer: List<String>,
        val bank: List<String>,
        val fr: String
    ) : Ex()
}

object Gen {

    private fun distractors(pool: List<Item>, item: Item, n: Int, pick: (Item) -> String): List<String> {
        val answer = pick(item)
        return pool.map(pick).filter { it != answer }.distinct().shuffled().take(n)
    }

    private fun optionsFor(pool: List<Item>, item: Item, pick: (Item) -> String): List<String> =
        (distractors(pool, item, 3, pick) + pick(item)).shuffled()

    fun frToFa(item: Item, pool: List<Item>): Ex.Pick = Ex.Pick(
        itemId = item.id,
        prompt = item.fr,
        frPrompt = true,
        label = if (item.phrase) "این جمله یعنی چه؟" else "معنی این واژه چیست؟",
        options = optionsFor(pool, item) { it.fa },
        answer = item.fa
    )

    fun faToFr(item: Item, pool: List<Item>): Ex.Pick = Ex.Pick(
        itemId = item.id,
        prompt = item.fa,
        frPrompt = false,
        label = "به فرانسوی چه می‌شود؟",
        options = optionsFor(pool, item) { it.fr },
        answer = item.fr
    )

    fun listen(item: Item, pool: List<Item>): Ex.Listen = Ex.Listen(
        itemId = item.id,
        speak = item.fr,
        options = optionsFor(pool, item) { it.fr },
        answer = item.fr
    )

    fun tiles(item: Item, pool: List<Item>): Ex.Tiles {
        val answer = item.fr.split(" ")
        val extra = pool
            .filter { it.id != item.id }
            .flatMap { it.fr.split(" ") }
            .filter { it !in answer }
            .distinct()
            .shuffled()
            .take(3)
        return Ex.Tiles(item.id, item.fa, answer, (answer + extra).shuffled(), item.fr)
    }

    fun match(items: List<Item>): Ex.Match = Ex.Match(items.first().id, items)

    /** Builds the exercises for one lesson (about 13–14 questions). */
    fun buildLesson(def: LessonDef): List<Ex> {
        val unit = Course.units[def.unit - 1]
        return if (def.phraseLesson) {
            val pool = unit.phrases
            val a = def.items.map { frToFa(it, pool) }.shuffled()
            val b = def.items.map { tiles(it, pool) }.shuffled()
            val c = def.items.shuffled().take(2).map { listen(it, pool) }
            a + b + c
        } else {
            val pool = unit.vocab
            val a = def.items.map { frToFa(it, pool) }.shuffled()
            val b = def.items.mapIndexed { i, item ->
                if (i % 2 == 0) listen(item, pool) else faToFr(item, pool)
            }.shuffled()
            a + match(def.items.take(5)) + b
        }
    }

    /** A review session built from words the learner already met. */
    fun buildPractice(items: List<Item>): List<Ex> {
        val out = mutableListOf<Ex>()
        for (item in items) {
            if (item.phrase) {
                val samePhrases = Course.units[item.unit - 1].phrases
                out.add(if (Random.nextBoolean()) tiles(item, samePhrases) else frToFa(item, samePhrases))
            } else {
                val pool = Course.units[item.unit - 1].vocab
                out.add(
                    when (Random.nextInt(3)) {
                        0 -> frToFa(item, pool)
                        1 -> faToFr(item, pool)
                        else -> listen(item, pool)
                    }
                )
            }
        }
        out.shuffle()
        val vocab = items.filter { !it.phrase }
        if (vocab.size >= 4) {
            out.add(minOf(out.size, 3), match(vocab.shuffled().take(5)))
        }
        return out
    }
}
