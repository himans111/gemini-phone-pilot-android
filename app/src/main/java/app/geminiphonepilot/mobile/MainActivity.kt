package app.geminiphonepilot.mobile

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.geminiphonepilot.mobile.core.ApiKeyVault
import app.geminiphonepilot.mobile.core.GeminiTextClient
import kotlinx.coroutines.launch
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { GeminiPhonePilotApp() }
    }
}

private data class ChatMessage(
    val id: Long,
    val text: String,
    val fromUser: Boolean
)

@Composable
private fun GeminiPhonePilotApp() {
    val context = LocalContext.current
    val vault = remember { ApiKeyVault(context) }
    val scope = rememberCoroutineScope()
    val messages = remember {
        mutableStateListOf(
            ChatMessage(
                id = 1L,
                text = "नमस्ते! मैं Gemini Phone Pilot हूँ। अभी मैं Gemini से सवाल-जवाब कर सकता हूँ। फोन पर वास्तविक actions अगले चरणों में permission और verification के साथ जोड़े जाएँगे।",
                fromUser = false
            )
        )
    }

    var apiKeyInput by remember { mutableStateOf(vault.read().orEmpty()) }
    var draft by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("तैयार") }
    var isSending by remember { mutableStateOf(false) }
    var keySaved by remember { mutableStateOf(!vault.read().isNullOrBlank()) }
    var nextId by remember { mutableStateOf(2L) }

    val voiceLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spokenText = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
            if (!spokenText.isNullOrBlank()) {
                draft = listOf(draft.trim(), spokenText.trim())
                    .filter { it.isNotBlank() }
                    .joinToString(" ")
                status = "आवाज़ से टेक्स्ट प्राप्त हुआ"
            }
        }
    }

    val tts = remember { TextToSpeech(context) { } }
    DisposableEffect(tts) {
        onDispose {
            tts.stop()
            tts.shutdown()
        }
    }

    fun speak(text: String) {
        tts.language = Locale.forLanguageTag("hi-IN")
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "gemini-phone-pilot-response")
    }

    fun sendMessage() {
        val prompt = draft.trim()
        val key = vault.read().orEmpty().ifBlank { apiKeyInput.trim() }
        if (prompt.isBlank() || isSending) return
        if (key.isBlank()) {
            status = "पहले Gemini API key सेव करें"
            return
        }

        messages.add(ChatMessage(nextId++, prompt, true))
        draft = ""
        isSending = true
        status = "Gemini से उत्तर लिया जा रहा है…"

        scope.launch {
            try {
                val answer = GeminiTextClient(key).answer(prompt)
                messages.add(ChatMessage(nextId++, answer, false))
                status = "उत्तर तैयार"
            } catch (exception: Exception) {
                val safeMessage = exception.message
                    ?.substringBefore("\n")
                    ?.take(220)
                    ?: "अनजान त्रुटि।"
                messages.add(
                    ChatMessage(
                        nextId++,
                        "माफ़ कीजिए, अनुरोध पूरा नहीं हुआ। $safeMessage",
                        false
                    )
                )
                status = "अनुरोध विफल"
            } finally {
                isSending = false
            }
        }
    }

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Color(0xFF9AB8FF),
            secondary = Color(0xFF75D9CE),
            background = Color(0xFF080D19),
            surface = Color(0xFF131C2D),
            onPrimary = Color(0xFF071226),
            onBackground = Color(0xFFE8EEFA),
            onSurface = Color(0xFFE8EEFA)
        )
    ) {
        Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFF080D19)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF111D34), Color(0xFF080D19), Color(0xFF10192B))
                        )
                    )
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            "GEMINI PHONE PILOT",
                            color = Color(0xFF9AB8FF),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp
                        )
                        Text(
                            "आपका AI फोन सहायक",
                            color = Color(0xFFF1F5FF),
                            fontSize = 23.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFF183B3A)
                    ) {
                        Text(
                            "AI",
                            modifier = Modifier.padding(horizontal = 15.dp, vertical = 10.dp),
                            color = Color(0xFF8EE7D8),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF141F33))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Gemini API key", fontWeight = FontWeight.SemiBold)
                            Text(
                                if (keySaved) "सुरक्षित रूप से सेव" else "सेटअप बाकी",
                                color = if (keySaved) Color(0xFF8EE7D8) else Color(0xFFFFC77B),
                                fontSize = 12.sp
                            )
                        }
                        OutlinedTextField(
                            value = apiKeyInput,
                            onValueChange = { apiKeyInput = it; keySaved = false },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            label = { Text("Google AI Studio API key") },
                            placeholder = { Text("अपनी API key यहाँ paste करें") },
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            shape = RoundedCornerShape(14.dp)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    runCatching { vault.save(apiKeyInput) }
                                        .onSuccess {
                                            keySaved = true
                                            status = "API key इस डिवाइस पर encrypted रूप में सेव हुई"
                                        }
                                        .onFailure {
                                            status = "Key सेव नहीं हुई। दोबारा प्रयास करें।"
                                        }
                                },
                                enabled = apiKeyInput.isNotBlank(),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF9AB8FF))
                            ) {
                                Text("Key सेव करें", color = Color(0xFF071226))
                            }
                            OutlinedButton(
                                onClick = {
                                    vault.clear()
                                    apiKeyInput = ""
                                    keySaved = false
                                    status = "सेव की गई API key हटा दी गई"
                                },
                                enabled = keySaved
                            ) {
                                Text("हटाएँ")
                            }
                        }
                        Text(
                            "Key GitHub में नहीं रखी जाती। Public APK में कोई key शामिल नहीं है।",
                            color = Color(0xFF9AA9C2),
                            fontSize = 11.sp
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("बातचीत", fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Text(status, color = Color(0xFF9AA9C2), fontSize = 11.sp)
                }

                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(messages, key = { it.id }) { message ->
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = if (message.fromUser) Alignment.End else Alignment.Start
                        ) {
                            Card(
                                shape = RoundedCornerShape(
                                    topStart = 18.dp,
                                    topEnd = 18.dp,
                                    bottomStart = if (message.fromUser) 18.dp else 5.dp,
                                    bottomEnd = if (message.fromUser) 5.dp else 18.dp
                                ),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (message.fromUser) Color(0xFF29446F) else Color(0xFF17243A)
                                )
                            ) {
                                Text(
                                    message.text,
                                    modifier = Modifier.padding(14.dp),
                                    color = Color(0xFFEAF0FC),
                                    fontSize = 14.sp,
                                    lineHeight = 21.sp
                                )
                            }
                            if (!message.fromUser) {
                                OutlinedButton(
                                    onClick = { speak(message.text) },
                                    modifier = Modifier.padding(top = 3.dp)
                                ) {
                                    Text("🔊 सुनें", fontSize = 11.sp)
                                }
                            }
                        }
                    }
                    if (isSending) {
                        item {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = Color(0xFF9AB8FF)
                                )
                                Text("Gemini सोच रहा है…", color = Color(0xFF9AA9C2), fontSize = 12.sp)
                            }
                        }
                    }
                }

                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF141F33))
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = draft,
                            onValueChange = { draft = it },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("हिंदी या English में बोलें / लिखें…") },
                            minLines = 2,
                            maxLines = 4,
                            shape = RoundedCornerShape(16.dp)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                        putExtra(
                                            RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                                            RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                                        )
                                        putExtra(RecognizerIntent.EXTRA_LANGUAGE, "hi-IN")
                                        putExtra(RecognizerIntent.EXTRA_PROMPT, "अपना सवाल बोलें")
                                    }
                                    try {
                                        voiceLauncher.launch(intent)
                                    } catch (_: ActivityNotFoundException) {
                                        status = "इस डिवाइस पर Speech Recognition उपलब्ध नहीं है"
                                    }
                                },
                                enabled = !isSending
                            ) {
                                Text("🎙 बोलें")
                            }
                            Spacer(modifier = Modifier.weight(1f))
                            Button(
                                onClick = { sendMessage() },
                                enabled = draft.isNotBlank() && !isSending,
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF9AB8FF))
                            ) {
                                Text("भेजें  ➤", color = Color(0xFF071226), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                Text(
                    "प्रारंभिक संस्करण • फोन नियंत्रण अभी सक्रिय नहीं है",
                    modifier = Modifier.fillMaxWidth(),
                    color = Color(0xFF71819B),
                    fontSize = 10.sp
                )
            }
        }
    }
}
