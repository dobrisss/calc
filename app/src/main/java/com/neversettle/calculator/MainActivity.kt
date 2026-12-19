package com.neversettle.calculator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import kotlin.math.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.navigationBarColor = android.graphics.Color.BLACK
        window.decorView.systemUiVisibility = 0
        setContent { NeverSettleApp() }
    }
}

private enum class AppTheme { EXPRESSIVE, GLASS }
private enum class NavStyle { PILL, CLASSIC }

@Composable
private fun NeverSettleApp() {
    var theme by remember { mutableStateOf(AppTheme.EXPRESSIVE) }
    var nav by remember { mutableStateOf(NavStyle.PILL) }
    var page by remember { mutableStateOf("Calculator") }
    var expression by remember { mutableStateOf("") }
    var result by remember { mutableStateOf("0") }
    var eggEnabled by remember { mutableStateOf(true) }
    var eggText by remember { mutableStateOf("Never Settle") }
    var eggColor by remember { mutableStateOf(Color(0xFFE53935)) }
    var decimals by remember { mutableIntStateOf(8) }
    var haptics by remember { mutableStateOf(true) }
    var sound by remember { mutableStateOf(false) }
    var history by remember { mutableStateOf(listOf<Pair<String,String>>()) }
    var showEgg by remember { mutableStateOf(false) }
    var accent by remember { mutableStateOf(Color(0xFF6750A4)) }

    val isGlass = theme == AppTheme.GLASS
    val bg = if (isGlass) Color(0xFF10131B) else Color(0xFFF7F2FA)
    val surface = if (isGlass) Color(0x33FFFFFF) else Color(0xFFFFFFFF)
    val fg = if (isGlass) Color(0xFFF4F3FA) else Color(0xFF1B1B22)
    val muted = if (isGlass) Color(0xFFB8BDCB) else Color(0xFF66636D)
    val shape = RoundedCornerShape(if (isGlass) 28.dp else 24.dp)

    MaterialTheme(colorScheme = if (isGlass) darkColorScheme(
        primary = Color(0xFFB7C7FF), secondary = Color(0xFFB9E7DC),
        background = bg, surface = Color(0xFF202431), onSurface = fg
    ) else lightColorScheme(
        primary = accent, secondary = Color(0xFF625B71),
        background = bg, surface = surface, onSurface = fg
    )) {
        Box(Modifier.fillMaxSize().background(
            if (isGlass) Brush.linearGradient(listOf(Color(0xFF18243A), Color(0xFF17131F), Color(0xFF10131B)))
            else Brush.verticalGradient(listOf(Color(0xFFF1EAFB), bg))
        )) {
            Column(Modifier.fillMaxSize().systemBarsPadding().padding(horizontal = 18.dp)) {
                Row(Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("NEVER SETTLE", color = if (isGlass) Color(0xFFB7C7FF) else accent, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                        Text(page, color = fg, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                    }
                    IconButton(onClick = { page = if (page == "Settings") "Calculator" else "Settings" }) {
                        Icon(if (page == "Settings") Icons.Default.Calculate else Icons.Default.Tune, null, tint = fg)
                    }
                    IconButton(onClick = { page = if (page == "History") "Calculator" else "History" }) {
                        Icon(Icons.Default.History, null, tint = fg)
                    }
                }

                when (page) {
                    "Settings" -> SettingsPage(
                        theme, { theme = it }, nav, { nav = it }, eggEnabled, { eggEnabled = it },
                        eggText, { eggText = it }, decimals, { decimals = it }, haptics, { haptics = it },
                        sound, { sound = it }, accent, { accent = it }, isGlass, fg, muted, surface
                    )
                    "History" -> HistoryPage(history, fg, muted, surface) { (e, r) ->
                        expression = e; result = r; page = "Calculator"
                    }
                    else -> {
                        Spacer(Modifier.weight(0.35f))
                        Box(Modifier.fillMaxWidth().weight(0.9f), contentAlignment = Alignment.BottomEnd) {
                            Column(horizontalAlignment = Alignment.End) {
                                Text(expression.ifEmpty { " " }, color = muted, fontSize = 23.sp, textAlign = TextAlign.End, maxLines = 2)
                                Spacer(Modifier.height(10.dp))
                                Text(result, color = fg, fontSize = 48.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.End, maxLines = 1)
                                AnimatedVisibility(showEgg && eggEnabled, enter = fadeIn(tween(220)) + scaleIn(), exit = fadeOut()) {
                                    Text(eggText, color = eggColor, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(top = 12.dp))
                                }
                            }
                        }
                        Spacer(Modifier.height(20.dp))
                        val keys = listOf(
                            listOf("AC","⌫","%","÷"),
                            listOf("7","8","9","×"),
                            listOf("4","5","6","−"),
                            listOf("1","2","3","+"),
                            listOf("±","0",".","=")
                        )
                        keys.forEachIndexed { rowIndex, row ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                row.forEach { key ->
                                    val special = key in listOf("AC","⌫","%","÷","×","−","+","=")
                                    val keyBg = when {
                                        key == "=" -> if (isGlass) Color(0xFFB7C7FF).copy(alpha=.85f) else accent
                                        special -> if (isGlass) Color.White.copy(alpha=.15f) else accent.copy(alpha=.13f)
                                        else -> if (isGlass) Color.White.copy(alpha=.09f) else Color.White.copy(alpha=.88f)
                                    }
                                    val keyFg = if (key == "=") if (isGlass) Color(0xFF172033) else Color.White else fg
                                    Box(
                                        Modifier.weight(1f).height(if (rowIndex == 4) 66.dp else 64.dp)
                                            .clip(shape).background(keyBg)
                                            .then(if (isGlass) Modifier.border(1.dp, Color.White.copy(alpha=.18f), shape) else Modifier)
                                            .clickable {
                                                when (key) {
                                                    "AC" -> { expression = ""; result = "0"; showEgg = false }
                                                    "⌫" -> { expression = expression.dropLast(1); showEgg = expression == "1+"; result = preview(expression) }
                                                    "=" -> {
                                                        val out = calculate(expression)
                                                        if (out != null) { result = out; history = (listOf(expression to out) + history).take(100); expression = out; showEgg = false }
                                                    }
                                                    "±" -> { expression = if (expression.startsWith("-")) expression.drop(1) else "-$expression"; result = preview(expression) }
                                                    else -> {
                                                        expression += key
                                                        showEgg = eggEnabled && expression.trim().endsWith("1+")
                                                        result = preview(expression)
                                                    }
                                                }
                                            },
                                        contentAlignment = Alignment.Center
                                    ) { Text(key, color = keyFg, fontSize = 23.sp, fontWeight = if (special) FontWeight.SemiBold else FontWeight.Medium) }
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                        }
                        Spacer(Modifier.weight(.15f))
                    }
                }

                if (nav == NavStyle.PILL) {
                    Box(Modifier.fillMaxWidth().padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                        Row(
                            Modifier.clip(CircleShape).background(if (isGlass) Color.White.copy(alpha=.12f) else accent.copy(alpha=.12f))
                                .border(1.dp, if (isGlass) Color.White.copy(alpha=.18f) else accent.copy(alpha=.08f), CircleShape)
                                .padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            listOf("Calculator" to Icons.Default.Calculate, "History" to Icons.Default.History, "Settings" to Icons.Default.Tune).forEach { (name, icon) ->
                                IconButton(onClick = { page = name }) { Icon(icon, name, tint = if (page == name) (if (isGlass) Color(0xFFB7C7FF) else accent) else muted) }
                            }
                        }
                    }
                } else {
                    Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                        listOf("Calculator" to Icons.Default.Calculate, "History" to Icons.Default.History, "Settings" to Icons.Default.Tune).forEach { (name, icon) ->
                            TextButton(onClick = { page = name }) { Icon(icon, null); Spacer(Modifier.width(5.dp)); Text(name) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsPage(
    theme: AppTheme, setTheme: (AppTheme)->Unit, nav: NavStyle, setNav: (NavStyle)->Unit,
    egg: Boolean, setEgg: (Boolean)->Unit, eggText: String, setEggText: (String)->Unit,
    decimals: Int, setDecimals: (Int)->Unit, haptics: Boolean, setHaptics: (Boolean)->Unit,
    sound: Boolean, setSound: (Boolean)->Unit, accent: Color, setAccent: (Color)->Unit,
    glass: Boolean, fg: Color, muted: Color, surface: Color
) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(bottom = 16.dp)) {
        item { SettingCard("Внешний вид", surface, fg) {
            Text("Тема приложения", color = muted, fontSize = 13.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = theme == AppTheme.EXPRESSIVE, onClick = { setTheme(AppTheme.EXPRESSIVE) }, label = { Text("Material 3") })
                FilterChip(selected = theme == AppTheme.GLASS, onClick = { setTheme(AppTheme.GLASS) }, label = { Text("Liquid Glass") })
            }
            Text("Акцентный цвет", color = muted, fontSize = 13.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                listOf(Color(0xFF6750A4), Color(0xFF006C4C), Color(0xFF0061A4), Color(0xFFB3261E), Color(0xFF8A4F00)).forEach { c ->
                    Box(Modifier.size(34.dp).clip(CircleShape).background(c).border(if (accent == c) 3.dp else 0.dp, fg, CircleShape).clickable { setAccent(c) })
                }
            }
        } }
        item { SettingCard("Пасхалка OnePlus", surface, fg) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Включить Never Settle", color = fg)
                Switch(checked = egg, onCheckedChange = setEgg)
            }
            OutlinedTextField(value = eggText, onValueChange = setEggText, label = { Text("Текст пасхалки") }, singleLine = true)
            Text("Срабатывает при вводе 1+", color = muted, fontSize = 12.sp)
        } }
        item { SettingCard("Навигация", surface, fg) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = nav == NavStyle.PILL, onClick = { setNav(NavStyle.PILL) }, label = { Text("Плавающая капсула") })
                FilterChip(selected = nav == NavStyle.CLASSIC, onClick = { setNav(NavStyle.CLASSIC) }, label = { Text("Классическая") })
            }
        } }
        item { SettingCard("Поведение", surface, fg) {
            Text("Точность результата: $decimals знаков", color = fg)
            Slider(value = decimals.toFloat(), onValueChange = { setDecimals(it.roundToInt()) }, valueRange = 2f..12f, steps = 9)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Вибрация", color = fg); Switch(haptics, setHaptics)
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Звук нажатий", color = fg); Switch(sound, setSound)
            }
        } }
        item { Text("Never Settle Calculator • 1.0.0", color = muted, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center, fontSize = 12.sp) }
    }
}

@Composable
private fun SettingCard(title: String, surface: Color, fg: Color, content: @Composable ColumnScope.()->Unit) {
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(surface).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(title, color = fg, fontWeight = FontWeight.Bold, fontSize = 17.sp)
        content()
    }
}

@Composable
private fun HistoryPage(items: List<Pair<String,String>>, fg: Color, muted: Color, surface: Color, onClick: (Pair<String,String>)->Unit) {
    if (items.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("История пока пуста", color = muted) }
    } else LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items(items) { item ->
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(surface).clickable { onClick(item) }.padding(16.dp)) {
                Text(item.first, color = muted, fontSize = 14.sp)
                Text(item.second, color = fg, fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

private fun preview(s: String): String = calculate(s) ?: "0"

private fun calculate(input: String): String? {
    val s = input.replace("×","*").replace("÷","/").replace("−","-").replace("%","/100")
    if (s.isBlank()) return null
    return try {
        val parser = ExpressionParser(s)
        val value = parser.parse()
        if (!value.isFinite()) return "Ошибка"
        if (abs(value) < 1e-10) "0" else String.format(java.util.Locale.US, "%.8f", value).trimEnd('0').trimEnd('.')
    } catch (_: Exception) { null }
}

private class ExpressionParser(private val source: String) {
    private var pos = 0
    fun parse(): Double { val v = expression(); if (pos < source.length) error("extra"); return v }
    private fun expression(): Double {
        var v = term()
        while (pos < source.length && source[pos] in "+-") { val op = source[pos++]; val r = term(); v = if (op == '+') v+r else v-r }
        return v
    }
    private fun term(): Double {
        var v = factor()
        while (pos < source.length && source[pos] in "*/") { val op = source[pos++]; val r = factor(); v = if (op == '*') v*r else v/r }
        return v
    }
    private fun factor(): Double {
        if (pos < source.length && source[pos] == '-') { pos++; return -factor() }
        if (pos < source.length && source[pos] == '(') { pos++; val v = expression(); if (source.getOrNull(pos) != ')') error(")"); pos++; return v }
        val start = pos
        while (pos < source.length && (source[pos].isDigit() || source[pos] == '.')) pos++
        if (start == pos) error("number")
        return source.substring(start,pos).toDouble()
    }
}

private fun String.formatSafe() = this
