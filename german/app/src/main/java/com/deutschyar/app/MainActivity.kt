package com.deutschyar.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        Course.load(this)
        Progress.load(this)
        Progress.prune()
        setContent {
            DeutschTheme { App() }
        }
    }

    override fun onStop() {
        super.onStop()
        Progress.save()
    }
}

private class Tab(val label: String, val emoji: String)

@Composable
fun App() {
    val ctx = LocalContext.current
    val speaker = rememberSpeaker()
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var session by remember { mutableStateOf<Session?>(null) }
    var noHearts by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        while (true) {
            Progress.refreshHearts()
            delay(5000)
        }
    }

    fun startPractice() {
        val items = Progress.practiceItems(10)
        if (items.isEmpty()) {
            toast(ctx, "اول یک درس تمام کن تا واژه‌ای برای مرور داشته باشی")
        } else {
            session = Session("تمرین", Gen.buildPractice(items), null, true)
        }
    }

    fun startLesson(def: LessonDef) {
        Progress.refreshHearts()
        if (Progress.hearts <= 0) {
            noHearts = true
        } else {
            session = Session(def.title, Gen.buildLesson(def), def.key, false, def)
        }
    }

    val s = session
    if (s != null) {
        LessonScreen(s, speaker, onExit = { session = null })
    } else {
        val tabs = listOf(
            Tab("مسیر", "🗺️"),
            Tab("تمرین", "🧠"),
            Tab("گفتگو", "💬"),
            Tab("من", "👤")
        )
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                    tabs.forEachIndexed { i, t ->
                        NavigationBarItem(
                            selected = tab == i,
                            onClick = { tab = i },
                            icon = { Text(t.emoji) },
                            label = { Text(t.label) },
                            colors = NavigationBarItemDefaults.colors(
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        )
                    }
                }
            }
        ) { pad ->
            Box(Modifier.fillMaxSize().padding(PaddingValues(bottom = pad.calculateBottomPadding()))) {
                when (tab) {
                    0 -> PathScreen(onStart = { startLesson(it) })
                    1 -> PracticeScreen(onStart = { startPractice() })
                    2 -> ChatScreen()
                    else -> ProfileScreen()
                }
            }
        }
    }

    if (noHearts) {
        AlertDialog(
            onDismissRequest = { noHearts = false },
            title = { Text("قلب‌هایت تمام شده 💔") },
            text = {
                Text(
                    "هر ${(Progress.REGEN_MS / 60000).toInt().fa()} دقیقه یک قلب برمی‌گردد. " +
                        "اگر نمی‌خواهی صبر کنی، یک تمرین مرور بزن؛ قلب خرج نمی‌کند و یک قلب برمی‌گرداند."
                )
            },
            confirmButton = {
                TextButton(onClick = { noHearts = false; startPractice() }) { Text("تمرین مرور") }
            },
            dismissButton = { TextButton(onClick = { noHearts = false }) { Text("بعداً") } }
        )
    }
}
