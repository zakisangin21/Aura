package com.deutschyar.app

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

private class ChatMsg(val role: String, val text: String, val hidden: Boolean = false)

private class Scenario(val emoji: String, val title: String, val prompt: String)

private val scenarios = listOf(
    Scenario("☕", "در کافه", "کاربر در یک کافه‌ای در سوئیس است و می‌خواهد قهوه و گیپفلی (کروسان سوئیسی) سفارش بدهد. تو گارسون هستی."),
    Scenario("🙋", "معرفی خودم", "دو نفر برای اولین بار همدیگر را می‌بینند و خودشان را معرفی می‌کنند (اسم، ملیت، شغل ساده)."),
    Scenario("🛒", "خرید", "کاربر در یک فروشگاه است و قیمت و رنگ و اندازه‌ی چیزها را می‌پرسد. تو فروشنده هستی."),
    Scenario("🧭", "پرسیدن آدرس", "کاربر در یک شهر سوئیس (مثلاً زوریخ) گم شده و آدرس ایستگاه قطار یا هتل را می‌پرسد. تو یک رهگذر مهربان هستی."),
    Scenario("💬", "گفتگوی آزاد", "یک گفتگوی دوستانه و ساده درباره‌ی روزمرگی، خانواده و علاقه‌مندی‌ها.")
)

@Composable
fun ChatScreen() {
    val colors = MaterialTheme.colorScheme
    val scope = rememberCoroutineScope()
    val messages = remember { mutableStateListOf<ChatMsg>() }
    var scenario by remember { mutableStateOf<Scenario?>(null) }
    var input by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var hint by remember { mutableStateOf<String?>(null) }
    var hintLoading by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    val visible = messages.filter { !it.hidden }
    LaunchedEffect(visible.size, loading) {
        if (visible.isNotEmpty()) listState.animateScrollToItem(visible.size - 1)
    }

    fun history(): List<Pair<String, String>> =
        messages.filter { it.role == "user" || it.role == "assistant" }.map { it.role to it.text }

    fun send(userText: String?) {
        val sc = scenario ?: return
        if (userText != null) messages.add(ChatMsg("user", userText))
        loading = true
        scope.launch {
            val r = Claude.ask(Claude.chatSystem(sc.prompt), history(), maxTokens = 400)
            loading = false
            r.onSuccess { messages.add(ChatMsg("assistant", it)) }
                .onFailure { messages.add(ChatMsg("error", it.message ?: "خطا")) }
        }
    }

    fun start(sc: Scenario) {
        messages.clear()
        scenario = sc
        // Claude speaks first. This opening instruction is hidden from the screen.
        messages.add(ChatMsg("user", "گفتگو را شروع کن.", hidden = true))
        send(null)
    }

    Column(Modifier.fillMaxSize().statusBarsPadding().imePadding()) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "گفتگو با Claude 🤖",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            if (scenario != null) {
                TextButton(onClick = { scenario = null; messages.clear() }) { Text("موضوع دیگر") }
            }
        }

        if (Progress.apiKey.isBlank()) {
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    "اینجا با Claude آلمانی صحبت می‌کنی: او جمله‌های ساده می‌گوید، ترجمه‌ی فارسی می‌دهد و اشتباه‌هایت را درست می‌کند.",
                    color = colors.onSurfaceVariant
                )
                ApiKeySection()
            }
        } else if (scenario == null) {
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("درباره‌ی چه صحبت کنیم؟", color = colors.onSurfaceVariant)
                scenarios.forEach { sc ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(colors.surface)
                            .clickable { start(sc) }
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(sc.emoji, fontSize = 28.sp)
                        Spacer(Modifier.size(14.dp))
                        Text(sc.title, fontWeight = FontWeight.SemiBold, fontSize = 17.sp)
                    }
                }
                Text(
                    "هر پیام فقط کسری از یک سنت هزینه دارد. به آلمانی بنویس؛ اگر بلد نبودی فارسی هم می‌توانی بنویسی.",
                    color = colors.onSurfaceVariant,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp, vertical = 8.dp)
            ) {
                items(visible) { m -> Bubble(m) }
                if (loading) {
                    item {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.size(10.dp))
                            Text("در حال نوشتن…", color = colors.onSurfaceVariant, fontSize = 13.sp)
                        }
                    }
                }
            }
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TextButton(
                    enabled = !loading && !hintLoading && messages.any { it.role == "assistant" },
                    onClick = {
                        hintLoading = true
                        hint = ""
                        scope.launch {
                            val req = history() + ("user" to
                                "(کمک) دو جواب ساده‌ی آلمانی که می‌توانم به پیام آخرت بدهم پیشنهاد بده، با ترجمه‌ی فارسی. فقط خود پیشنهادها را بنویس.")
                            val r = Claude.ask(Claude.chatSystem(scenario?.prompt ?: ""), req, maxTokens = 300)
                            hintLoading = false
                            hint = r.getOrElse { it.message ?: "خطا" }
                        }
                    }
                ) { Text("💡 چه بگویم؟") }
            }
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    placeholder = { Text("به آلمانی بنویس…") },
                    textStyle = MaterialTheme.typography.bodyLarge.auto(),
                    shape = RoundedCornerShape(24.dp),
                    maxLines = 4,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.size(8.dp))
                Button(
                    enabled = input.isNotBlank() && !loading,
                    onClick = {
                        val t = input.trim()
                        input = ""
                        send(t)
                    },
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.height(56.dp)
                ) { Text("ارسال") }
            }
        }
    }

    val h = hint
    if (h != null) {
        AlertDialog(
            onDismissRequest = { hint = null },
            title = { Text("پیشنهاد 💡") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    if (hintLoading) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.size(10.dp))
                            Text("در حال نوشتن…")
                        }
                    } else {
                        Text(h, style = MaterialTheme.typography.bodyLarge.auto())
                    }
                }
            },
            confirmButton = { TextButton(onClick = { hint = null }) { Text("باشه") } }
        )
    }
}

@Composable
private fun Bubble(m: ChatMsg) {
    val colors = MaterialTheme.colorScheme
    val isUser = m.role == "user"
    val isError = m.role == "error"
    val bg = when {
        isError -> BadColor.copy(alpha = 0.12f)
        isUser -> colors.primary
        else -> colors.surface
    }
    val fg = when {
        isError -> BadColor
        isUser -> colors.onPrimary
        else -> colors.onSurface
    }
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.Start else Arrangement.End
    ) {
        Box(
            Modifier
                .fillMaxWidth(0.85f)
                .clip(RoundedCornerShape(18.dp))
                .background(bg)
                .then(if (!isUser && !isError) Modifier.border(1.dp, colors.outlineVariant, RoundedCornerShape(18.dp)) else Modifier)
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Text(
                m.text,
                color = fg,
                style = MaterialTheme.typography.bodyLarge.auto()
            )
        }
    }
}
