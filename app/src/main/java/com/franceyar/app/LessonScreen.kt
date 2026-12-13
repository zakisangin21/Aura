@file:OptIn(ExperimentalLayoutApi::class)

package com.franceyar.app

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** One run through a lesson or a review session. */
class Session(
    val title: String,
    exercises: List<Ex>,
    val lessonKey: String?,
    val practice: Boolean,
    val def: LessonDef? = null
) {
    val queue = mutableStateListOf<Ex>().also { it.addAll(exercises) }
    val total = exercises.size
    var index by mutableIntStateOf(0)
    var correct by mutableIntStateOf(0)
    var mistakes by mutableIntStateOf(0)
    var finished by mutableStateOf(false)
    var outOfHearts by mutableStateOf(false)
    var intro by mutableStateOf(def != null && !def.review)
    var xpEarned by mutableIntStateOf(0)
    val retried = HashSet<Ex>()
}

private fun questionText(ex: Ex): String = when (ex) {
    is Ex.Pick -> "سؤال: «${ex.prompt}» — ${ex.label}"
    is Ex.Listen -> "جمله یا واژه‌ی فرانسوی «${ex.speak}» را شنیدم و باید آن را از بین گزینه‌ها پیدا می‌کردم."
    is Ex.Tiles -> "جمله‌ی فارسی «${ex.promptFa}» را باید با چیدن کلمه‌ها به فرانسوی می‌ساختم."
    is Ex.Match -> ""
}

private fun correctText(ex: Ex): String = when (ex) {
    is Ex.Pick -> ex.answer
    is Ex.Listen -> ex.answer
    is Ex.Tiles -> ex.fr
    is Ex.Match -> ""
}

@Composable
fun LessonScreen(s: Session, speaker: Speaker, onExit: () -> Unit) {
    var confirmExit by remember { mutableStateOf(false) }
    BackHandler {
        if (s.finished || s.outOfHearts || s.intro) onExit() else confirmExit = true
    }

    if (s.outOfHearts) {
        OutOfHeartsView(onExit)
    } else if (s.finished) {
        FinishedView(s, onExit)
    } else if (s.intro && s.def != null) {
        IntroView(s.def, speaker, onStart = { s.intro = false }, onClose = onExit)
    } else {
        ExerciseHost(s, speaker, onClose = { confirmExit = true })
    }

    if (confirmExit) {
        AlertDialog(
            onDismissRequest = { confirmExit = false },
            title = { Text("از درس خارج می‌شوی؟") },
            text = { Text("پیشرفت این درس ذخیره نمی‌شود.") },
            confirmButton = { TextButton(onClick = { confirmExit = false; onExit() }) { Text("خروج", color = BadColor) } },
            dismissButton = { TextButton(onClick = { confirmExit = false }) { Text("ادامه‌ی درس") } }
        )
    }
}

@Composable
private fun ExerciseHost(s: Session, speaker: Speaker, onClose: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val scope = rememberCoroutineScope()
    val ex = s.queue[s.index]

    var answer by remember(s.index) { mutableStateOf<String?>(null) }
    var graded by remember(s.index) { mutableStateOf<Boolean?>(null) }
    val matchWrong = remember(s.index) { mutableStateListOf<String>() }

    var explainOpen by remember { mutableStateOf(false) }
    var explainLoading by remember { mutableStateOf(false) }
    var explainText by remember { mutableStateOf("") }

    fun grade(correct: Boolean, record: Boolean = true) {
        val first = ex !in s.retried
        graded = correct
        if (correct) {
            s.correct++
            if (record && first) Progress.recordItem(ex.itemId, true)
        } else {
            s.mistakes++
            if (record && first) Progress.recordItem(ex.itemId, false)
            if (!s.practice) Progress.loseHeart()
            if (s.retried.add(ex)) s.queue.add(ex)
        }
    }

    fun finishSession() {
        val xp = if (s.practice) 5 else 10 + (if (s.mistakes == 0) 5 else 0)
        s.xpEarned = xp
        if (s.practice) Progress.finishPractice(xp) else Progress.finishLesson(s.lessonKey, xp)
        s.finished = true
    }

    fun next() {
        if (!s.practice && Progress.hearts <= 0 && graded == false) {
            s.outOfHearts = true
            return
        }
        if (s.index >= s.queue.lastIndex) finishSession() else s.index++
    }

    Scaffold(
        containerColor = colors.background,
        topBar = {
            Row(
                Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "✕",
                    fontSize = 22.sp,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.clip(CircleShape).clickable(onClick = onClose).padding(8.dp)
                )
                LinearProgressIndicator(
                    progress = { (s.correct.toFloat() / s.total).coerceIn(0f, 1f) },
                    modifier = Modifier.weight(1f).height(12.dp).clip(RoundedCornerShape(6.dp)),
                    color = GoodColor,
                    trackColor = colors.surfaceVariant
                )
                if (!s.practice) {
                    Text(
                        "❤️ ${Progress.hearts.fa()}",
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(start = 12.dp, end = 4.dp)
                    )
                }
            }
        },
        bottomBar = {
            BottomPanel(
                ex = ex,
                graded = graded,
                canCheck = answer != null,
                onCheck = {
                    val a = answer
                    if (a != null) grade(a == if (ex is Ex.Tiles) ex.answer.joinToString(" ") else correctText(ex))
                },
                onNext = { next() },
                onExplain = {
                    explainOpen = true
                    explainLoading = true
                    explainText = ""
                    val prompt = questionText(ex) + "\nپاسخ من: «${answer ?: ""}»\nپاسخ درست: «${correctText(ex)}»\n" +
                        "چرا پاسخ من اشتباه بود؟ لطفاً کوتاه توضیح بده."
                    scope.launch {
                        val r = Claude.ask(Claude.EXPLAIN_SYSTEM, listOf("user" to prompt))
                        explainLoading = false
                        explainText = r.getOrElse { it.message ?: "خطا" }
                    }
                }
            )
        }
    ) { pad ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(pad)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            when (ex) {
                is Ex.Pick -> PickView(ex, speaker, answer, graded, onAnswer = { answer = it })
                is Ex.Listen -> ListenView(
                    ex, speaker, answer, graded,
                    onAnswer = { answer = it },
                    onSkip = { grade(true, record = false) }
                )
                is Ex.Tiles -> TilesView(ex, speaker, graded, onAnswer = { answer = it })
                is Ex.Match -> MatchView(
                    ex, speaker,
                    onWrong = { item ->
                        if (item.id !in matchWrong) matchWrong.add(item.id)
                        Progress.recordItem(item.id, false)
                        s.mistakes++
                        if (!s.practice) {
                            Progress.loseHeart()
                            if (Progress.hearts <= 0) s.outOfHearts = true
                        }
                    },
                    onFinished = {
                        ex.pairs.forEach { if (it.id !in matchWrong) Progress.recordItem(it.id, true) }
                        graded = true
                        s.correct++
                    }
                )
            }
            Spacer(Modifier.height(24.dp))
        }
    }

    if (explainOpen) {
        AlertDialog(
            onDismissRequest = { explainOpen = false },
            title = { Text("توضیح Claude 🤖") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    if (explainLoading) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.size(12.dp))
                            Text("در حال نوشتن…")
                        }
                    } else {
                        Text(explainText, style = MaterialTheme.typography.bodyLarge.auto())
                    }
                }
            },
            confirmButton = { TextButton(onClick = { explainOpen = false }) { Text("باشه") } }
        )
    }
}

// ---------------------------------------------------------------------
//  Bottom panel: check / feedback / continue
// ---------------------------------------------------------------------

@Composable
private fun BottomPanel(
    ex: Ex,
    graded: Boolean?,
    canCheck: Boolean,
    onCheck: () -> Unit,
    onNext: () -> Unit,
    onExplain: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val bg = when (graded) {
        true -> GoodColor.copy(alpha = 0.16f)
        false -> BadColor.copy(alpha = 0.14f)
        null -> colors.background
    }
    Surface(color = colors.surface) {
        Column(
            Modifier
                .fillMaxWidth()
                .background(bg)
                .navigationBarsPadding()
                .padding(16.dp)
        ) {
            if (graded == true) {
                Text("آفرین! درست بود 🎉", color = GoodColor, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(Modifier.height(10.dp))
            } else if (graded == false) {
                Text("پاسخ درست:", color = BadColor, fontWeight = FontWeight.Bold)
                Text(
                    correctText(ex),
                    style = MaterialTheme.typography.titleMedium.auto(),
                    color = BadColor,
                    modifier = Modifier.padding(top = 2.dp)
                )
                if (Progress.apiKey.isNotBlank()) {
                    TextButton(onClick = onExplain) { Text("🤖 توضیح بده (Claude)") }
                }
                Spacer(Modifier.height(6.dp))
            }

            val showCheck = graded == null && ex !is Ex.Match
            val showNext = graded != null
            if (showCheck) {
                Button(
                    onClick = onCheck,
                    enabled = canCheck,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(14.dp)
                ) { Text("بررسی", fontSize = 17.sp, fontWeight = FontWeight.Bold) }
            } else if (showNext) {
                Button(
                    onClick = onNext,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (graded == true) GoodColor else BadColor,
                        contentColor = Color.White
                    )
                ) { Text("ادامه", fontSize = 17.sp, fontWeight = FontWeight.Bold) }
            } else {
                Spacer(Modifier.height(52.dp))
            }
        }
    }
}

// ---------------------------------------------------------------------
//  Exercise views
// ---------------------------------------------------------------------

@Composable
private fun SpeakButton(speaker: Speaker, text: String, big: Boolean = false) {
    val colors = MaterialTheme.colorScheme
    val size = if (big) 84.dp else 44.dp
    Box(
        Modifier
            .size(size)
            .clip(CircleShape)
            .background(colors.primaryContainer)
            .clickable { speaker.speak(text) },
        contentAlignment = Alignment.Center
    ) {
        Text("🔊", fontSize = if (big) 36.sp else 20.sp)
    }
}

@Composable
private fun OptionButton(
    text: String,
    selected: Boolean,
    isAnswer: Boolean,
    graded: Boolean?,
    french: Boolean,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(14.dp)
    val locked = graded != null
    val bg = when {
        locked && isAnswer -> GoodColor.copy(alpha = 0.16f)
        locked && selected -> BadColor.copy(alpha = 0.16f)
        selected -> colors.primaryContainer
        else -> colors.surface
    }
    val border = when {
        locked && isAnswer -> GoodColor
        locked && selected -> BadColor
        selected -> colors.primary
        else -> colors.outline
    }
    Box(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp)
            .clip(shape)
            .background(bg)
            .border(1.5.dp, border, shape)
            .clickable(enabled = !locked, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 16.dp)
    ) {
        Text(
            text,
            style = if (french) MaterialTheme.typography.titleMedium.auto() else MaterialTheme.typography.titleMedium,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun PickView(ex: Ex.Pick, speaker: Speaker, answer: String?, graded: Boolean?, onAnswer: (String) -> Unit) {
    val colors = MaterialTheme.colorScheme
    LaunchedEffect(ex) {
        if (ex.frPrompt) {
            delay(250)
            speaker.speak(ex.prompt)
        }
    }
    Text(ex.label, style = MaterialTheme.typography.titleMedium, color = colors.onSurfaceVariant)
    Spacer(Modifier.height(18.dp))
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (ex.frPrompt) {
            SpeakButton(speaker, ex.prompt)
            Spacer(Modifier.size(12.dp))
        }
        Text(
            ex.prompt,
            style = MaterialTheme.typography.headlineSmall.auto(),
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f)
        )
    }
    Spacer(Modifier.height(24.dp))
    ex.options.forEach { opt ->
        OptionButton(
            text = opt,
            selected = answer == opt,
            isAnswer = opt == ex.answer,
            graded = graded,
            french = !ex.frPrompt,
            onClick = { onAnswer(opt) }
        )
    }
}

@Composable
private fun ListenView(
    ex: Ex.Listen,
    speaker: Speaker,
    answer: String?,
    graded: Boolean?,
    onAnswer: (String) -> Unit,
    onSkip: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    LaunchedEffect(ex) {
        delay(300)
        speaker.speak(ex.speak)
    }
    Text("آنچه می‌شنوی را انتخاب کن", style = MaterialTheme.typography.titleMedium, color = colors.onSurfaceVariant)
    Spacer(Modifier.height(24.dp))
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        SpeakButton(speaker, ex.speak, big = true)
    }
    Spacer(Modifier.height(24.dp))
    ex.options.forEach { opt ->
        OptionButton(
            text = opt,
            selected = answer == opt,
            isAnswer = opt == ex.answer,
            graded = graded,
            french = true,
            onClick = { onAnswer(opt) }
        )
    }
    if (graded == null) {
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            TextButton(onClick = onSkip) {
                Text(
                    if (speaker.ready) "الان نمی‌توانم گوش بدهم" else "صدای فرانسوی روی گوشی فعال نیست — رد کن",
                    color = colors.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun Chip(text: String, enabled: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(12.dp)
    Box(
        Modifier
            .clip(shape)
            .background(colors.surface)
            .border(1.5.dp, colors.outline, shape)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Text(text, fontSize = 18.sp, style = MaterialTheme.typography.titleMedium.auto())
    }
}

@Composable
private fun TilesView(ex: Ex.Tiles, speaker: Speaker, graded: Boolean?, onAnswer: (String?) -> Unit) {
    val colors = MaterialTheme.colorScheme
    var picked by remember(ex) { mutableStateOf(listOf<Int>()) }
    fun publish(list: List<Int>) {
        picked = list
        onAnswer(if (list.isEmpty()) null else list.joinToString(" ") { ex.bank[it] })
    }
    val locked = graded != null

    Text("این جمله را به فرانسوی بساز", style = MaterialTheme.typography.titleMedium, color = colors.onSurfaceVariant)
    Spacer(Modifier.height(16.dp))
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            ex.promptFa,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f)
        )
        if (locked) {
            Spacer(Modifier.size(8.dp))
            SpeakButton(speaker, ex.fr)
        }
    }
    Spacer(Modifier.height(20.dp))

    // French is built left → right.
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Column(Modifier.fillMaxWidth()) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 92.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.surfaceVariant.copy(alpha = 0.5f))
                    .padding(10.dp)
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    picked.forEach { idx ->
                        Chip(ex.bank[idx], enabled = !locked) { publish(picked - idx) }
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ex.bank.forEachIndexed { idx, w ->
                    if (idx in picked) {
                        // keep the empty slot so tiles don't jump around
                        Box(
                            Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(colors.surfaceVariant.copy(alpha = 0.6f))
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                        ) { Text(w, fontSize = 18.sp, color = Color.Transparent) }
                    } else {
                        Chip(w, enabled = !locked) { publish(picked + idx) }
                    }
                }
            }
        }
    }
}

@Composable
private fun MatchView(ex: Ex.Match, speaker: Speaker, onWrong: (Item) -> Unit, onFinished: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val left = remember(ex) { ex.pairs.shuffled() }
    val right = remember(ex) { ex.pairs.shuffled() }
    var selL by remember(ex) { mutableStateOf<String?>(null) }
    var selR by remember(ex) { mutableStateOf<String?>(null) }
    val matched = remember(ex) { mutableStateListOf<String>() }
    var flash by remember(ex) { mutableStateOf<Pair<String, String>?>(null) }

    LaunchedEffect(flash) {
        if (flash != null) {
            delay(500)
            flash = null
        }
    }

    fun evaluate(l: String, r: String) {
        if (l == r) {
            matched.add(l)
            ex.pairs.firstOrNull { it.id == l }?.let { speaker.speak(it.fr) }
            if (matched.size == ex.pairs.size) onFinished()
        } else {
            flash = l to r
            ex.pairs.firstOrNull { it.id == l }?.let { onWrong(it) }
        }
        selL = null
        selR = null
    }

    Text("جفت‌ها را پیدا کن", style = MaterialTheme.typography.titleMedium, color = colors.onSurfaceVariant)
    Spacer(Modifier.height(16.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            left.forEach { item ->
                MatchCell(
                    text = item.fr,
                    french = true,
                    matched = item.id in matched,
                    selected = selL == item.id,
                    wrong = flash?.first == item.id,
                    onClick = {
                        speaker.speak(item.fr)
                        selL = item.id
                        val r = selR
                        if (r != null) evaluate(item.id, r)
                    }
                )
            }
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            right.forEach { item ->
                MatchCell(
                    text = item.fa,
                    french = false,
                    matched = item.id in matched,
                    selected = selR == item.id,
                    wrong = flash?.second == item.id,
                    onClick = {
                        selR = item.id
                        val l = selL
                        if (l != null) evaluate(l, item.id)
                    }
                )
            }
        }
    }
}

@Composable
private fun MatchCell(
    text: String,
    french: Boolean,
    matched: Boolean,
    selected: Boolean,
    wrong: Boolean,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(14.dp)
    val bg = when {
        matched -> GoodColor.copy(alpha = 0.12f)
        wrong -> BadColor.copy(alpha = 0.16f)
        selected -> colors.primaryContainer
        else -> colors.surface
    }
    val border = when {
        matched -> GoodColor.copy(alpha = 0.4f)
        wrong -> BadColor
        selected -> colors.primary
        else -> colors.outline
    }
    Box(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp)
            .clip(shape)
            .background(bg)
            .border(1.5.dp, border, shape)
            .clickable(enabled = !matched, onClick = onClick)
            .padding(10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text,
            textAlign = TextAlign.Center,
            style = if (french) MaterialTheme.typography.bodyLarge.auto() else MaterialTheme.typography.bodyLarge,
            color = if (matched) colors.onSurfaceVariant.copy(alpha = 0.5f) else colors.onSurface
        )
    }
}

// ---------------------------------------------------------------------
//  End screens
// ---------------------------------------------------------------------

@Composable
private fun FinishedView(s: Session, onExit: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val goalReached = Progress.xpToday() >= Progress.dailyGoal
    Scaffold(containerColor = colors.background) { pad ->
        Column(
            Modifier.fillMaxSize().padding(pad).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("🎉", fontSize = 72.sp)
            Spacer(Modifier.height(8.dp))
            Text(
                if (s.practice) "تمرین تمام شد!" else "درس تمام شد!",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(24.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatBox("⭐ امتیاز", "+${s.xpEarned.fa()}", GoldColor, Modifier.weight(1f))
                val acc = if (s.mistakes + s.total == 0) 100 else (s.total * 100) / (s.total + s.mistakes)
                StatBox("🎯 دقت", "${acc.fa()}٪", GoodColor, Modifier.weight(1f))
                StatBox("🔥 روز پیاپی", Progress.streak().fa(), BadColor, Modifier.weight(1f))
            }
            Spacer(Modifier.height(16.dp))
            if (goalReached) {
                Text("هدف امروزت را کامل کردی! 🏆", color = GoodColor, fontWeight = FontWeight.Bold)
            } else {
                Text(
                    "تا هدف امروز ${(Progress.dailyGoal - Progress.xpToday()).fa()} امتیاز مانده",
                    color = colors.onSurfaceVariant
                )
            }
            if (s.practice) {
                Spacer(Modifier.height(6.dp))
                Text(
                    "قلب‌های تو: ${Progress.hearts.fa()} از ${Progress.MAX_HEARTS.fa()} ❤️",
                    color = colors.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(32.dp))
            Button(
                onClick = onExit,
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(14.dp)
            ) { Text("ادامه", fontSize = 17.sp, fontWeight = FontWeight.Bold) }
        }
    }
}

@Composable
private fun StatBox(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier
            .clip(RoundedCornerShape(14.dp))
            .background(colors.surface)
            .border(1.5.dp, color.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
            .padding(vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = color)
        Text(label, fontSize = 12.sp, color = colors.onSurfaceVariant)
    }
}

@Composable
private fun OutOfHeartsView(onExit: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    var now by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = System.currentTimeMillis()
            Progress.refreshHearts(now)
            delay(1000)
        }
    }
    Scaffold(containerColor = colors.background) { pad ->
        Column(
            Modifier.fillMaxSize().padding(pad).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("💔", fontSize = 72.sp)
            Spacer(Modifier.height(8.dp))
            Text("قلب‌هایت تمام شد", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))
            Text(
                "هر ${(Progress.REGEN_MS / 60000).toInt().fa()} دقیقه یک قلب برمی‌گردد.\nمی‌توانی هم با «تمرین» قلب بگیری.",
                textAlign = TextAlign.Center,
                color = colors.onSurfaceVariant
            )
            Spacer(Modifier.height(12.dp))
            Text(
                "قلب بعدی تا " + formatCountdown(Progress.msToNextHeart(now)),
                fontWeight = FontWeight.Bold,
                color = colors.primary
            )
            Spacer(Modifier.height(32.dp))
            OutlinedButton(
                onClick = onExit,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp)
            ) { Text("برگشت") }
        }
    }
}

// ---------------------------------------------------------------------
//  Intro page: today's note and the new words
// ---------------------------------------------------------------------

@Composable
private fun IntroView(def: LessonDef, speaker: Speaker, onStart: () -> Unit, onClose: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val unit = Course.unit(def.unit)
    Scaffold(
        containerColor = colors.background,
        topBar = {
            Row(
                Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "✕",
                    fontSize = 22.sp,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.clip(CircleShape).clickable(onClick = onClose).padding(8.dp)
                )
                Text(
                    "روز ${def.day.fa()} · ${unit.level}",
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
        },
        bottomBar = {
            Surface(color = colors.surface) {
                Box(Modifier.fillMaxWidth().navigationBarsPadding().padding(16.dp)) {
                    Button(
                        onClick = onStart,
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) { Text("شروع تمرین", fontSize = 17.sp, fontWeight = FontWeight.Bold) }
                }
            }
        }
    ) { pad ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(pad)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(def.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            if (def.note.isNotBlank()) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(colors.primaryContainer)
                        .padding(16.dp)
                ) {
                    Text("💡 نکته‌ی امروز", fontWeight = FontWeight.Bold, color = colors.onPrimaryContainer)
                    Spacer(Modifier.height(6.dp))
                    Text(def.note, color = colors.onPrimaryContainer, style = MaterialTheme.typography.bodyLarge)
                }
            }
            if (def.words.isNotEmpty()) {
                Text("واژه‌های امروز", fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 4.dp))
                def.words.forEach { IntroRow(it, speaker) }
            }
            if (def.phrases.isNotEmpty()) {
                Text("جمله‌های امروز", fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 4.dp))
                def.phrases.forEach { IntroRow(it, speaker) }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun IntroRow(item: Item, speaker: Speaker) {
    val colors = MaterialTheme.colorScheme
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(colors.surface)
            .clickable { speaker.speak(item.fr) }
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("🔊", fontSize = 20.sp)
        Spacer(Modifier.size(12.dp))
        Column(Modifier.weight(1f)) {
            Text(item.fr, style = MaterialTheme.typography.titleMedium.auto(), fontWeight = FontWeight.SemiBold)
            Text(item.fa, color = colors.onSurfaceVariant, fontSize = 14.sp)
        }
    }
}
