package com.gaghacks.talkiescenegenerator

import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.google.android.gms.tasks.Task
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.Text
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class MainActivity : ComponentActivity() {
    private var incomingUris by mutableStateOf<List<Uri>>(emptyList())
    private val http = OkHttpClient.Builder().callTimeout(45, TimeUnit.SECONDS).build()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        collectUris(intent)
        setContent { Screen(incomingUris) }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        collectUris(intent)
    }

    private fun collectUris(intent: Intent?) {
        incomingUris = when (intent?.action) {
            Intent.ACTION_SEND -> listOfNotNull(intent.getParcelableExtra(Intent.EXTRA_STREAM))
            Intent.ACTION_SEND_MULTIPLE -> {
                @Suppress("DEPRECATION")
                intent.getParcelableArrayListExtra<Uri>(Intent.EXTRA_STREAM)?.toList().orEmpty()
            }
            else -> emptyList()
        }
    }

    @Composable
    private fun Screen(uris: List<Uri>) {
        var chat by remember { mutableStateOf("") }
        var prompt by remember { mutableStateOf("") }
        var apiKey by remember { mutableStateOf("0000000000") }
        var explicit by remember { mutableStateOf(false) }
        var adultConfirmed by remember { mutableStateOf(false) }
        var busy by remember { mutableStateOf(false) }
        var status by remember { mutableStateOf("Share Talkie screenshots to this app to begin.") }
        var imageUrl by remember { mutableStateOf<String?>(null) }
        val scope = rememberCoroutineScope()

        MaterialTheme {
            Scaffold { padding ->
                Column(Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Talkie Scene Generator", style = MaterialTheme.typography.headlineSmall)
                    Text("Turn roleplay screenshots into illustrated scenes.")
                    if (uris.isNotEmpty()) Button(enabled = !busy, onClick = {
                        busy = true
                        scope.launch {
                            try {
                                chat = withContext(Dispatchers.IO) { readScreenshots(uris) }
                                prompt = makePrompt(chat)
                                status = "Text extracted. Review and edit the scene prompt."
                            } catch (e: Exception) { status = "OCR failed: ${e.message}" }
                            finally { busy = false }
                        }
                    }, modifier = Modifier.fillMaxWidth()) { Text("Read ${uris.size} shared screenshot(s)") }
                    OutlinedTextField(chat, { chat = it }, label = { Text("Conversation text (editable)") }, modifier = Modifier.fillMaxWidth(), minLines = 4)
                    OutlinedTextField(prompt, { prompt = it }, label = { Text("Scene prompt (editable)") }, modifier = Modifier.fillMaxWidth(), minLines = 4)
                    OutlinedTextField(apiKey, { apiKey = it }, label = { Text("AI Horde API key (optional)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    Text("Anonymous access uses 0000000000 and may wait longer.")
                    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        Checkbox(adultConfirmed, { adultConfirmed = it })
                        Text("I confirm every depicted character is clearly 18 or older.")
                    }
                    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        Checkbox(explicit, { explicit = it }, enabled = adultConfirmed)
                        Text("Adult-only NSFW generation")
                    }
                    Text("Explicit mode is blocked when the OCR text contains school-age or age-ambiguous cues. The checkbox is not age verification.", style = MaterialTheme.typography.bodySmall)
                    Button(enabled = !busy && prompt.isNotBlank() && (!explicit || adultConfirmed), onClick = {
                        busy = true
                        imageUrl = null
                        scope.launch {
                            try {
                                if (explicit && hasAgeRisk(chat)) error("Explicit mode blocked because this chat contains school-age or age-ambiguous cues.")
                                status = "Submitting to AI Horde…"
                                imageUrl = withContext(Dispatchers.IO) { generate(prompt, apiKey.ifBlank { "0000000000" }, explicit) }
                                status = "Image generated. Long-press it to save or share."
                            } catch (e: Exception) { status = "Generation failed: ${e.message}" }
                            finally { busy = false }
                        }
                    }, modifier = Modifier.fillMaxWidth()) { Text(if (busy) "Working…" else "Generate scene") }
                    if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
                    Text(status)
                    imageUrl?.let { AsyncImage(model = it, contentDescription = "Generated scene", modifier = Modifier.fillMaxWidth().heightIn(min = 240.dp)) }
                    Text("Privacy: screenshots are OCR-processed on-device, but the prompt is sent to volunteer AI Horde workers. Avoid private or identifying details.", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }

    private suspend fun readScreenshots(uris: List<Uri>): String {
        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        return try {
            uris.mapNotNull { uri ->
                val bitmap = contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) } ?: return@mapNotNull null
                recognizer.process(InputImage.fromBitmap(bitmap, 0)).await().text
            }.joinToString("\n\n--- Screenshot ---\n\n")
        } finally { recognizer.close() }
    }

    private suspend fun Task<Text>.await(): Text = suspendCancellableCoroutine { c ->
        addOnSuccessListener { if (c.isActive) c.resume(it) }
        addOnFailureListener { if (c.isActive) c.resumeWithException(it) }
    }

    private fun hasAgeRisk(text: String): Boolean {
        val terms = listOf("high school", "middle school", "schoolgirl", "schoolboy", "student", "classmate", "teen", "underage", "minor", "freshman", "sophomore", "homeroom", "school uniform")
        val lower = text.lowercase()
        return terms.any { it in lower }
    }

    private fun makePrompt(chat: String): String =
        "Create one polished anime illustration of the most recent scene described below. Preserve characters, clothing, expressions, body language, setting and camera composition. No text, captions, speech bubbles, watermark or invented characters. Stay faithful to the described action. If anyone may be under 18 or age is unclear, depict a fully clothed, non-sexual scene.\n\nROLEPLAY CONTEXT:\n" + chat.take(7000)

    private fun generate(prompt: String, key: String, nsfw: Boolean): String {
        val payload = JSONObject().apply {
            put("prompt", prompt)
            put("params", JSONObject().apply {
                put("sampler_name", "k_euler"); put("cfg_scale", 7.0); put("steps", 25)
                put("width", 512); put("height", 768); put("n", 1)
            })
            put("nsfw", nsfw); put("censor_nsfw", !nsfw)
            put("trusted_workers", true); put("slow_workers", true); put("r2", true); put("shared", false)
        }.toString()
        val submit = Request.Builder().url("https://aihorde.net/api/v2/generate/async")
            .header("apikey", key).header("Client-Agent", "TalkieSceneGenerator:0.1.0:android")
            .post(payload.toRequestBody("application/json".toMediaType())).build()
        val id = http.newCall(submit).execute().use { res ->
            val data = res.body?.string().orEmpty()
            if (!res.isSuccessful) error("AI Horde ${res.code}: $data")
            JSONObject(data).optString("id").takeIf { it.isNotBlank() } ?: error("No request ID returned")
        }
        repeat(120) {
            Thread.sleep(5000)
            val req = Request.Builder().url("https://aihorde.net/api/v2/generate/status/$id")
                .header("apikey", key).header("Client-Agent", "TalkieSceneGenerator:0.1.0:android").get().build()
            http.newCall(req).execute().use { res ->
                val data = res.body?.string().orEmpty()
                if (!res.isSuccessful) error("AI Horde status ${res.code}: $data")
                val json = JSONObject(data)
                val gens = json.optJSONArray("generations")
                if (gens != null && gens.length() > 0) return gens.getJSONObject(0).optString("img")
                if (json.optBoolean("faulted")) error("AI Horde could not complete this request")
            }
        }
        error("Timed out waiting for a worker. Try again later.")
    }
}
