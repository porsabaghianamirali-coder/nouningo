package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ChatMessage
import com.example.data.ChatRoomType
import com.example.data.DictionaryEntry
import com.example.data.DictionaryNetworkClient
import com.example.data.NouningoRepository
import com.example.data.OfflineDictionaryData
import com.example.data.ProfanityFilter
import com.example.data.SavedWord
import com.example.data.UiState
import com.example.data.UserProfile
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DictionaryUiState(
    val query: String = "",
    val offlineMatches: List<DictionaryEntry> = OfflineDictionaryData.entries,
    val onlineResult: DictionaryEntry? = null,
    val isLoadingOnline: Boolean = false,
    val onlineNotice: String? = null
)

class NouningoViewModel(
    private val repository: NouningoRepository
) : ViewModel() {

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    val userProfileState: StateFlow<UiState<UserProfile?>> = repository.observeUserProfile()
        .map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            emit(UiState.Error(rootError.message ?: "خطا در دریافت اطلاعات پروفایل کاربری"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading
        )

    val savedWordsState: StateFlow<UiState<List<SavedWord>>> = repository.observeSavedWords()
        .map<List<SavedWord>, UiState<List<SavedWord>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            emit(UiState.Error(rootError.message ?: "خطا در دریافت دفترچه لغات"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading
        )

    val studyChatState: StateFlow<UiState<List<ChatMessage>>> = repository.observeChatRoom(ChatRoomType.STUDY)
        .map<List<ChatMessage>, UiState<List<ChatMessage>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            emit(UiState.Error(rootError.message ?: "خطا در اتصال به چت درسی"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading
        )

    val freeChatState: StateFlow<UiState<List<ChatMessage>>> = repository.observeChatRoom(ChatRoomType.FREE)
        .map<List<ChatMessage>, UiState<List<ChatMessage>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            emit(UiState.Error(rootError.message ?: "خطا در اتصال به چت آزاد"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading
        )

    private val _dictionaryState = MutableStateFlow(DictionaryUiState())
    val dictionaryState: StateFlow<DictionaryUiState> = _dictionaryState.asStateFlow()

    private val _chatWarning = MutableStateFlow<String?>(null)
    val chatWarning: StateFlow<String?> = _chatWarning.asStateFlow()

    private val _isSavingProfile = MutableStateFlow(false)
    val isSavingProfile: StateFlow<Boolean> = _isSavingProfile.asStateFlow()

    private var onlineLookupJob: Job? = null

    init {
        viewModelScope.launch {
            repository.ensureUserProfileExists()
        }
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    private fun showToast(msg: String) {
        _toastMessage.value = msg
    }

    // --- LEARNING PROGRESS ---

    fun completeLesson(lessonId: String) {
        val current = (userProfileState.value as? UiState.Success)?.data?.completedLessonIds ?: emptyList()
        if (lessonId in current) {
            showToast("این درس قبلاً تکمیل شده است.")
            return
        }
        viewModelScope.launch {
            val result = repository.markLessonCompleted(lessonId, current)
            if (result.isSuccess) {
                showToast("آفرین! درس با موفقیت تکمیل و در پروفایل ذخیره شد.")
            } else {
                showToast("خطا در ثبت پیشرفت درس. لطفاً اتصال اینترنت را بررسی کنید.")
            }
        }
    }

    // --- BOOKS READING LIST ---

    fun toggleBookSaved(bookId: String) {
        val current = (userProfileState.value as? UiState.Success)?.data?.savedBookIds ?: emptyList()
        val adding = bookId !in current
        viewModelScope.launch {
            val result = repository.toggleSavedBook(bookId, current)
            if (result.isSuccess) {
                showToast(if (adding) "کتاب به لیست مطالعه شما اضافه شد." else "کتاب از لیست مطالعه حذف شد.")
            } else {
                showToast("خطا در به‌روزرسانی لیست کتاب‌ها.")
            }
        }
    }

    // --- PROFILE UPDATE ---

    fun saveProfile(
        displayName: String,
        contactEmail: String,
        contactPhone: String,
        englishLevel: String,
        learningGoal: String
    ) {
        if (displayName.trim().isEmpty()) {
            showToast("لطفاً نام نمایشی خود را وارد کنید.")
            return
        }
        viewModelScope.launch {
            _isSavingProfile.value = true
            val result = repository.updateUserProfile(
                displayName = displayName,
                contactEmail = contactEmail,
                contactPhone = contactPhone,
                englishLevel = englishLevel,
                learningGoal = learningGoal
            )
            _isSavingProfile.value = false
            if (result.isSuccess) {
                showToast("اطلاعات پروفایل با موفقیت در فضای ابری ذخیره شد.")
            } else {
                showToast("خطا در ذخیره پروفایل. لطفاً دوباره تلاش کنید.")
            }
        }
    }

    // --- HYBRID ONLINE + OFFLINE DICTIONARY ---

    fun onDictionaryQueryChanged(newQuery: String) {
        val offline = OfflineDictionaryData.searchOffline(newQuery)
        _dictionaryState.value = _dictionaryState.value.copy(
            query = newQuery,
            offlineMatches = offline,
            onlineNotice = null
        )

        onlineLookupJob?.cancel()
        val trimmed = newQuery.trim()
        val isSingleEnglishWord = trimmed.length >= 2 && trimmed.matches(Regex("^[a-zA-Z\\-]+$"))
        if (!isSingleEnglishWord) {
            _dictionaryState.value = _dictionaryState.value.copy(
                onlineResult = null,
                isLoadingOnline = false
            )
            return
        }

        onlineLookupJob = viewModelScope.launch {
            delay(450)
            fetchOnlineWord(trimmed)
        }
    }

    fun triggerImmediateOnlineSearch() {
        val trimmed = _dictionaryState.value.query.trim()
        if (trimmed.matches(Regex("^[a-zA-Z\\-]+$"))) {
            onlineLookupJob?.cancel()
            onlineLookupJob = viewModelScope.launch {
                fetchOnlineWord(trimmed)
            }
        }
    }

    private suspend fun fetchOnlineWord(word: String) {
        _dictionaryState.value = _dictionaryState.value.copy(
            isLoadingOnline = true,
            onlineNotice = null
        )
        try {
            val response = DictionaryNetworkClient.api.lookupWord(word.lowercase())
            if (response.isSuccessful) {
                val dto = response.body()?.firstOrNull()
                if (dto != null && !dto.word.isNullOrBlank()) {
                    val primaryMeaning = dto.meanings?.firstOrNull()
                    val phonetic = dto.phonetic
                        ?: dto.phonetics?.firstOrNull { !it.text.isNullOrBlank() }?.text
                        ?: ""
                    val allDefs = dto.meanings.orEmpty()
                        .flatMap { it.definitions.orEmpty() }
                        .mapNotNull { it.definition?.trim()?.takeIf { d -> d.isNotEmpty() } }
                        .take(5)
                    val allExamples = dto.meanings.orEmpty()
                        .flatMap { it.definitions.orEmpty() }
                        .mapNotNull { it.example?.trim()?.takeIf { ex -> ex.isNotEmpty() } }
                        .take(3)
                    val allSynonyms = dto.meanings.orEmpty()
                        .flatMap { it.synonyms.orEmpty() + it.definitions.orEmpty().flatMap { d -> d.synonyms.orEmpty() } }
                        .distinct()
                        .take(6)
                    val allAntonyms = dto.meanings.orEmpty()
                        .flatMap { it.antonyms.orEmpty() + it.definitions.orEmpty().flatMap { d -> d.antonyms.orEmpty() } }
                        .distinct()
                        .take(5)

                    val offlinePersian = OfflineDictionaryData.findExactOffline(dto.word)?.persianMeaning
                    val entry = DictionaryEntry(
                        word = dto.word,
                        phonetic = phonetic,
                        partOfSpeech = primaryMeaning?.partOfSpeech ?: "word",
                        persianMeaning = offlinePersian ?: "مدخل کامل انگلیسی (دیکشنری آنلاین)",
                        englishDefinitions = allDefs,
                        examples = allExamples,
                        synonyms = allSynonyms,
                        antonyms = allAntonyms,
                        categoryFa = "دیکشنری آنلاین",
                        sourceLabel = "آنلاین"
                    )
                    _dictionaryState.value = _dictionaryState.value.copy(
                        onlineResult = entry,
                        isLoadingOnline = false,
                        onlineNotice = null
                    )
                    return
                }
            }
            _dictionaryState.value = _dictionaryState.value.copy(
                onlineResult = null,
                isLoadingOnline = false,
                onlineNotice = "این واژه در جست‌وجوی آنلاین یافت نشد؛ املای کلمه را بررسی کنید."
            )
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            _dictionaryState.value = _dictionaryState.value.copy(
                onlineResult = null,
                isLoadingOnline = false,
                onlineNotice = "در حال نمایش نتایج آفلاین (اتصال به سرور دیکشنری آنلاین برقرار نشد)."
            )
        }
    }

    fun toggleBookmarkWord(entry: DictionaryEntry) {
        val currentSaved = (savedWordsState.value as? UiState.Success)?.data ?: emptyList()
        val existing = currentSaved.firstOrNull { it.word.equals(entry.word, ignoreCase = true) }
        viewModelScope.launch {
            if (existing != null) {
                val res = repository.deleteSavedWord(existing.id)
                if (res.isSuccess) showToast("واژه «${entry.word}» از دفترچه لغات حذف شد.")
            } else {
                val res = repository.saveDictionaryWord(entry)
                if (res.isSuccess) showToast("واژه «${entry.word}» در دفترچه لغات ذخیره شد.")
                else showToast("خطا در ذخیره واژه در فضای ابری.")
            }
        }
    }

    fun deleteSavedWordById(docId: String, word: String) {
        viewModelScope.launch {
            val res = repository.deleteSavedWord(docId)
            if (res.isSuccess) showToast("واژه «$word» حذف شد.")
        }
    }

    // --- COMMUNITY CHAT WITH PROFANITY FILTER ---

    fun clearChatWarning() {
        _chatWarning.value = null
    }

    fun sendCommunityMessage(
        room: ChatRoomType,
        rawText: String,
        topicTag: String?,
        onSentSuccess: () -> Unit
    ) {
        val trimmed = rawText.trim()
        if (trimmed.isEmpty()) return

        val filterResult = ProfanityFilter.evaluate(trimmed)
        if (!filterResult.isClean) {
            _chatWarning.value = filterResult.reasonFa
            return
        }
        _chatWarning.value = null

        val profile = (userProfileState.value as? UiState.Success)?.data
        val senderName = profile?.displayName?.takeIf { it.isNotBlank() } ?: "زبان‌آموز Nouningo"
        val senderLevel = profile?.englishLevel ?: "A2"

        viewModelScope.launch {
            val res = repository.sendChatMessage(
                room = room,
                senderName = senderName,
                senderLevel = senderLevel,
                text = trimmed,
                topicTag = if (room == ChatRoomType.STUDY) topicTag else null
            )
            if (res.isSuccess) {
                onSentSuccess()
            } else {
                showToast("ارسال پیام ناموفق بود. لطفاً اتصال اینترنت را بررسی کنید.")
            }
        }
    }

    fun deleteCommunityMessage(room: ChatRoomType, messageId: String) {
        viewModelScope.launch {
            val res = repository.deleteChatMessage(room, messageId)
            if (res.isSuccess) showToast("پیام شما حذف شد.")
        }
    }
}
