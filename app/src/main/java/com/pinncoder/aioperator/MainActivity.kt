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
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { OperatorScreen() }
    }
}

@Composable
private fun OperatorScreen() {
    val context = LocalContext.current
    var heard by remember { mutableStateOf("Belum ada perintah") }
    var status by remember { mutableStateOf("Siap. Tekan tombol lalu bicara.") }
    var listening by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) startSpeech(context, { heard = it; status = acknowledgement(it); busy = true }, { status = it; busy = false }, { listening = it })
        else status = "Izin mikrofon ditolak."
    }

    MaterialTheme {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(
                Modifier.fillMaxSize().padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text("AI Operator", style = MaterialTheme.typography.headlineLarge)
                Text("Asisten HP berbasis perintah suara")
                Text("Perintah terakhir:", style = MaterialTheme.typography.titleMedium)
                Text(heard, style = MaterialTheme.typography.bodyLarge)
                Card(
                    Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (busy) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(if (busy) "STATUS" else "RESPONS", style = MaterialTheme.typography.labelMedium)
                        Text(status, style = MaterialTheme.typography.titleLarge)
                    }
                }
                Button(onClick = {
                    if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                        startSpeech(context, { heard = it; status = acknowledgement(it); busy = true }, { status = it; busy = false }, { listening = it })
                    } else permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                }, enabled = !listening) {
                    Text(if (listening) "Mendengarkan…" else "🎙 Bicara")
                }
                OutlinedButton(onClick = {
                    context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                }) { Text("Aktifkan Accessibility Service") }
                Text("Respons saat ini adalah pengakuan perintah. Aksi otomatis dan konfirmasi keberhasilan baru ditambahkan setelah eksekutor tersedia.")
            }
        }
    }
}

private fun acknowledgement(command: String): String {
    val text = command.lowercase(Locale.ROOT)
    return when {
        "tambah" in text || "tambahkan" in text || "overlay" in text ->
            "Baiklah, saya akan memproses perintah: $command"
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
