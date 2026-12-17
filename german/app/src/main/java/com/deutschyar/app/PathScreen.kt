package com.deutschyar.app

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun StatsBar() {
    val colors = MaterialTheme.colorScheme
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = System.currentTimeMillis()
            Progress.refreshHearts(now)
            delay(1000)
        }
    }
    val goalDone = Progress.xpToday() >= Progress.dailyGoal
    Row(
        Modifier
            .fillMaxWidth()
            .background(colors.surface)
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("🔥 ${Progress.streak().fa()}", fontWeight = FontWeight.Bold, fontSize = 17.sp)
        Text(
            "⭐ ${Progress.xpToday().fa()}/${Progress.dailyGoal.fa()}" + if (goalDone) " ✓" else "",
            fontWeight = FontWeight.Bold,
            fontSize = 17.sp,
            color = if (goalDone) GoodColor else colors.onSurface
        )
        val extra = if (Progress.hearts < Progress.MAX_HEARTS)
            "  " + formatCountdown(Progress.msToNextHeart(now)) else ""
        Text("❤️ ${Progress.hearts.fa()}$extra", fontWeight = FontWeight.Bold, fontSize = 17.sp)
    }
}

/** Left/right wobble that gives the map its winding shape (index = day in unit, 1..10). */
private val wobble = listOf(0, 44, 70, 44, 0, -44, -70, -44, 0, 0)

@Composable
fun PathScreen(onStart: (LessonDef) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val ctx = LocalContext.current
    var selected by remember { mutableStateOf<LessonDef?>(null) }
    val current = Course.currentLesson()
    val listState = rememberLazyListState()

    // Open the map at the day the learner is up to.
    LaunchedEffect(Unit) {
        if (current != null) {
            var idx = 0
            for (u in Course.units) {
                if (u.n == current.unit) {
                    idx += 1 + u.days.indexOfFirst { it.key == current.key }
                    break
                }
                idx += 1 + u.days.size
            }
            listState.scrollToItem(maxOf(0, idx - 1))
        }
    }

    Column(Modifier.fillMaxSize()) {
        StatsBar()
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Course.units.forEach { u ->
                val color = UnitColors[(u.n - 1) % UnitColors.size]
                item(key = "header${u.n}") { UnitHeader(u, color) }
                items(u.days, key = { it.key }) { def ->
                    // 0 locked, 1 available, 2 finished, 3 waits for tomorrow
                    val state = when {
                        def.key in Progress.done -> 2
                        !Course.isUnlocked(def) -> 0
                        Progress.waitsForTomorrow(def) -> 3
                        else -> 1
                    }
                    LessonNode(
                        def = def,
                        color = color,
                        state = state,
                        isCurrent = current?.key == def.key,
                        modifier = Modifier.offset(x = wobble[(def.dayInUnit - 1).coerceIn(0, 9)].dp),
                        onClick = {
                            when (state) {
                                0 -> toast(ctx, "اول روز قبلی را تمام کن 🔒")
                                3 -> toast(ctx, "امروز درس جدیدت را خواندی؛ این بخش فردا باز می‌شود 🌙")
                                else -> selected = def
                            }
                        }
                    )
                }
            }
            item(key = "end") {
                Text(
                    "پایان مسیر: ${Course.lessons.size.fa()} روز 🏁",
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.padding(24.dp)
                )
            }
        }
    }

    selected?.let { def ->
        val done = def.key in Progress.done
        AlertDialog(
            onDismissRequest = { selected = null },
            title = { Text("روز ${def.day.fa()} — ${def.title}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (def.review) {
                        Text("مرور همه‌ی واژه‌ها و جمله‌های این بخش.", color = colors.onSurfaceVariant)
                    } else {
                        if (def.note.isNotBlank()) {
                            Text(def.note, style = MaterialTheme.typography.bodyMedium)
                        }
                        Text(
                            def.words.joinToString(" · ") { it.fr },
                            style = MaterialTheme.typography.bodyMedium.auto(),
                            color = colors.onSurfaceVariant
                        )
                    }
                    Text(
                        if (done) "این روز را قبلاً تمام کرده‌ای. دوباره مرورش کن! (+${5.fa()} تا ${15.fa()} امتیاز)"
                        else "حدود ${20.fa()} تمرین · تا +${15.fa()} امتیاز",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { selected = null; onStart(def) }) {
                    Text(if (done) "مرور دوباره" else "شروع", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = { TextButton(onClick = { selected = null }) { Text("بستن") } }
        )
    }
}

@Composable
private fun UnitHeader(u: CourseUnit, color: Color) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(color)
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                "بخش ${u.n.fa()} · سطح ${u.level} · روز ${u.firstDay.fa()} تا ${u.lastDay.fa()}",
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 12.sp
            )
            Text(u.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 19.sp)
            Text(u.sub, color = Color.White.copy(alpha = 0.9f), fontSize = 13.sp)
        }
        Text(u.emoji, fontSize = 36.sp)
    }
}

/** state: 0 = locked, 1 = available, 2 = finished, 3 = waits for tomorrow */
@Composable
private fun LessonNode(
    def: LessonDef,
    color: Color,
    state: Int,
    isCurrent: Boolean,
    modifier: Modifier,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val fill = when (state) {
        0 -> colors.surfaceVariant
        2 -> GoldColor
        3 -> colors.primaryContainer
        else -> color
    }
    Column(
        modifier.padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            Modifier
                .size(if (isCurrent) 82.dp else 70.dp)
                .then(
                    if (isCurrent) Modifier.border(5.dp, color.copy(alpha = 0.35f), CircleShape) else Modifier
                )
                .padding(if (isCurrent) 5.dp else 0.dp)
                .clip(CircleShape)
                .background(fill)
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Text(
                when (state) {
                    0 -> "🔒"
                    2 -> if (def.review) "🏆" else "✓"
                    3 -> "🌙"
                    else -> if (def.review) "🏆" else if (isCurrent) "▶" else "★"
                },
                fontSize = if (state == 0 || state == 3 || def.review) 26.sp else 28.sp,
                color = if (state == 0) colors.onSurfaceVariant else Color.White,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            if (def.review) "مرور · روز ${def.day.fa()}" else "روز ${def.day.fa()}",
            fontSize = 12.sp,
            color = colors.onSurfaceVariant
        )
    }
}
