package com.deutschyar.app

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
        label = "به آلمانی چه می‌شود؟",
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

    /** One random exercise for a word or phrase the learner already met. */
    fun single(item: Item): Ex {
        val unit = Course.unit(item.unit)
        return if (item.phrase) {
            val pool = unit.phrases
            if (Random.nextBoolean()) tiles(item, pool) else frToFa(item, pool)
        } else {
            val pool = unit.vocab
            when (Random.nextInt(3)) {
                0 -> frToFa(item, pool)
                1 -> faToFr(item, pool)
                else -> listen(item, pool)
            }
        }
    }

    /** Builds one daily lesson (about 16 questions plus up to 3 review questions). */
    fun buildLesson(def: LessonDef): List<Ex> {
        if (def.review) return buildReviewDay(def)
        val unit = Course.unit(def.unit)
        val vp = unit.vocab
        val pp = unit.phrases
        val w = def.words
        val p = def.phrases
        val out = mutableListOf<Ex>()

        out.addAll(w.map { frToFa(it, vp) }.shuffled())
        if (w.size >= 4) out.add(match(w.shuffled().take(5)))
        out.addAll(w.shuffled().take(4).mapIndexed { i, item ->
            if (i % 2 == 0) listen(item, vp) else faToFr(item, vp)
        })
        out.addAll(p.map { tiles(it, pp) }.shuffled())
        if (p.isNotEmpty()) out.add(listen(p.random(), pp))

        // A few questions from earlier days keep old words fresh.
        Progress.practiceItems(8)
            .filter { it.day != def.day }
            .take(3)
            .forEach { out.add(single(it)) }
        return out
    }

    /** Every 10th day: a mixed review of the whole unit. */
    private fun buildReviewDay(def: LessonDef): List<Ex> {
        val unit = Course.unit(def.unit)
        val vp = unit.vocab
        val pp = unit.phrases
        val words = vp.shuffled().take(10)
        val phrases = pp.shuffled().take(4)
        val out = mutableListOf<Ex>()
        out.addAll(words.take(5).map { frToFa(it, vp) })
        out.addAll(words.drop(5).mapIndexed { i, item ->
            if (i % 2 == 0) listen(item, vp) else faToFr(item, vp)
        })
        out.shuffle()
        if (words.size >= 4) out.add(minOf(out.size, 4), match(words.shuffled().take(5)))
        out.addAll(phrases.map { tiles(it, pp) })
        return out
    }

    /** A review session built from words the learner already met. */
    fun buildPractice(items: List<Item>): List<Ex> {
        val out = items.map { single(it) }.toMutableList()
        out.shuffle()
        val vocab = items.filter { !it.phrase }
        if (vocab.size >= 4) {
            out.add(minOf(out.size, 3), match(vocab.shuffled().take(5)))
        }
        return out
    }
}
