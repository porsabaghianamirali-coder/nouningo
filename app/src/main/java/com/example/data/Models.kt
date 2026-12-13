package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

// --- FIRESTORE MODELS (Strictly 1:1 aligned with firestore.rules) ---

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val contactEmail: String? = null,
    val contactPhone: String? = null,
    val englishLevel: String = "A2",
    val learningGoal: String? = null,
    val photoUrl: String? = null,
    val completedLessonIds: List<String> = emptyList(),
    val savedBookIds: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SavedWord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val word: String = "",
    val phonetic: String? = null,
    val persianMeaning: String = "",
    val englishDefinition: String? = null,
    val partOfSpeech: String = "noun",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChatMessage(
    @DocumentId val id: String = "",
    val senderUid: String = "",
    val senderName: String = "",
    val senderLevel: String = "A2",
    val room: String = "study",
    val topicTag: String? = null,
    val text: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

// --- DOMAIN & CURRICULUM MODELS ---

enum class SkillType(
    val id: String,
    val persianTitle: String,
    val englishTitle: String,
    val subtitle: String
) {
    LISTENING("listening", "شنیداری", "Listening", "تقویت درک شنیداری با فایل‌های صوتی و متن"),
    VOCABULARY("vocabulary", "واژگان", "Vocabulary", "یادگیری کلمات کلیدی با معنی فارسی و مثال"),
    GRAMMAR("grammar", "گرامر", "Grammar", "قواعد کاربردی با ساختار ساده و مثال زنده"),
    SPEAKING("speaking", "مکالمه", "Speaking", "تمرین تلفظ واقعی با میکروفون و گفتار")
}

data class LessonItem(
    val term: String,
    val phonetic: String,
    val persianMeaning: String,
    val exampleEn: String,
    val exampleFa: String,
    val tipFa: String? = null
)

data class LessonQuiz(
    val questionFa: String,
    val options: List<String>,
    val correctIndex: Int
)

data class LessonSection(
    val titleFa: String,
    val titleEn: String,
    val explanationFa: String,
    val practiceText: String
)

data class Lesson(
    val id: String,
    val skill: SkillType,
    val lessonNumber: Int,
    val titleFa: String,
    val titleEn: String,
    val level: String,
    val durationMinutes: Int,
    val introFa: String,
    val audioTranscript: String? = null,
    val items: List<LessonItem>,
    val quiz: LessonQuiz,
    val sections: List<LessonSection> = emptyList()
)

data class DictionaryEntry(
    val word: String,
    val phonetic: String,
    val partOfSpeech: String,
    val persianMeaning: String,
    val englishDefinitions: List<String>,
    val examples: List<String>,
    val synonyms: List<String> = emptyList(),
    val antonyms: List<String> = emptyList(),
    val categoryFa: String = "عمومی",
    val sourceLabel: String = "آفلاین"
)

enum class BookCategory(val labelFa: String) {
    ALL("همه کتاب‌ها"),
    GRAMMAR("گرامر"),
    VOCABULARY("واژگان"),
    LISTENING_SPEAKING("شنیداری و مکالمه"),
    IELTS_GENERAL("آیلتس و جامع")
}

data class FamousBook(
    val id: String,
    val titleEn: String,
    val titleFa: String,
    val author: String,
    val publisher: String,
    val category: BookCategory,
    val levelRange: String,
    val rating: Float,
    val accentHex: Long,
    val secondaryHex: Long,
    val shortTaglineFa: String,
    val fullDescriptionFa: String,
    val keyTopicsFa: List<String>,
    val bestForFa: String
)

enum class ChatRoomType(val roomId: String, val titleFa: String, val subtitleFa: String) {
    STUDY("study", "چت درسی و پرسش‌وپاسخ", "سوالات گرامر، واژگان، تلفظ و آزمون‌ها"),
    FREE("free", "چت آزاد زبان‌آموزان", "معاشرت محترمانه و تمرین مکالمه انگلیسی")
}
