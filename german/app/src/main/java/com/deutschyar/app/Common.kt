package com.deutschyar.app

import android.content.Context
import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

// ---------- Theme ----------

private val LightColors = lightColorScheme(
    primary = Color(0xFF2D5BE3),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE2E9FC),
    onPrimaryContainer = Color(0xFF14295F),
    secondary = Color(0xFFE0443C),
    onSecondary = Color.White,
    background = Color(0xFFF5F6FA),
    onBackground = Color(0xFF1B1C20),
    surface = Color.White,
    onSurface = Color(0xFF1B1C20),
    surfaceVariant = Color(0xFFE9EBF2),
    onSurfaceVariant = Color(0xFF5F6472),
    outline = Color(0xFFC9CDD9),
    outlineVariant = Color(0xFFE3E5EC)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF8FA9F5),
    onPrimary = Color(0xFF0C1A44),
    primaryContainer = Color(0xFF223468),
    onPrimaryContainer = Color(0xFFDCE4FB),
    secondary = Color(0xFFF08A82),
    onSecondary = Color(0xFF3A0B08),
    background = Color(0xFF111216),
    onBackground = Color(0xFFE6E7EC),
    surface = Color(0xFF1B1C21),
    onSurface = Color(0xFFE6E7EC),
    surfaceVariant = Color(0xFF292B33),
    onSurfaceVariant = Color(0xFFA5A9B6),
    outline = Color(0xFF3F424D),
    outlineVariant = Color(0xFF2C2E37)
)

val GoodColor = Color(0xFF2E9E5B)
val BadColor = Color(0xFFD8453D)
val GoldColor = Color(0xFFF2B01E)
val UnitColors = listOf(
    Color(0xFF2D5BE3), Color(0xFF8E4FD6), Color(0xFFE0703C), Color(0xFF1E9E8F), Color(0xFFD64F8C),
    Color(0xFF3F8F3F), Color(0xFFC9871E), Color(0xFF4B6CB7), Color(0xFFB5483C), Color(0xFF2E8BC0)
)

@Composable
fun DeutschTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl, content = content)
    }
}

/** French text must align by its own direction even inside the right-to-left app. */
fun TextStyle.auto(): TextStyle = this.copy(textDirection = TextDirection.Content)

// ---------- Persian digits ----------

fun faDigits(s: String): String = buildString {
    for (c in s) append(if (c in '0'..'9') '۰' + (c - '0') else c)
}

fun Int.fa(): String = faDigits(toString())

fun toast(ctx: Context, msg: String) = Toast.makeText(ctx, msg, Toast.LENGTH_SHORT).show()

fun formatCountdown(ms: Long): String {
    val total = (ms / 1000).toInt()
    val m = total / 60
    val s = total % 60
    return faDigits(String.format(Locale.US, "%d:%02d", m, s))
}

// ---------- German text-to-speech (works offline if a German voice is installed) ----------

class Speaker(ctx: Context) : TextToSpeech.OnInitListener {
    var ready by mutableStateOf(false)
        private set
    private val tts: TextToSpeech = TextToSpeech(ctx.applicationContext, this)

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val r = tts.setLanguage(Locale.GERMAN)
            ready = r != TextToSpeech.LANG_MISSING_DATA && r != TextToSpeech.LANG_NOT_SUPPORTED
            tts.setSpeechRate(0.85f)
        }
    }

    fun speak(text: String): Boolean {
        if (!ready) return false
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "de")
        return true
    }

    fun shutdown() {
        tts.stop()
        tts.shutdown()
    }
}

@Composable
fun rememberSpeaker(): Speaker {
    val ctx = LocalContext.current
    val speaker = remember { Speaker(ctx) }
    DisposableEffect(Unit) { onDispose { speaker.shutdown() } }
    return speaker
}

// ---------- Simple bar chart ----------

@Composable
fun Bars(values: List<Float>, labels: List<String>, maxValue: Float, valueText: (Float) -> String) {
    val top = if (maxValue <= 0f) 1f else maxValue
    val primary = MaterialTheme.colorScheme.primary
    val empty = MaterialTheme.colorScheme.surfaceVariant
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    // Time runs left → right, with the latest bar highlighted.
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Column(Modifier.fillMaxWidth()) {
            Row(
                Modifier.fillMaxWidth().height(130.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                values.forEachIndexed { i, v ->
                    Column(
                        Modifier.weight(1f).fillMaxHeight(),
                        verticalArrangement = Arrangement.Bottom,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(if (v > 0f) valueText(v) else "", fontSize = 10.sp, color = muted, maxLines = 1)
                        val frac = (v / top).coerceIn(0f, 1f)
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .fillMaxHeight(maxOf(frac, 0.03f))
                                .clip(RoundedCornerShape(topStart = 5.dp, topEnd = 5.dp))
                                .background(
                                    when {
                                        v <= 0f -> empty
                                        i == values.lastIndex -> primary
                                        else -> primary.copy(alpha = 0.55f)
                                    }
                                )
                        )
                    }
                }
            }
            Row(
                Modifier.fillMaxWidth().padding(top = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                labels.forEachIndexed { i, l ->
                    Text(
                        l,
                        Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        fontSize = 11.sp,
                        fontWeight = if (i == labels.lastIndex) FontWeight.Bold else FontWeight.Normal,
                        color = muted,
                        maxLines = 1
                    )
                }
            }
        }
    }
}
