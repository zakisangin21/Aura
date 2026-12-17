package com.deutschyar.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun PracticeScreen(onStart: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val learned = Progress.stats.size
    val due = Progress.dueCount()
    val weak = Progress.weakItems(6)

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("تمرین", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)

        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(colors.surface)
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("🧠 مرور هوشمند", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Text(
                "واژه‌هایی که یادت می‌رود زودتر برمی‌گردند و واژه‌هایی که خوب بلدی دیرتر. " +
                    "هر تمرین ${10.fa()} سؤال دارد، قلب خرج نمی‌کند و یک قلب ❤️ به تو برمی‌گرداند.",
                color = colors.onSurfaceVariant
            )
            Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                Column {
                    Text(learned.fa(), fontSize = 26.sp, fontWeight = FontWeight.Bold, color = colors.primary)
                    Text("واژه‌ی یادگرفته", fontSize = 12.sp, color = colors.onSurfaceVariant)
                }
                Column {
                    Text(due.fa(), fontSize = 26.sp, fontWeight = FontWeight.Bold, color = GoodColor)
                    Text("برای مرور امروز", fontSize = 12.sp, color = colors.onSurfaceVariant)
                }
            }
            Button(
                onClick = onStart,
                enabled = learned > 0,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp)
            ) { Text("شروع تمرین", fontSize = 17.sp, fontWeight = FontWeight.Bold) }
            if (learned == 0) {
                Text(
                    "اول یک درس از «مسیر» را تمام کن تا واژه‌هایی برای مرور داشته باشی.",
                    color = colors.onSurfaceVariant,
                    fontSize = 13.sp
                )
            }
        }

        if (weak.isNotEmpty()) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(colors.surface)
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("واژه‌های سخت‌تر برای تو", fontWeight = FontWeight.Bold, fontSize = 17.sp)
                weak.forEach { w ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            w.fr,
                            style = MaterialTheme.typography.bodyLarge.auto(),
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                        Text(w.fa, color = colors.onSurfaceVariant, fontSize = 14.sp)
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}
