package com.pinncoder.aioperator

import android.Manifest
import android.content.Intent
import android.content.Context
import android.graphics.PixelFormat
import android.os.Build
import android.provider.Settings
import android.net.Uri
import android.view.Gravity
import android.view.WindowManager
import android.view.View
import android.widget.EditText
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import java.util.Locale

private val Navy = Color(0xFF080D18)
private val Panel = Color(0xFF121D30)
private val Cyan = Color(0xFF4BE5D3)
private val Purple = Color(0xFF9B86FF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { OperatorScreen() }
    }

    override fun onResume() {
        super.onResume()
        FloatingOperator.showIfEnabled(this)
    }
}

private object FloatingOperator {
    private var bubble: View? = null
    private var panel: View? = null
    private var wm: WindowManager? = null

    fun showIfEnabled(context: Context) {
        if (context.getSharedPreferences("operator_prefs", Context.MODE_PRIVATE).getBoolean("floating_enabled", false)
            && Settings.canDrawOverlays(context)) showBubble(context)
    }

    fun requestPermission(context: Context) {
        if (!Settings.canDrawOverlays(context)) {
            context.startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + context.packageName)))
            Toast.makeText(context, "Izinkan tampil di atas aplikasi lain, lalu kembali.", Toast.LENGTH_LONG).show()
        } else {
            context.getSharedPreferences("operator_prefs", Context.MODE_PRIVATE).edit().putBoolean("floating_enabled", true).apply()
            showBubble(context)
        }
    }

    fun disable(context: Context) {
        context.getSharedPreferences("operator_prefs", Context.MODE_PRIVATE).edit().putBoolean("floating_enabled", false).apply()
        remove(panel); remove(bubble); panel = null; bubble = null
    }

    private fun layoutParams(width: Int, height: Int, focusable: Boolean = false) =
        WindowManager.LayoutParams(width, height,
            if (Build.VERSION.SDK_INT >= 26) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY else WindowManager.LayoutParams.TYPE_PHONE,
            (if (focusable) 0 else WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE) or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT).apply { gravity = Gravity.TOP or Gravity.START; x = 18; y = 170 }

    private fun showBubble(context: Context) {
        if (bubble != null) return
        wm = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val b = TextView(context).apply {
            text = "✦"; textSize = 24f; setTextColor(android.graphics.Color.WHITE)
            gravity = Gravity.CENTER; setPadding(20, 14, 20, 14)
            background = android.graphics.drawable.GradientDrawable().apply {
                shape = android.graphics.drawable.GradientDrawable.OVAL
                setColor(android.graphics.Color.rgb(26, 205, 190))
                setStroke(3, android.graphics.Color.rgb(155, 134, 255))
            }
            contentDescription = "Buka AI Operator Floating"
            setOnClickListener { showPanel(context) }
            setOnLongClickListener { disable(context); true }
        }
        bubble = b
        try { wm?.addView(b, layoutParams(WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT)) }
        catch (_: Exception) { bubble = null }
    }

    private fun showPanel(context: Context) {
        if (panel != null) { remove(panel); panel = null; return }
        val prefs = context.getSharedPreferences("operator_prefs", Context.MODE_PRIVATE)
        val muted = prefs.getBoolean("voice_muted", false)
        val box = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 18, 20, 18)
            background = android.graphics.drawable.GradientDrawable().apply {
                setColor(android.graphics.Color.rgb(12, 20, 36))
                cornerRadius = 34f
                setStroke(2, android.graphics.Color.rgb(47, 68, 98))
            }
        }
        val header = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        val brand = TextView(context).apply { text = "✦  AI OPERATOR"; textSize = 17f; setTextColor(android.graphics.Color.rgb(75, 229, 211)); setTypeface(null, android.graphics.Typeface.BOLD) }
        val close = TextView(context).apply { text = "✕"; textSize = 18f; setTextColor(android.graphics.Color.LTGRAY); gravity = Gravity.CENTER; setPadding(18, 8, 8, 8) }
        header.addView(brand, LinearLayout.LayoutParams(0, -2, 1f)); header.addView(close)
        val sub = TextView(context).apply { text = "FLOATING CONTROL CENTER  •  READY"; textSize = 10f; setTextColor(android.graphics.Color.rgb(130, 151, 183)); setPadding(0, 4, 0, 14) }
        val mic = TextView(context).apply {
            text = "🎙   OPEN MIC"; textSize = 15f; gravity = Gravity.CENTER; setTextColor(android.graphics.Color.rgb(8, 20, 30))
            setPadding(12, 18, 12, 18)
            background = android.graphics.drawable.GradientDrawable().apply { setColor(android.graphics.Color.rgb(75, 229, 211)); cornerRadius = 24f }
        }
        val input = EditText(context).apply {
            hint = "Ketik perintah ke operator…"; textSize = 14f; setSingleLine(true)
            setTextColor(android.graphics.Color.WHITE); setHintTextColor(android.graphics.Color.rgb(122, 141, 168))
            background = android.graphics.drawable.GradientDrawable().apply { setColor(android.graphics.Color.rgb(25, 37, 57)); cornerRadius = 22f; setStroke(1, android.graphics.Color.rgb(52, 72, 100)) }
            setPadding(18, 14, 18, 14)
        }
        val run = TextView(context).apply {
            text = "➤   EXECUTE COMMAND"; textSize = 13f; gravity = Gravity.CENTER; setTextColor(android.graphics.Color.WHITE)
            setPadding(12, 16, 12, 16)
            background = android.graphics.drawable.GradientDrawable().apply { setColor(android.graphics.Color.rgb(90, 78, 190)); cornerRadius = 22f }
        }
        val row = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER; setPadding(0, 10, 0, 2) }
        fun actionButton(label: String, color: Int, click: () -> Unit): TextView {
            return TextView(context).apply {
                text = label; textSize = 12f; gravity = Gravity.CENTER; setTextColor(color); setPadding(8, 15, 8, 15)
                background = android.graphics.drawable.GradientDrawable().apply { setColor(android.graphics.Color.rgb(25, 37, 57)); cornerRadius = 20f; setStroke(1, android.graphics.Color.rgb(48, 66, 92)) }
                setOnClickListener { click() }
            }
        }
        val muteButton = actionButton(if (muted) "🔇  UNMUTE" else "🔊  MUTE", android.graphics.Color.rgb(155, 134, 255)) {
            val next = !prefs.getBoolean("voice_muted", false)
            prefs.edit().putBoolean("voice_muted", next).apply()
            Toast.makeText(context, if (next) "Voice dimute" else "Voice diaktifkan", Toast.LENGTH_SHORT).show()
            remove(panel); panel = null; showPanel(context)
        }
        val home = actionButton("⌂  HOME", android.graphics.Color.WHITE) {
            prefs.edit().putString("pending_command", "beranda").apply(); launchMain(context)
        }
        val back = actionButton("‹  BACK", android.graphics.Color.WHITE) {
            prefs.edit().putString("pending_command", "kembali").apply(); launchMain(context)
        }
        row.addView(muteButton, LinearLayout.LayoutParams(0, -2, 1f)); row.addView(home, LinearLayout.LayoutParams(0, -2, 1f)); row.addView(back, LinearLayout.LayoutParams(0, -2, 1f))
        val shortcuts = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL; setPadding(0, 8, 0, 0) }
        shortcuts.addView(actionButton("▶  YOUTUBE", android.graphics.Color.WHITE) { prefs.edit().putString("pending_command", "buka YouTube").apply(); launchMain(context) }, LinearLayout.LayoutParams(0, -2, 1f))
        shortcuts.addView(actionButton("✂  CAPCUT", android.graphics.Color.WHITE) { prefs.edit().putString("pending_command", "buka CapCut").apply(); launchMain(context) }, LinearLayout.LayoutParams(0, -2, 1f))
        box.addView(header); box.addView(sub); box.addView(mic); box.addView(input); box.addView(run); box.addView(row); box.addView(shortcuts)
        close.setOnClickListener { remove(panel); panel = null }
        mic.setOnClickListener {
            prefs.edit().putBoolean("pending_open_mic", true).apply()
            launchMain(context)
            Toast.makeText(context, "Membuka mic di AI Operator…", Toast.LENGTH_SHORT).show()
            remove(panel); panel = null
        }
        run.setOnClickListener {
            val command = input.text.toString().trim()
            if (command.isNotEmpty()) { prefs.edit().putString("pending_command", command).apply(); launchMain(context); remove(panel); panel = null }
            else { input.error = "Tulis perintah dulu"; input.requestFocus() }
        }
        panel = box
        try { wm?.addView(box, layoutParams(310, WindowManager.LayoutParams.WRAP_CONTENT, true).apply { x = 18; y = 230 }) }
        catch (_: Exception) { panel = null }
    }

    private fun launchMain(context: Context) {
        val intent = context.packageManager.getLaunchIntentForPackage(context.packageName)
        intent?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        if (intent != null) context.startActivity(intent)
    }
    private fun remove(view: View?) { try { if (view != null && view.isAttachedToWindow) wm?.removeView(view) } catch (_: Exception) {} }
}
@Composable
private fun OperatorScreen() {
    val context = LocalContext.current
    var heard by remember { mutableStateOf("Belum ada perintah. Tekan mikrofon untuk mulai.") }
    var status by remember { mutableStateOf("AI Operator siap.") }
    var detail by remember { mutableStateOf("Ucapkan instruksi, lalu lihat respons dan hasil aksi di sini.") }
    var listening by remember { mutableStateOf(false) }
    var typed by remember { mutableStateOf("") }
    var voiceMuted by remember { mutableStateOf(context.getSharedPreferences("operator_prefs", Context.MODE_PRIVATE).getBoolean("voice_muted", false)) }\n    var startMicFromFloat by remember { mutableStateOf(false) }
    val history = remember { mutableStateListOf("Sistem aktif • menunggu perintah") }

    fun report(title: String, message: String) {
        status = title
        detail = message
        history.add(0, "$title — $message")
        if (history.size > 10) history.removeAt(history.lastIndex)
    }

    fun execute(raw: String) {
        context.getSharedPreferences("operator_prefs", Context.MODE_PRIVATE).edit().remove("pending_command").apply()
        val cmd = raw.lowercase(Locale.ROOT)
        heard = raw
        report("Baiklah, akan saya lakukan.", "Perintah diterima: $raw")
        when {
            isLaunchCommand(cmd, "capcut") -> launchApp(context, "com.lemon.lvoverseas", "CapCut", ::report)
            isLaunchCommand(cmd, "youtube") || cmd.contains("buka yt") -> launchApp(context, "com.google.android.youtube", "YouTube", ::report)
            isLaunchCommand(cmd, "whatsapp") -> launchApp(context, "com.whatsapp", "WhatsApp", ::report)
            isLaunchCommand(cmd, "instagram") -> launchApp(context, "com.instagram.android", "Instagram", ::report)
            isLaunchCommand(cmd, "pengaturan") || isLaunchCommand(cmd, "settings") -> {
                context.startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                report("Pengaturan dibuka.", "Aksi membuka Android Settings sudah dijalankan.")
            }
            isLaunchCommand(cmd, "kamera") || isLaunchCommand(cmd, "camera") -> {
                val intent = Intent("android.media.action.IMAGE_CAPTURE").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                if (intent.resolveActivity(context.packageManager) != null) {
                    context.startActivity(intent); report("Kamera dibuka.", "Launch intent kamera berhasil dijalankan.")
                } else report("Kamera tidak ditemukan.", "HP tidak menyediakan aplikasi kamera yang bisa dipanggil.")
            }
            cmd.startsWith("klik ") || cmd.startsWith("tekan ") || cmd.startsWith("tap ") -> {
                val target = cmd.removePrefix("klik ").removePrefix("tekan ").removePrefix("tap ").trim()
                val sensitiveWords = listOf("hapus", "delete", "kirim", "send", "post", "publikasi", "beli", "bayar", "purchase", "checkout", "logout", "keluar akun")
                if (sensitiveWords.any { target.contains(it) }) {
                    report("Aksi sensitif ditahan.", "Saya tidak akan otomatis menekan label ‘$target’ karena bisa menghapus, mengirim, membeli, atau mengubah akun. Lakukan konfirmasi langsung di aplikasi.")
                } else if (target.isNotBlank() && OperatorAccessibilityService.instance?.clickVisibleText(target) == true)
                    report("Tombol ‘$target’ ditekan.", "Accessibility menemukan elemen yang cocok dan menjalankan aksi klik.")
                else report("Elemen ‘$target’ belum bisa diklik.", "Pastikan Accessibility aktif, layar target sedang terbuka, dan elemen punya label yang terbaca.")
            }
            "scroll bawah" in cmd || "gulir bawah" in cmd || "scroll down" in cmd ->
                if (OperatorAccessibilityService.instance?.scrollForward() == true) report("Layar digulir ke bawah.", "Accessibility menjalankan scroll pada area yang bisa digulir.") else report("Tidak ada area scroll.", "Pastikan layar aktif memiliki daftar atau konten yang bisa digulir.")
            "kembali" in cmd || cmd == "back" -> if (OperatorAccessibilityService.instance?.goBack() == true) report("Kembali dijalankan.", "Accessibility Service melakukan aksi Back.") else report("Perlu akses kontrol layar.", "Aktifkan AI Operator lewat tombol Setup Accessibility dulu.")
            "beranda" in cmd || "home" in cmd -> if (OperatorAccessibilityService.instance?.goHome() == true) report("Beranda dibuka.", "Accessibility Service melakukan aksi Home.") else report("Perlu akses kontrol layar.", "Aktifkan AI Operator lewat tombol Setup Accessibility dulu.")
            "tambah overlay" in cmd || "tambahkan overlay" in cmd -> report("Perintah belum dieksekusi.", "Overlay di editor video belum didukung. Saya tidak akan mengaku berhasil tanpa benar-benar mengubah project video.")
            else -> report("Perintah dipahami, tapi belum ada aksi.", "Fitur AI planner belum terhubung. Saat ini coba: buka CapCut, buka YouTube, buka WhatsApp, buka Pengaturan, kembali, atau beranda.")
        }
    }

    LaunchedEffect(Unit) {
        val prefs = context.getSharedPreferences("operator_prefs", Context.MODE_PRIVATE)
        val pending = prefs.getString("pending_command", null)
        if (!pending.isNullOrBlank()) execute(pending)
        voiceMuted = prefs.getBoolean("voice_muted", voiceMuted)
    }

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) startListening(context, ::execute, ::report, { listening = it })
        else report("Izin mikrofon ditolak.", "Aktifkan izin mikrofon dari pengaturan aplikasi untuk memakai input suara.")
    }

    LaunchedEffect(startMicFromFloat) {\n        if (startMicFromFloat) {\n            if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) startListening(context, ::execute, ::report, { listening = it })\n            else permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)\n            startMicFromFloat = false\n        }\n    }\n\n    MaterialTheme(colorScheme = darkColorScheme(primary = Cyan, secondary = Purple, background = Navy, surface = Panel)) {
        Surface(Modifier.fillMaxSize(), color = Navy) {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 22.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("AI OPERATOR", color = Cyan, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
                            Text("Ngomong. Saya bantu.", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                            Text("VOICE • THINK • ACT", color = Color(0xFF9AA9C4), fontSize = 11.sp, letterSpacing = 1.5.sp)
                        }
                        Box(Modifier.size(54.dp).background(Brush.linearGradient(listOf(Cyan, Purple)), RoundedCornerShape(18.dp)), contentAlignment = Alignment.Center) {
                            Text("AI", color = Navy, fontSize = 23.sp, fontWeight = FontWeight.Black)
                        }
                    }
                }
                item {
                    Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Panel)) {
                        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.size(8.dp).background(if (listening) Cyan else Purple, CircleShape))
                                Spacer(Modifier.width(8.dp))
                                Text(if (listening) "MENDENGARKAN" else "LIVE STATUS", color = Cyan, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                            }
                            Text(status, color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
                            Text(detail, color = Color(0xFFB6C3D8), fontSize = 13.sp)
                            Divider(color = Color(0xFF26344D))
                            Text("PERINTAH TERAKHIR", color = Color(0xFF8192B1), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Text(heard, color = Color.White, fontSize = 15.sp)
                            Button(
                                onClick = {
                                    if (!voiceMuted && ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED)
                                        startListening(context, ::execute, ::report, { listening = it })
                                    else if (voiceMuted) report("Voice sedang dimute.", "Aktifkan tombol voice lagi untuk menggunakan mikrofon.")
                                    else permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                },
                                modifier = Modifier.fillMaxWidth().height(54.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Cyan, contentColor = Navy)
                            ) { Text(if (listening) "Sedang mendengarkan…" else "🎙  DENGARKAN PERINTAH", fontWeight = FontWeight.Bold) }
                        }
                    }
                }
                item {
                    Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Panel)) {
                        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("JENDELA MENGAMBANG", color = Cyan, fontWeight = FontWeight.Bold)
                            Text("Mini panel bisa dibuka di atas aplikasi lain. Android akan meminta izin tampil di atas layar.", color = Color(0xFF9AA9C4), fontSize = 12.sp)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = { FloatingOperator.requestPermission(context) }, modifier = Modifier.weight(1f)) { Text("AKTIFKAN FLOATING") }
                                OutlinedButton(onClick = { FloatingOperator.disable(context) }, modifier = Modifier.weight(1f)) { Text("MATIKAN") }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = {
                                    voiceMuted = !voiceMuted
                                    context.getSharedPreferences("operator_prefs", Context.MODE_PRIVATE).edit().putBoolean("voice_muted", voiceMuted).apply()
                                    report(if (voiceMuted) "Voice dimute." else "Voice diaktifkan.", if (voiceMuted) "Input suara dimatikan oleh tombol mute." else "Input suara kembali tersedia.")
                                }, modifier = Modifier.weight(1f)) { Text(if (voiceMuted) "UNMUTE VOICE" else "MUTE VOICE") }
                                OutlinedButton(onClick = { report("Status siap.", "Perintah suara dan teks tersedia. Floating panel bisa dipakai di aplikasi lain.") }, modifier = Modifier.weight(1f)) { Text("STATUS") }
                            }
                        }
                    }
                }
                item {
                    Text("AKSI CEPAT", color = Purple, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        QuickChip("Buka CapCut") { execute("Buka CapCut") }
                        QuickChip("Buka YouTube") { execute("Buka YouTube") }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        QuickChip("Buka WhatsApp") { execute("Buka WhatsApp") }
                        QuickChip("Kembali") { execute("Kembali") }
                    }
                }
                item {
                    Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Panel)) {
                        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("Kontrol layar Android", color = Color.White, fontWeight = FontWeight.SemiBold)
                                Text("Aktifkan Accessibility agar operator bisa membaca elemen UI dan menjalankan aksi terbatas.", color = Color(0xFF9AA9C4), fontSize = 12.sp)
                            }
                            TextButton(onClick = { context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }) { Text("SETUP", color = Cyan) }
                        }
                    }
                }
                item {
                    Text("PERINTAH MANUAL", color = Purple, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                    OutlinedTextField(value = typed, onValueChange = { typed = it }, modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text("Tulis perintah…") })
                    Button(onClick = { if (typed.isNotBlank()) { execute(typed); typed = "" } }, modifier = Modifier.fillMaxWidth()) { Text("JALANKAN PERINTAH") }
                }
                item {
                    Text("RIWAYAT AKSI", color = Purple, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                }
                items(history) { entry ->
                    Text(entry, color = Color(0xFFCAD5E7), fontSize = 12.sp, modifier = Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(12.dp)).padding(13.dp))
                }
                item {
                    Text("Prototype v0.2 • Belum terhubung ke AI planner untuk tugas kompleks.", color = Color(0xFF66758F), fontSize = 10.sp)
                }
            }
        }
    }
}

@Composable
private fun QuickChip(label: String, action: () -> Unit) {
    OutlinedButton(onClick = action, shape = RoundedCornerShape(13.dp), colors = ButtonDefaults.outlinedButtonColors(contentColor = Cyan)) { Text(label) }
}

private fun isLaunchCommand(command: String, appName: String): Boolean {
    val verbs = listOf("buka", "bukain", "jalankan", "launch", "open")
    val mentionsApp = command.contains(appName) || command.contains("aplikasi $appName")
    return mentionsApp && verbs.any { command.contains(it) }
}

private fun launchApp(context: android.content.Context, packageName: String, label: String, report: (String, String) -> Unit) {
    val intent = context.packageManager.getLaunchIntentForPackage(packageName)
    if (intent != null) {
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
        report("$label dibuka.", "Aplikasi berhasil diluncurkan melalui Android.")
    } else report("$label tidak ditemukan.", "Aplikasi belum terpasang atau tidak memiliki launch intent.")
}

private fun startListening(
    context: android.content.Context,
    onText: (String) -> Unit,
    onReport: (String, String) -> Unit,
    onListening: (Boolean) -> Unit
) {
    if (!SpeechRecognizer.isRecognitionAvailable(context)) {
        onReport("Speech recognition tidak tersedia.", "Perangkat belum memiliki layanan pengenal suara yang bisa dipakai.")
        return
    }
    val recognizer = SpeechRecognizer.createSpeechRecognizer(context)
    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        putExtra(RecognizerIntent.EXTRA_LANGUAGE, "id-ID")
        putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "id-ID")
        putExtra(RecognizerIntent.EXTRA_PROMPT, "Ucapkan perintah untuk AI Operator")
    }
    recognizer.setRecognitionListener(object : RecognitionListener {
        override fun onReadyForSpeech(params: Bundle?) { onReport("Dengerin…", "Silakan ucapkan perintah."); onListening(true) }
        override fun onBeginningOfSpeech() { onReport("Mendengarkan suara…", "Saya sedang menangkap perintah.") }
        override fun onRmsChanged(rmsdB: Float) {}
        override fun onBufferReceived(buffer: ByteArray?) {}
        override fun onEndOfSpeech() { onReport("Memahami perintah…", "Sedang mengolah hasil pengenalan suara.") }
        override fun onError(error: Int) { onReport("Suara belum terbaca.", "Kode error $error. Coba bicara lebih jelas lalu tekan mic lagi."); onListening(false); recognizer.destroy() }
        override fun onResults(results: Bundle?) {
            val phrase = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
            if (phrase != null) onText(phrase) else onReport("Belum ada teks suara.", "Coba ulangi perintah.")
            onListening(false)
            recognizer.destroy()
        }
        override fun onPartialResults(partialResults: Bundle?) {}
        override fun onEvent(eventType: Int, params: Bundle?) {}
    })
    onListening(true)
    recognizer.startListening(intent)
}
