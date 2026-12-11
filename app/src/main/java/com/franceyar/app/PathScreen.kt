package com.franceyar.app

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

@Composable
fun PathScreen(onStart: (LessonDef) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val ctx = LocalContext.current
    var selected by remember { mutableStateOf<LessonDef?>(null) }
    val current = Course.currentLesson()
    val listState = rememberLazyListState()

    // Open the path at the lesson the learner is up to.
    LaunchedEffect(Unit) {
        if (current != null) {
            val idx = Course.lessons.indexOfFirst { it.key == current.key }
            if (idx > 0) listState.scrollToItem(idx + current.unit - 1)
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
                items(Course.lessonsOf(u.n), key = { it.key }) { def ->
                    val state = when {
                        def.key in Progress.done -> 2
                        Course.isUnlocked(def) -> 1
                        else -> 0
                    }
                    val dx = when (def.index) {
                        1 -> 56
                        2 -> -20
                        else -> 0
                    }
                    LessonNode(
                        def = def,
                        color = color,
                        state = state,
                        isCurrent = current?.key == def.key,
                        modifier = Modifier.offset(x = dx.dp),
                        onClick = {
                            if (state == 0) toast(ctx, "اول درس قبلی را تمام کن 🔒") else selected = def
                        }
                    )
                }
            }
            item(key = "end") {
                Text(
                    "بخش‌های بیشتر به‌زودی…",
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.padding(24.dp)
                )
            }
        }
    }

    selected?.let { def ->
        val unit = Course.units[def.unit - 1]
        val done = def.key in Progress.done
        AlertDialog(
            onDismissRequest = { selected = null },
            title = { Text("${unit.emoji} ${unit.title}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        when (def.index) {
                            0 -> "درس ${1.fa()} — واژه‌های تازه"
                            1 -> "درس ${2.fa()} — واژه‌های بیشتر"
                            else -> "درس ${3.fa()} — جمله‌ها"
                        },
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        def.items.joinToString(" · ") { it.fr },
                        style = MaterialTheme.typography.bodyMedium.auto(),
                        color = colors.onSurfaceVariant
                    )
                    Text(
                        if (done) "این درس را قبلاً تمام کرده‌ای. دوباره مرورش کن! (+${15.fa()} امتیاز)"
                        else "حدود ${13.fa()} تمرین · تا +${15.fa()} امتیاز",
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
            Text("بخش ${u.n.fa()}", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
            Text(u.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 19.sp)
            Text(u.sub, color = Color.White.copy(alpha = 0.9f), fontSize = 13.sp)
        }
        Text(u.emoji, fontSize = 36.sp)
    }
}

/** state: 0 = locked, 1 = available, 2 = finished */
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
        else -> color
    }
    Column(
        modifier.padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            Modifier
                .size(if (isCurrent) 86.dp else 76.dp)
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
                    2 -> "✓"
                    else -> if (isCurrent) "▶" else "★"
                },
                fontSize = if (state == 0) 26.sp else 30.sp,
                color = if (state == 0) colors.onSurfaceVariant else Color.White,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            when (def.index) {
                0 -> "واژه‌ها ${1.fa()}"
                1 -> "واژه‌ها ${2.fa()}"
                else -> "جمله‌ها"
            },
            fontSize = 12.sp,
            color = colors.onSurfaceVariant
        )
    }
}
