package com.deutschyar.app

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import java.time.LocalDate
import kotlin.math.max

@Composable
fun ProfileScreen() {
    val colors = MaterialTheme.colorScheme
    val today = LocalDate.now()
    val days = (6 downTo 0).map { today.minusDays(it.toLong()) }
    val xp = days.map { (Progress.xpByDay[it.toString()] ?: 0).toFloat() }
    val labels = days.map { it.dayOfMonth.fa() }
    var confirmReset by remember { mutableStateOf(false) }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("من", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Tile("🔥 روز پیاپی", Progress.streak().fa(), Modifier.weight(1f))
            Tile("⭐ کل امتیاز", Progress.totalXp.fa(), Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Tile("📘 درس تمام‌شده", "${Progress.done.size.fa()}/${Course.lessons.size.fa()}", Modifier.weight(1f))
            Tile("🧠 واژه‌ی یادگرفته", Progress.stats.size.fa(), Modifier.weight(1f))
        }

        Card("امتیاز ${7.fa()} روز گذشته") {
            Bars(xp, labels, max(xp.maxOrNull() ?: 0f, Progress.dailyGoal.toFloat())) { it.toInt().fa() }
        }

        Card("هدف روزانه") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(10, 20, 30, 50).forEach { g ->
                    FilterChip(
                        selected = Progress.dailyGoal == g,
                        onClick = { Progress.dailyGoal = g; Progress.save() },
                        label = { Text("${g.fa()} امتیاز") }
                    )
                }
            }
            Text(
                "هر درس تا ${15.fa()} امتیاز می‌دهد. هر روز که به هدفت برسی، روز پیاپی‌ات بیشتر می‌شود.",
                color = colors.onSurfaceVariant,
                fontSize = 13.sp
            )
        }

        Card("برنامه‌ی روزانه") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("هر روز فقط یک روز جدید", fontWeight = FontWeight.SemiBold)
                    Text(
                        "اگر روشن باشد، بعد از تمام‌کردن درس جدید امروز، روز بعدی از فردا باز می‌شود؛ یعنی مسیر ${Course.lessons.size.fa()} روزه را دقیقاً روزی یک قدم می‌روی. مرور و تمرین همیشه آزاد است.",
                        color = colors.onSurfaceVariant,
                        fontSize = 13.sp
                    )
                }
                Switch(
                    checked = Progress.oneADay,
                    onCheckedChange = { Progress.oneADay = it; Progress.save() }
                )
            }
        }

        Card("اتصال به Claude 🤖") {
            ApiKeySection(framed = false)
        }

        OutlinedButton(
            onClick = { confirmReset = true },
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(14.dp)
        ) { Text("پاک کردن همه‌ی پیشرفت", color = BadColor) }

        Text(
            "آلمانی‌یار رایگان است و درس‌ها بدون اینترنت کار می‌کنند. " +
                "فقط بخش Claude به اینترنت و کلید API خودت نیاز دارد.",
            color = colors.onSurfaceVariant,
            fontSize = 12.sp
        )
        Spacer(Modifier.height(12.dp))
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            title = { Text("پاک کردن پیشرفت؟") },
            text = { Text("همه‌ی درس‌ها، امتیازها و روزهای پیاپی از اول شروع می‌شوند. کلید Claude پاک نمی‌شود.") },
            confirmButton = {
                TextButton(onClick = { Progress.resetAll(); confirmReset = false }) {
                    Text("پاک کن", color = BadColor)
                }
            },
            dismissButton = { TextButton(onClick = { confirmReset = false }) { Text("انصراف") } }
        )
    }
}

@Composable
private fun Tile(label: String, value: String, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier
            .clip(RoundedCornerShape(16.dp))
            .background(colors.surface)
            .padding(14.dp)
    ) {
        Text(value, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = colors.primary)
        Text(label, fontSize = 12.sp, color = colors.onSurfaceVariant)
    }
}

@Composable
private fun Card(title: String, content: @Composable ColumnScope.() -> Unit) {
    val colors = MaterialTheme.colorScheme
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colors.surface)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(title, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
        content()
    }
}

/** Where the learner pastes their own Claude API key. Used in Profile and in the chat tab. */
@Composable
fun ApiKeySection(framed: Boolean = true) {
    val ctx = LocalContext.current
    val colors = MaterialTheme.colorScheme
    val scope = rememberCoroutineScope()
    var key by remember { mutableStateOf(Progress.apiKey) }
    var model by remember { mutableStateOf(Progress.model) }
    var show by remember { mutableStateOf(false) }
    var testing by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf<Pair<Boolean, String>?>(null) }
    var advanced by remember { mutableStateOf(false) }

    val body: @Composable ColumnScope.() -> Unit = {
        Text(
            "Claude می‌تواند اشتباه‌هایت را توضیح بدهد و با تو آلمانی صحبت کند. برای این کار به کلید API خودت نیاز داری. " +
                "درس‌ها و تمرین‌ها بدون کلید هم کامل کار می‌کنند.",
            color = colors.onSurfaceVariant,
            fontSize = 13.sp
        )
        Text(
            "۱) در console.anthropic.com حساب بساز\n" +
                "۲) در Billing حداقل ۵ دلار اعتبار بخر (هزاران پیام کوتاه را کفایت می‌کند)\n" +
                "۳) در API Keys یک کلید جدید بساز و اینجا بچسبان",
            fontSize = 13.sp
        )
        TextButton(onClick = {
            try {
                ctx.startActivity(
                    Intent(Intent.ACTION_VIEW, Uri.parse("https://console.anthropic.com/settings/keys"))
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
            } catch (e: Exception) {
                toast(ctx, "مرورگری پیدا نشد")
            }
        }) { Text("باز کردن console.anthropic.com") }

        OutlinedTextField(
            value = key,
            onValueChange = { key = it; status = null },
            label = { Text("کلید API (sk-ant-…)") },
            singleLine = true,
            visualTransformation = if (show) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier.fillMaxWidth()
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = { show = !show }) { Text(if (show) "پنهان کن" else "نشان بده") }
            TextButton(onClick = { advanced = !advanced }) { Text("پیشرفته") }
        }
        if (advanced) {
            OutlinedTextField(
                value = model,
                onValueChange = { model = it },
                label = { Text("نام مدل") },
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.auto(),
                modifier = Modifier.fillMaxWidth()
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Button(
                enabled = key.isNotBlank() && !testing,
                onClick = {
                    Progress.saveClaudeSettings(key, model)
                    testing = true
                    status = null
                    scope.launch {
                        val r = Claude.ask("Reply with the single word: OK", listOf("user" to "ping"), maxTokens = 10)
                        testing = false
                        status = if (r.isSuccess) true to "وصل شد ✓ کلید ذخیره شد." else false to (r.exceptionOrNull()?.message ?: "خطا")
                    }
                },
                shape = RoundedCornerShape(12.dp)
            ) { Text("ذخیره و آزمایش") }
            if (testing) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
            if (Progress.apiKey.isNotBlank()) {
                TextButton(onClick = {
                    Progress.saveClaudeSettings("", model)
                    key = ""
                    status = null
                }) { Text("حذف کلید", color = BadColor) }
            }
        }
        status?.let { (ok, msg) ->
            Text(msg, color = if (ok) GoodColor else BadColor, fontSize = 13.sp)
        }
        Text(
            "کلید فقط روی همین گوشی ذخیره می‌شود و مستقیم به Claude فرستاده می‌شود؛ به جای دیگری نمی‌رود. " +
                "پیشنهاد: در console یک سقف ماهانه‌ی کم برای هزینه بگذار.",
            color = colors.onSurfaceVariant,
            fontSize = 12.sp
        )
    }

    if (framed) {
        Card("اتصال به Claude 🤖", body)
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp), content = body)
    }
}
