package com.pinncoder.aioperator

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import java.util.Locale

private val Navy = Color(0xFF080D20)
private val Panel = Color(0xFF111B35)
private val Cyan = Color(0xFF00E5FF)
private val Purple = Color(0xFF7657FF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { OperatorScreen() }
    }
}

@Composable
private fun OperatorScreen() {
    val context = LocalContext.current
    var heard by remember { mutableStateOf("Perintah suara lu akan muncul di sini.") }
    var status by remember { mutableStateOf("Siap menerima perintah.") }
    var listening by remember { mutableStateOf(false) }
    var processing by remember { mutableStateOf(false) }

    val onRecognized: (String) -> Unit = {
        heard = it
        status = acknowledgement(it)
        processing = true
    }
    val onError: (String) -> Unit = { status = it; processing = false }
    val onListen: (Boolean) -> Unit = { listening = it }

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) startSpeech(context, onRecognized, onError, onListen)
        else status = "Izin mikrofon ditolak. Aktifkan izin untuk berbicara."
    }

    MaterialTheme(colorScheme = darkColorScheme(
        background = Navy, surface = Panel, primary = Cyan,
        onPrimary = Navy, onBackground = Color.White, onSurface = Color.White,
        primaryContainer = Color(0xFF15304A), secondary = Purple
    )) {
        Surface(Modifier.fillMaxSize(), color = Navy) {
            Column(
                Modifier.fillMaxSize().padding(horizontal = 22.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.Start,
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(48.dp).background(Brush.linearGradient(listOf(Cyan, Purple)), RoundedCornerShape(16.dp)), contentAlignment = Alignment.Center) {
                        Text("AI", color = Navy, fontSize = 21.sp, style = MaterialTheme.typography.titleLarge)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("AI OPERATOR", style = MaterialTheme.typography.titleLarge)
                        Text("VOICE • ASSISTANT • AUTOMATION", color = Cyan, style = MaterialTheme.typography.labelSmall)
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Perintah, cukup
ucapkan saja.", style = MaterialTheme.typography.headlineMedium, color = Color.White)
                    Text("Asisten pintar yang dirancang untuk membantu mengoperasikan HP.", color = Color(0xFFABB8D2))
                }

                Card(
                    Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Panel)
                ) {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(9.dp).background(if (listening) Cyan else Purple, CircleShape))
                            Spacer(Modifier.width(8.dp))
                            Text(if (listening) "MENDENGARKAN" else "STATUS ASISTEN", color = Cyan, style = MaterialTheme.typography.labelMedium)
                        }
                        Text(status, style = MaterialTheme.typography.titleMedium, color = Color.White)
                        Divider(color = Color(0xFF263451))
                        Text("PERINTAH TERAKHIR", color = Color(0xFF8798B9), style = MaterialTheme.typography.labelSmall)
                        Text(heard, color = Color(0xFFD7E2F7), style = MaterialTheme.typography.bodyLarge)
                    }
                }

                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Button(
                        onClick = {
                            if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED)
                                startSpeech(context, onRecognized, onError, onListen)
                            else permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        },
                        enabled = !listening,
                        modifier = Modifier.fillMaxWidth().height(62.dp),
                        shape = RoundedCornerShape(20.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Cyan, contentColor = Navy)
                    ) {
                        Text(if (listening) "Mendengarkan…" else "🎙  Tekan untuk bicara", style = MaterialTheme.typography.titleMedium)
                    }
                }

                OutlinedButton(
                    onClick = { context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) },
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                ) { Text("⚙  Pengaturan Accessibility") }

                Spacer(Modifier.weight(1f))
                Text("MVP • Voice command interface", color = Color(0xFF61718F), style = MaterialTheme.typography.labelSmall)
                Text("Catatan: status saat ini berupa respons perintah. Eksekusi aksi aplikasi akan dikembangkan bertahap.", color = Color(0xFF7F8EAA), style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

private fun acknowledgement(command: String): String {
    val text = command.lowercase(Locale.ROOT)
    return when {
        "tambah" in text || "tambahkan" in text || "overlay" in text -> "Baiklah, saya akan memproses perintah: $command"
        "buka capcut" in text -> "Baiklah, saya akan membuka CapCut."
        "buka youtube" in text -> "Baiklah, saya akan membuka YouTube."
        else -> "Baiklah, saya memahami perintah: $command"
    }
}

private fun startSpeech(
    context: android.content.Context,
    onText: (String) -> Unit,
    onStatus: (String) -> Unit,
    onListening: (Boolean) -> Unit
) {
    if (!SpeechRecognizer.isRecognitionAvailable(context)) {
        onStatus("Speech recognition tidak tersedia di perangkat ini.")
        return
    }
    val recognizer = SpeechRecognizer.createSpeechRecognizer(context)
    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        putExtra(RecognizerIntent.EXTRA_LANGUAGE, "id-ID")
        putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "id-ID")
        putExtra(RecognizerIntent.EXTRA_PROMPT, "Ucapkan perintah")
    }
    recognizer.setRecognitionListener(object : RecognitionListener {
        override fun onReadyForSpeech(params: Bundle?) { onStatus("Silakan bicara…"); onListening(true) }
        override fun onBeginningOfSpeech() { onStatus("Mendengarkan…") }
        override fun onRmsChanged(rmsdB: Float) {}
        override fun onBufferReceived(buffer: ByteArray?) {}
        override fun onEndOfSpeech() { onStatus("Memproses suara…") }
        override fun onError(error: Int) { onStatus("Speech error ($error). Coba lagi."); onListening(false); recognizer.destroy() }
        override fun onResults(results: Bundle?) {
            val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
            val result = matches?.firstOrNull()
            if (result != null) onText(result) else onStatus("Suara belum dikenali.")
            onListening(false)
            recognizer.destroy()
        }
        override fun onPartialResults(partialResults: Bundle?) {}
        override fun onEvent(eventType: Int, params: Bundle?) {}
    })
    onListening(true)
    recognizer.startListening(intent)
}
