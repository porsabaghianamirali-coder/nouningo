package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Spellcheck
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import kotlinx.coroutines.launch

private enum class TutorMode(val title: String, val intro: String) {
    CHAT("چت هوشمند", "با معلم هوشمند انگلیسی گفتگو کن."),
    GRAMMAR("تصحیح گرامر", "جمله انگلیسی‌ات را بنویس یا با میکروفون بگو تا اصلاح شود."),
    SPEAKING("تمرین مکالمه", "به انگلیسی پاسخ بده؛ می‌توانی از میکروفون استفاده کنی."),
    LESSON("درس اختصاصی", "موضوع درس را بنویس تا Gemini متناسب با سطح تو درس بسازد.")
}

private data class TutorMessage(val text: String, val fromUser: Boolean)

@Composable
fun AiTutorScreen(userLevel: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val levels = listOf("A1", "A2", "B1", "B2", "C1", "C2")
    var selectedLevel by rememberSaveable { mutableStateOf(userLevel.takeIf { it in levels } ?: "A2") }
    var selectedMode by rememberSaveable { mutableStateOf(TutorMode.CHAT) }
    var inputText by rememberSaveable { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var isListening by remember { mutableStateOf(false) }
    var notice by remember { mutableStateOf<String?>(null) }
    val messages = remember { mutableStateListOf<TutorMessage>() }
    val listState = rememberLazyListState()
    val model = remember {
        Firebase.ai(backend = GenerativeBackend.googleAI())
            .generativeModel("gemini-4-hydrogen")
    }
    val speechRecognizer = remember(context) {
        if (SpeechRecognizer.isRecognitionAvailable(context)) SpeechRecognizer.createSpeechRecognizer(context) else null
    }
    DisposableEffect(speechRecognizer) { onDispose { speechRecognizer?.destroy() } }

    fun beginListening() {
        if (speechRecognizer == null) {
            notice = "تشخیص گفتار روی این دستگاه در دسترس نیست."
            return
        }
        isListening = true
        speechRecognizer.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {}
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() { isListening = false }
            override fun onError(error: Int) { isListening = false; notice = "گفتار تشخیص داده نشد؛ دوباره امتحان کن." }
            override fun onResults(results: Bundle?) {
                isListening = false
                inputText = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()
                notice = "متن تشخیص داده شد؛ آن را بررسی و ارسال کن."
            }
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-US")
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
        }
        speechRecognizer.startListening(intent)
    }

    val microphonePermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) beginListening() else notice = "برای استفاده از میکروفون باید مجوز ضبط صدا را بدهی."
    }

    LaunchedEffect(messages.size, isLoading) {
        val count = messages.size + if (isLoading) 1 else 0
        if (count > 0) listState.animateScrollToItem(count - 1)
    }

    fun sendMessage() {
        val question = inputText.trim()
        if (question.isEmpty() || isLoading) return
        val history = messages.takeLast(10).toList()
        messages.add(TutorMessage(question, true))
        inputText = ""
        notice = null
        isLoading = true
        val level = selectedLevel
        val mode = selectedMode
        scope.launch {
            try {
                val instructions = when (mode) {
                    TutorMode.CHAT -> "Have a friendly English conversation at the learner's CEFR level. Use clear English, explain in Persian when useful, and ask one natural follow-up question."
                    TutorMode.GRAMMAR -> "Act as an expert grammar teacher. Return the corrected sentence, explain the errors in Persian, give one natural example, and ask a short practice question. If already correct, explain why."
                    TutorMode.SPEAKING -> "Run an interactive English speaking role-play. Respond naturally in English, keep each turn concise, ask one question at a time, then give gentle corrections and useful phrases in Persian."
                    TutorMode.LESSON -> "Create a substantial practical lesson for this CEFR level. Include objectives, explanation, vocabulary with Persian meanings, grammar and examples, a short listening script, speaking prompts, and a 5-question quiz with answer key."
                }
                val historyText = if (mode == TutorMode.CHAT || mode == TutorMode.SPEAKING) {
                    history.joinToString("\n") { (if (it.fromUser) "Student" else "Tutor") + ": " + it.text }.takeLast(7000)
                } else ""
                val prompt = buildString {
                    append("You are Nouningo's kind, accurate English tutor.\n")
                    append("Learner CEFR level: ").append(level).append(".\n")
                    append("Activity: ").append(mode.title).append(".\n")
                    append("Instructions: ").append(instructions).append("\n")
                    if (historyText.isNotBlank()) append("Recent conversation:\n").append(historyText).append("\n")
                    append("Student's latest message: ").append(question).append("\n")
                    append("Reply in a readable, structured format. The app converts microphone speech to text.")
                }
                val response = model.generateContent(prompt)
                messages.add(TutorMessage(response.text?.trim().takeUnless { it.isNullOrBlank() } ?: "پاسخی دریافت نشد؛ دوباره تلاش کن.", false))
            } catch (error: Exception) {
                val details = error.localizedMessage.orEmpty()
                val friendly = when {
                    details.contains("app check", ignoreCase = true) -> "اتصال امن Gemini هنوز در Firebase کامل نشده است. بخش AI Logic و App Check پروژه را فعال کن."
                    details.contains("not found", ignoreCase = true) -> "مدل یا سرویس Gemini در پروژه فعال نیست. تنظیمات AI Logic در Firebase را بررسی کن."
                    else -> "ارتباط با Gemini برقرار نشد. اینترنت و فعال‌بودن Firebase AI Logic را بررسی کن. (" + details.take(140) + ")"
                }
                messages.add(TutorMessage(friendly, false))
            } finally { isLoading = false }
        }
    }

    Column(
        modifier = modifier.fillMaxSize().widthIn(max = 920.dp).imePadding().padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        Surface(shape = RoundedCornerShape(22.dp), color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.62f), modifier = Modifier.fillMaxWidth()) {
            Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primary, modifier = Modifier.size(46.dp)) {
                    Box(contentAlignment = Alignment.Center) { Icon(Icons.Rounded.AutoAwesome, null, tint = Color.White) }
                }
                Column(Modifier.weight(1f)) {
                    Text("معلم هوشمند Nouningo", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                    Text("Gemini • سطح " + selectedLevel, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            TutorMode.entries.forEach { mode ->
                FilterChip(
                    selected = selectedMode == mode,
                    onClick = { if (selectedMode != mode) { selectedMode = mode; messages.clear(); notice = null } },
                    label = { Text(mode.title, style = MaterialTheme.typography.labelSmall) },
                    leadingIcon = if (selectedMode == mode) ({ Icon(Icons.Rounded.AutoAwesome, null, Modifier.size(15.dp)) }) else null
                )
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            Text("سطح:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            levels.forEach { level ->
                FilterChip(selected = selectedLevel == level, onClick = { selectedLevel = level }, label = { Text(level) }, modifier = Modifier.testTag("ai_level_" + level))
            }
        }

        Surface(shape = RoundedCornerShape(13.dp), color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f), modifier = Modifier.fillMaxWidth()) {
            Text(selectedMode.intro, Modifier.padding(horizontal = 12.dp, vertical = 8.dp), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        if (messages.isEmpty()) {
            Column(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    when (selectedMode) {
                        TutorMode.CHAT -> Icons.Rounded.ChatBubbleOutline
                        TutorMode.GRAMMAR -> Icons.Rounded.Spellcheck
                        TutorMode.SPEAKING -> Icons.Rounded.Mic
                        TutorMode.LESSON -> Icons.Rounded.School
                    },
                    null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(52.dp)
                )
                Spacer(Modifier.size(10.dp))
                Text("از اینجا شروع کنیم!", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    when (selectedMode) {
                        TutorMode.CHAT -> "مثلاً: Let's talk about my hobbies."
                        TutorMode.GRAMMAR -> "مثلاً: She go to school every day."
                        TutorMode.SPEAKING -> "مثلاً: Let's practice ordering food."
                        TutorMode.LESSON -> "مثلاً: زمان حال کامل یا مکالمه در سفر"
                    },
                    style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                state = listState, modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                items(messages) { message ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = if (message.fromUser) Arrangement.Start else Arrangement.End) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = if (message.fromUser) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.widthIn(max = 720.dp)
                        ) {
                            Text(message.text, Modifier.padding(13.dp), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
                if (isLoading) item {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                        Text("Gemini در حال پاسخ‌گویی است…", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        notice?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }

        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            IconButton(
                onClick = {
                    if (isListening) { speechRecognizer?.stopListening(); isListening = false }
                    else if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) beginListening()
                    else microphonePermission.launch(Manifest.permission.RECORD_AUDIO)
                },
                enabled = !isLoading,
                modifier = Modifier.size(46.dp).clip(CircleShape).background(MaterialTheme.colorScheme.secondaryContainer)
            ) {
                Icon(if (isListening) Icons.Rounded.Stop else Icons.Rounded.Mic, if (isListening) "توقف ضبط" else "ورودی صوتی", tint = MaterialTheme.colorScheme.onSecondaryContainer)
            }
            OutlinedTextField(
                value = inputText, onValueChange = { inputText = it }, modifier = Modifier.weight(1f),
                placeholder = { Text("پیام یا موضوع خود را بنویس…") }, maxLines = 4,
                shape = RoundedCornerShape(18.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { sendMessage() })
            )
            IconButton(
                onClick = { sendMessage() }, enabled = inputText.isNotBlank() && !isLoading,
                modifier = Modifier.size(46.dp).clip(CircleShape).background(if (inputText.isNotBlank() && !isLoading) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Icon(Icons.AutoMirrored.Rounded.Send, "ارسال", tint = if (inputText.isNotBlank() && !isLoading) Color.White else MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
