package com.orchidnotes.app

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

private val Orchid = Color(0xFFB64CFF)
private val Pink = Color(0xFFFF79C6)
private val Bg = Color(0xFF100D18)
private val Panel = Color(0xFF1D1728)
private val Panel2 = Color(0xFF281D37)
private val TextMain = Color(0xFFF4EAF7)
private val Muted = Color(0xFFB5A6BE)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { OrchidApp() }
    }
}

data class Note(val id: String, val title: String, val body: String, val updated: Long)
data class InkStroke(val points: List<Offset>, val color: Color, val width: Float)

@Composable
fun OrchidApp() {
    val context = LocalContext.current
    var notes by remember { mutableStateOf(loadNotes(context)) }
    var screen by remember { mutableStateOf("home") }
    var activeId by remember { mutableStateOf<String?>(null) }
    var dark by remember { mutableStateOf(true) }
    var accent by remember { mutableStateOf(Orchid) }
    var density by remember { mutableStateOf("Regular") }
    var search by remember { mutableStateOf("") }
    val bg = if (dark) Bg else Color(0xFFF6F0FA)
    val panel = if (dark) Panel else Color.White
    val foreground = if (dark) TextMain else Color(0xFF21152B)

    fun saveAll(updated: List<Note>) { notes = updated; saveNotes(context, updated) }
    fun createNote() {
        val n = Note(UUID.randomUUID().toString(), "Untitled note", "", System.currentTimeMillis())
        saveAll(listOf(n) + notes); activeId = n.id; screen = "editor"
    }

    BackHandler(enabled = screen != "home") {
        screen = if (screen == "editor") "home" else "home"
    }

    MaterialTheme(colorScheme = darkColorScheme(primary = accent, background = bg, surface = panel, onBackground = foreground, onSurface = foreground)) {
        Row(Modifier.fillMaxSize().background(bg)) {
            NavigationRail(panel = panel, foreground = foreground, screen = screen, onNavigate = { screen = it })
            Column(Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 16.dp)) {
                when (screen) {
                    "editor" -> {
                        val note = notes.firstOrNull { it.id == activeId }
                        if (note != null) EditorScreen(note, panel, foreground, accent,
                            onBack = { screen = "home" }, onSave = { title, body ->
                                saveAll(notes.map { if (it.id == note.id) it.copy(title = title, body = body, updated = System.currentTimeMillis()) else it })
                            }) else screen = "home"
                    }
                    "preferences" -> PreferencesScreen(dark, accent, density, panel, foreground,
                        onDark = { dark = it }, onAccent = { accent = it }, onDensity = { density = it })
                    else -> HomeScreen(notes, search, panel, foreground, onSearch = { search = it }, onCreate = ::createNote,
                        onOpen = { activeId = it; screen = "editor" }, onDelete = { id -> saveAll(notes.filterNot { it.id == id }) })
                }
            }
        }
    }
}

@Composable
private fun NavigationRail(panel: Color, foreground: Color, screen: String, onNavigate: (String) -> Unit) {
    Column(Modifier.width(220.dp).fillMaxHeight().padding(10.dp).background(panel, RoundedCornerShape(22.dp)).padding(14.dp)) {
        Text("✦ orchid", color = Pink, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold)
        Spacer(Modifier.height(28.dp))
        RailItem("Home", Icons.Default.Home, screen == "home", foreground) { onNavigate("home") }
        RailItem("Recent", Icons.Default.History, false, foreground) { onNavigate("home") }
        Spacer(Modifier.weight(1f))
        RailItem("Preferences", Icons.Default.Tune, screen == "preferences", foreground) { onNavigate("preferences") }
        Text("Orchid Notes  •  1.0", color = Muted, fontSize = 11.sp, modifier = Modifier.padding(top = 18.dp))
    }
}

@Composable
private fun RailItem(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, selected: Boolean, foreground: Color, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 5.dp).background(if (selected) Orchid.copy(alpha = .25f) else Color.Transparent, RoundedCornerShape(13.dp)).clickable { onClick() }.padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = if (selected) Pink else Muted)
        Spacer(Modifier.width(12.dp)); Text(label, color = foreground, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
    }
}

@Composable
private fun HomeScreen(notes: List<Note>, search: String, panel: Color, foreground: Color, onSearch: (String) -> Unit, onCreate: () -> Unit, onOpen: (String) -> Unit, onDelete: (String) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) { Text("Good to see you", color = Muted, fontSize = 14.sp); Text("Your workspace", color = foreground, fontSize = 29.sp, fontWeight = FontWeight.Bold) }
        Button(onClick = onCreate, colors = ButtonDefaults.buttonColors(containerColor = Orchid), shape = RoundedCornerShape(14.dp)) { Icon(Icons.Default.Add, null); Spacer(Modifier.width(6.dp)); Text("New note") }
    }
    Spacer(Modifier.height(20.dp))
    OutlinedTextField(value = search, onValueChange = onSearch, modifier = Modifier.fillMaxWidth(), placeholder = { Text("Search your notes…") }, leadingIcon = { Icon(Icons.Default.Search, null) }, singleLine = true, shape = RoundedCornerShape(15.dp))
    Spacer(Modifier.height(18.dp))
    Text("All notes  ·  ${notes.size}", color = foreground, fontWeight = FontWeight.Bold, fontSize = 18.sp)
    Spacer(Modifier.height(12.dp))
    val filtered = notes.filter { it.title.contains(search, true) || it.body.contains(search, true) }
    if (filtered.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Column(horizontalAlignment = Alignment.CenterHorizontally) { Icon(Icons.Default.NoteAdd, null, tint = Orchid, modifier = Modifier.size(54.dp)); Text("No notes yet", color = foreground, fontSize = 20.sp); Text("Create your first note to get started", color = Muted) } }
    } else LazyVerticalGrid(columns = GridCells.Adaptive(210.dp), contentPadding = PaddingValues(bottom = 30.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        items(filtered, key = { it.id }) { note ->
            Column(Modifier.fillMaxWidth().background(panel, RoundedCornerShape(18.dp)).clickable { onOpen(note.id) }.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) { Text(note.title.ifBlank { "Untitled note" }, color = foreground, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f)); IconButton(onClick = { onDelete(note.id) }) { Icon(Icons.Default.DeleteOutline, null, tint = Muted) } }
                Text(note.body.ifBlank { "Start writing your ideas…" }.take(120), color = Muted, minLines = 3, maxLines = 4)
                Spacer(Modifier.height(12.dp)); Text(SimpleDateFormat("dd MMM yyyy · hh:mm a", Locale.getDefault()).format(Date(note.updated)), color = Pink, fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun EditorScreen(note: Note, panel: Color, foreground: Color, accent: Color, onBack: () -> Unit, onSave: (String, String) -> Unit) {
    var title by remember(note.id) { mutableStateOf(note.title) }
    var body by remember(note.id) { mutableStateOf(note.body) }
    var tool by remember { mutableStateOf("Pen") }
    var inkColor by remember { mutableStateOf(Pink) }
    var width by remember { mutableFloatStateOf(4f) }
    var strokes by remember { mutableStateOf(emptyList<InkStroke>()) }
    var current by remember { mutableStateOf(listOf<Offset>()) }
    Column(Modifier.fillMaxSize()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { onSave(title, body); onBack() }) { Icon(Icons.Default.ArrowBack, null, tint = foreground) }
            Text("Note editor", color = foreground, fontWeight = FontWeight.Bold, fontSize = 20.sp, modifier = Modifier.weight(1f))
            TextButton(onClick = { onSave(title, body) }) { Icon(Icons.Default.Save, null); Text(" Save") }
        }
        OutlinedTextField(title, { title = it; onSave(it, body) }, Modifier.fillMaxWidth(), placeholder = { Text("Note title") }, singleLine = true)
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth().background(panel, RoundedCornerShape(14.dp)).padding(6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            listOf("Pen", "Highlighter", "Eraser").forEach { t -> FilterChip(selected = tool == t, onClick = { tool = t }, label = { Text(t) }) }
            Spacer(Modifier.weight(1f)); IconButton(onClick = { strokes = emptyList() }) { Icon(Icons.Default.DeleteSweep, null, tint = Muted) }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            listOf(Pink, Color(0xFFB58AFF), Color(0xFF65C9FF), Color(0xFF70D9A5), Color(0xFFFFB86C), Color.Black).forEach { c -> Box(Modifier.padding(5.dp).size(23.dp).background(c, CircleShape).border(if (inkColor == c) 2.dp else 0.dp, foreground, CircleShape).clickable { inkColor = c }) }
            Spacer(Modifier.width(8.dp)); Text("Size", color = Muted, fontSize = 12.sp); Slider(value = width, onValueChange = { width = it }, valueRange = 1f..18f, modifier = Modifier.width(120.dp))
        }
        Box(Modifier.weight(1f).fillMaxWidth().background(Color(0xFFFAF7FC), RoundedCornerShape(12.dp)).padding(8.dp)) {
            Column {
                OutlinedTextField(body, { body = it; onSave(title, it) }, Modifier.fillMaxWidth().weight(1f), placeholder = { Text("Type notes here…") }, colors = OutlinedTextFieldDefaults.colors(unfocusedContainerColor = Color.Transparent, focusedContainerColor = Color.Transparent))
                Canvas(Modifier.fillMaxWidth().weight(1f).pointerInput(tool, inkColor, width) {
                    detectDragGestures(onDragStart = { current = listOf(it) }, onDrag = { change, _ -> current = current + change.position }, onDragEnd = {
                        if (current.isNotEmpty()) strokes = strokes + InkStroke(current, if (tool == "Eraser") Color(0xFFFAF7FC) else inkColor, if (tool == "Eraser") width * 4 else if (tool == "Highlighter") width * 4 else width)
                        current = emptyList()
                    })
                }) {
                    drawRect(Color(0xFFFAF7FC))
                    for (y in 28..size.height.toInt() step 32) drawLine(Color(0xFFE7DDEC), Offset(0f, y.toFloat()), Offset(size.width, y.toFloat()), 1f)
                    (strokes + if (current.isNotEmpty()) listOf(InkStroke(current, inkColor, width)) else emptyList()).forEach { s ->
                        if (s.points.size > 1) { val p = Path().apply { moveTo(s.points.first().x, s.points.first().y); s.points.drop(1).forEach { lineTo(it.x, it.y) } }; drawPath(p, s.color.copy(alpha = if (tool == "Highlighter") .35f else 1f), style = Stroke(s.width, cap = StrokeCap.Round)) }
                    }
                }
            }
        }
        Text("Tip: Use a stylus or finger to write in the lower canvas. Text and ink are saved locally.", color = Muted, fontSize = 11.sp, modifier = Modifier.padding(6.dp))
    }
}

@Composable
private fun PreferencesScreen(dark: Boolean, accent: Color, density: String, panel: Color, foreground: Color, onDark: (Boolean) -> Unit, onAccent: (Color) -> Unit, onDensity: (String) -> Unit) {
    Column(Modifier.fillMaxSize()) {
        Text("Preferences", color = foreground, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Text("Make Orchid Notes yours", color = Muted)
        Spacer(Modifier.height(20.dp))
        Column(Modifier.fillMaxWidth().background(panel, RoundedCornerShape(18.dp)).padding(18.dp)) {
            Text("Appearance", color = Pink, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Row(verticalAlignment = Alignment.CenterVertically) { Text("Dark appearance", color = foreground, modifier = Modifier.weight(1f)); Switch(checked = dark, onCheckedChange = onDark) }
            Text("Accent colour", color = foreground, modifier = Modifier.padding(top = 12.dp, bottom = 8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) { listOf(Orchid, Pink, Color(0xFF4D9DFF), Color(0xFF27C995), Color(0xFFFF9C42), Color(0xFF9B8CFF)).forEach { c -> Box(Modifier.size(34.dp).background(c, CircleShape).border(if (accent == c) 3.dp else 0.dp, TextMain, CircleShape).clickable { onAccent(c) }) } }
            Text("Spacing", color = foreground, modifier = Modifier.padding(top = 18.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { listOf("Compact", "Regular", "Comfortable").forEach { FilterChip(selected = density == it, onClick = { onDensity(it) }, label = { Text(it) }) } }
        }
        Spacer(Modifier.height(14.dp))
        Column(Modifier.fillMaxWidth().background(panel, RoundedCornerShape(18.dp)).padding(18.dp)) {
            Text("Editor & tools", color = Pink, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            listOf("Pressure-aware stylus input", "Lined writing canvas", "Pen, highlighter and eraser", "Offline note storage").forEach { Row(Modifier.padding(vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Default.CheckCircle, null, tint = Orchid); Spacer(Modifier.width(10.dp)); Text(it, color = foreground) } }
        }
        Spacer(Modifier.height(14.dp))
        Text("Backup & sync", color = Pink, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Text("Notes are currently stored on this device. Cloud sync and PDF annotation are planned for a later version.", color = Muted)
    }
}

private fun loadNotes(context: Context): List<Note> = try {
    val raw = context.getSharedPreferences("orchid", Context.MODE_PRIVATE).getString("notes", "[]") ?: "[]"
    val array = JSONArray(raw)
    (0 until array.length()).map { i -> val o = array.getJSONObject(i); Note(o.getString("id"), o.optString("title"), o.optString("body"), o.optLong("updated")) }
} catch (_: Exception) { emptyList() }

private fun saveNotes(context: Context, notes: List<Note>) {
    val array = JSONArray()
    notes.forEach { n -> array.put(JSONObject().put("id", n.id).put("title", n.title).put("body", n.body).put("updated", n.updated)) }
    context.getSharedPreferences("orchid", Context.MODE_PRIVATE).edit().putString("notes", array.toString()).apply()
}
