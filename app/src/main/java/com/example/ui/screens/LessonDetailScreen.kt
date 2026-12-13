package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.SlowMotionVideo
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.Lesson
import com.example.data.LessonItem
import com.example.data.SkillType
import com.example.data.SpeechAudioManager
import com.example.ui.theme.DangerRose
import com.example.ui.theme.PlusJakartaFontFamily
import com.example.ui.theme.SuccessMint

@Composable
fun LessonDetailScreen(
    lesson: Lesson,
    isCompleted: Boolean,
    audioManager: SpeechAudioManager,
    onCompleteLesson: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val accent = skillColor(lesson.skill)
    val context = LocalContext.current

    // Quiz state
    var selectedQuizOption by remember(lesson.id) { mutableIntStateOf(-1) }
    var quizSubmitted by remember(lesson.id) { mutableStateOf(false) }

    // Speaking SpeechRecognizer state
    var activeSpeakingIndex by remember(lesson.id) { mutableIntStateOf(-1) }
    var isListeningMic by remember(lesson.id) { mutableStateOf(false) }
    var spokenText by remember(lesson.id) { mutableStateOf<String?>(null) }
    var speechFeedback by remember(lesson.id) { mutableStateOf<String?>(null) }
    var micPermissionNotice by remember(lesson.id) { mutableStateOf<String?>(null) }

    val speechRecognizer = remember(context) {
        if (SpeechRecognizer.isRecognitionAvailable(context)) {
            SpeechRecognizer.createSpeechRecognizer(context)
        } else null
    }

    DisposableEffect(speechRecognizer) {
        onDispose {
            audioManager.stop()
            speechRecognizer?.destroy()
        }
    }

    fun startSpeechRecognition(targetPhrase: String, itemIndex: Int) {
        if (speechRecognizer == null) {
            speechFeedback = "سرویس تشخیص گفتار روی این دستگاه در دسترس نیست؛ می‌توانید با دکمه تلفظ صوتی تمرین کنید."
            return
        }
        activeSpeakingIndex = itemIndex
        spokenText = null
        speechFeedback = "در حال گوش دادن... لطفاً جمله انگلیسی را با صدای واضح بخوانید."
        isListeningMic = true

        speechRecognizer.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {}
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() { isListeningMic = false }
            override fun onError(error: Int) {
                isListeningMic = false
                speechFeedback = "صدایی دریافت نشد یا خطا رخ داد؛ دوباره روی دکمه میکروفون بزنید."
            }
            override fun onResults(results: Bundle?) {
                isListeningMic = false
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val best = matches?.firstOrNull().orEmpty()
                spokenText = best
                val targetWords = targetPhrase.lowercase()
                    .replace(Regex("[^a-z\\s]"), "")
                    .split(Regex("\\s+"))
                    .filter { it.isNotBlank() }
                val spokenWords = best.lowercase()
                    .replace(Regex("[^a-z\\s]"), "")
                    .split(Regex("\\s+"))
                    .toSet()
                val matched = targetWords.count { it in spokenWords }
                val score = if (targetWords.isEmpty()) 0 else (matched * 100) / targetWords.size
                speechFeedback = when {
                    score >= 75 -> "عالی بود! تطابق تلفظ شما: $score٪"
                    score >= 45 -> "خوب است! تطابق $score٪ — یک بار دیگر آهسته‌تر تکرار کنید."
                    else -> "تطابق $score٪ — ابتدا به تلفظ صوتی گوش دهید و سپس دوباره امتحان کنید."
                }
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

    var pendingSpeakingTarget by remember { mutableStateOf<Pair<String, Int>?>(null) }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            micPermissionNotice = null
            pendingSpeakingTarget?.let { (phrase, idx) ->
                startSpeechRecognition(phrase, idx)
            }
        } else {
            micPermissionNotice = "برای تمرین مکالمه با میکروفون نیاز به مجوز ضبط صدا است؛ همچنان می‌توانید از پخش صوتی استفاده کنید."
        }
        pendingSpeakingTarget = null
    }

    fun requestSpeakPractice(phrase: String, index: Int) {
        val hasPerm = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (hasPerm) {
            startSpeechRecognition(phrase, index)
        } else {
            pendingSpeakingTarget = phrase to index
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 880.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Back header & lesson intro
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("lesson_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "بازگشت به فهرست درس‌ها"
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = accent.copy(alpha = 0.15f)
                        ) {
                            Text(
                                text = "${lesson.skill.persianTitle} • سطح ${lesson.level}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = accent,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }
                        if (isCompleted) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = SuccessMint.copy(alpha = 0.16f)
                            ) {
                                Text(
                                    text = "تکمیل‌شده",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = SuccessMint,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }

                    Text(
                        text = "درس ${lesson.lessonNumber}: ${lesson.titleFa}",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Text(
                            text = lesson.titleEn,
                            fontFamily = PlusJakartaFontFamily,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = accent
                        )
                    }
                    Text(
                        text = lesson.introFa,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Audio Script Player for Listening lessons
            if (!lesson.audioTranscript.isNullOrBlank()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = accent.copy(alpha = 0.1f),
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Headphones,
                                    contentDescription = null,
                                    tint = accent
                                )
                                Text(
                                    text = "فایل شنیداری درس (Audio Script)",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                Text(
                                    text = lesson.audioTranscript,
                                    fontFamily = PlusJakartaFontFamily,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = { audioManager.speak(lesson.audioTranscript, slow = false) },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = accent),
                                    modifier = Modifier.testTag("listening_play_normal")
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("پخش عادی")
                                }
                                OutlinedButton(
                                    onClick = { audioManager.speak(lesson.audioTranscript, slow = true) },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.testTag("listening_play_slow")
                                ) {
                                    Icon(Icons.Rounded.SlowMotionVideo, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("پخش آهسته")
                                }
                            }
                        }
                    }
                }
            }

            if (micPermissionNotice != null) {
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.error.copy(alpha = 0.12f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = micPermissionNotice!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }

            // Words / Phrases / Grammar Items
            itemsIndexed(lesson.items) { index, item ->
                LessonItemCard(
                    item = item,
                    accent = accent,
                    showSpeakingMic = lesson.skill == SkillType.SPEAKING,
                    isThisItemListening = isListeningMic && activeSpeakingIndex == index,
                    spokenResult = if (activeSpeakingIndex == index) spokenText else null,
                    feedbackResult = if (activeSpeakingIndex == index) speechFeedback else null,
                    onSpeakNormal = { audioManager.speak(item.term, slow = false) },
                    onSpeakExample = { audioManager.speak(item.exampleEn, slow = false) },
                    onMicPractice = {
                        if (isListeningMic) {
                            speechRecognizer?.stopListening()
                            isListeningMic = false
                        } else {
                            requestSpeakPractice(item.term, index)
                        }
                    }
                )
            }

            // Integrated five-part lesson curriculum
            lesson.sections.forEachIndexed { sectionIndex, section ->
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.30f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "${sectionIndex + 1}. ${section.titleFa} • ${section.titleEn}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = accent
                            )
                            Text(
                                text = section.explanationFa,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                Text(
                                    text = section.practiceText,
                                    fontFamily = PlusJakartaFontFamily,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            if (section.titleEn == "Listening" || section.titleEn == "Dictation") {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    FilledTonalButton(onClick = { audioManager.speak(section.practiceText, slow = false) }) {
                                        Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null)
                                        Spacer(Modifier.width(6.dp))
                                        Text("پخش متن")
                                    }
                                    OutlinedButton(onClick = { audioManager.speak(section.practiceText, slow = true) }) {
                                        Icon(Icons.Rounded.SlowMotionVideo, contentDescription = null)
                                        Spacer(Modifier.width(6.dp))
                                        Text("پخش آهسته")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Mini Interactive Quiz
            item {
                val quiz = lesson.quiz
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.2.dp, accent.copy(alpha = 0.4f)),
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "آزمونک سریع پایان درس",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = accent
                        )
                        Text(
                            text = quiz.questionFa,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        quiz.options.forEachIndexed { idx, option ->
                            val isSelected = selectedQuizOption == idx
                            val isCorrect = idx == quiz.correctIndex
                            val borderColor = when {
                                quizSubmitted && isCorrect -> SuccessMint
                                quizSubmitted && isSelected && !isCorrect -> DangerRose
                                isSelected -> accent
                                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                            }
                            val bgColor = when {
                                quizSubmitted && isCorrect -> SuccessMint.copy(alpha = 0.14f)
                                quizSubmitted && isSelected && !isCorrect -> DangerRose.copy(alpha = 0.12f)
                                isSelected -> accent.copy(alpha = 0.1f)
                                else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                            }
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = bgColor,
                                border = BorderStroke(1.3.dp, borderColor),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable {
                                        selectedQuizOption = idx
                                        quizSubmitted = true
                                    }
                                    .testTag("quiz_option_$idx")
                            ) {
                                Text(
                                    text = option,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(14.dp)
                                )
                            }
                        }

                        if (quizSubmitted) {
                            val gotItRight = selectedQuizOption == quiz.correctIndex
                            Text(
                                text = if (gotItRight) "کاملاً درست! عالی عمل کردی." else "پاسخ صحیح گزینه سبز رنگ است؛ نکته را مرور کن و ادامه بده.",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = if (gotItRight) SuccessMint else DangerRose
                            )
                        }

                        Button(
                            onClick = { onCompleteLesson(lesson.id) },
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isCompleted) SuccessMint else accent
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("complete_lesson_button")
                        ) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (isCompleted) "این درس تکمیل شده است" else "ثبت تکمیل درس در پروفایل",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LessonItemCard(
    item: LessonItem,
    accent: Color,
    showSpeakingMic: Boolean,
    isThisItemListening: Boolean,
    spokenResult: String?,
    feedbackResult: String?,
    onSpeakNormal: () -> Unit,
    onSpeakExample: () -> Unit,
    onMicPractice: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.term,
                            fontFamily = PlusJakartaFontFamily,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (item.phonetic.isNotBlank()) {
                            Text(
                                text = item.phonetic,
                                fontFamily = PlusJakartaFontFamily,
                                style = MaterialTheme.typography.bodySmall,
                                color = accent,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                IconButton(
                    onClick = onSpeakNormal,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.14f))
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = "پخش تلفظ",
                        tint = accent
                    )
                }
            }

            Text(
                text = item.persianMeaning,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            // Example box
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Text(
                                text = item.exampleEn,
                                fontFamily = PlusJakartaFontFamily,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        IconButton(
                            onClick = onSpeakExample,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = "پخش مثال",
                                tint = accent,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Text(
                        text = item.exampleFa,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (!item.tipFa.isNullOrBlank()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lightbulb,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = item.tipFa,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (showSpeakingMic) {
                FilledTonalButton(
                    onClick = onMicPractice,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("speaking_mic_button")
                ) {
                    Icon(
                        imageVector = if (isThisItemListening) Icons.Rounded.Stop else Icons.Rounded.Mic,
                        contentDescription = "تمرین گفتار با میکروفون",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (isThisItemListening) "توقف ضبط صدا..." else "تمرین تلفظ با میکروفون",
                        fontWeight = FontWeight.Bold
                    )
                }
                if (!spokenResult.isNullOrBlank()) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Text(
                            text = "You said: \"$spokenResult\"",
                            fontFamily = PlusJakartaFontFamily,
                            style = MaterialTheme.typography.labelMedium,
                            color = accent
                        )
                    }
                }
                if (!feedbackResult.isNullOrBlank()) {
                    Text(
                        text = feedbackResult,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}
