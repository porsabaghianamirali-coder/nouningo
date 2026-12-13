package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SlowMotionVideo
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.data.DictionaryEntry
import com.example.data.OfflineDictionaryData
import com.example.data.SavedWord
import com.example.data.SpeechAudioManager
import com.example.data.UiState
import com.example.ui.components.NouningoFooter
import com.example.ui.theme.PlusJakartaFontFamily
import com.example.viewmodel.DictionaryUiState

@Composable
fun DictionaryScreen(
    dictState: DictionaryUiState,
    savedWordsState: UiState<List<SavedWord>>,
    audioManager: SpeechAudioManager,
    onQueryChange: (String) -> Unit,
    onImmediateSearch: () -> Unit,
    onToggleBookmark: (DictionaryEntry) -> Unit,
    onDeleteSavedWord: (String, String) -> Unit,
    onNavigateTab: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var showSavedOnly by rememberSaveable { mutableStateOf(false) }
    val savedWords = (savedWordsState as? UiState.Success)?.data ?: emptyList()
    val savedWordNames = savedWords.map { it.word.lowercase() }.toSet()

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 940.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header & Search Box
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "دیکشنری کامل Nouningo",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "هر کلمه انگلیسی را برای دریافت تعریف کامل آنلاین، فونتیک و مترادف تایپ کنید یا به فارسی جست‌وجو کنید.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Text(
                        text = "برای شروع یکی از واژه‌های پیشنهادی را امتحان کن:",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("serendipity", "resilient", "curious").forEach { sample ->
                            FilterChip(
                                selected = dictState.query.equals(sample, ignoreCase = true),
                                onClick = {
                                    showSavedOnly = false
                                    onQueryChange(sample)
                                    onImmediateSearch()
                                },
                                label = { Text(sample, fontFamily = PlusJakartaFontFamily) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = dictState.query,
                        onValueChange = {
                            showSavedOnly = false
                            onQueryChange(it)
                        },
                        placeholder = {
                            Text("جست‌وجوی کلمه انگلیسی یا فارسی (مثلاً resilient یا تاب‌آور)...")
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = "جست‌وجو",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        },
                        trailingIcon = {
                            if (dictState.query.isNotEmpty()) {
                                IconButton(onClick = { onQueryChange("") }) {
                                    Icon(Icons.Rounded.Close, contentDescription = "پاک کردن جست‌وجو")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(18.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        ),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { onImmediateSearch() }),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dictionary_search_input")
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FilterChip(
                            selected = !showSavedOnly,
                            onClick = { showSavedOnly = false },
                            label = { Text("جست‌وجوی جامع") },
                            modifier = Modifier.testTag("dict_tab_search")
                        )
                        FilterChip(
                            selected = showSavedOnly,
                            onClick = { showSavedOnly = true },
                            label = { Text("دفترچه لغات من (${savedWords.size})") },
                            leadingIcon = {
                                Icon(Icons.Rounded.Bookmark, contentDescription = null, modifier = Modifier.size(16.dp))
                            },
                            modifier = Modifier.testTag("dict_tab_saved")
                        )
                    }
                }
            }

            if (showSavedOnly) {
                when (savedWordsState) {
                    is UiState.Loading -> {
                        item {
                            Box(
                                modifier = Modifier.fillMaxWidth().padding(32.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        }
                    }
                    is UiState.Error -> {
                        item {
                            Text(
                                text = savedWordsState.message,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                    is UiState.Success -> {
                        if (savedWords.isEmpty()) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(22.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(24.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.BookmarkBorder,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(36.dp)
                                        )
                                        Text(
                                            text = "هنوز واژه‌ای در دفترچه لغات ذخیره نکرده‌اید.",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "روی آیکون نشان‌گذاری کنار هر لغت بزنید تا همیشه در حساب کاربری‌تان بماند.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        } else {
                            items(savedWords, key = { it.id }) { saved ->
                                SavedWordCard(
                                    savedWord = saved,
                                    onSpeak = { audioManager.speak(saved.word, slow = false) },
                                    onDelete = { onDeleteSavedWord(saved.id, saved.word) }
                                )
                            }
                        }
                    }
                }
            } else {
                // Word of the Day when query is empty
                if (dictState.query.isBlank()) {
                    item {
                        val wotd = OfflineDictionaryData.wordOfTheDay
                        WordOfTheDayCard(
                            entry = wotd,
                            isBookmarked = wotd.word.lowercase() in savedWordNames,
                            onSpeakNormal = { audioManager.speak(wotd.word, slow = false) },
                            onSpeakSlow = { audioManager.speak(wotd.word, slow = true) },
                            onToggleBookmark = { onToggleBookmark(wotd) }
                        )
                    }
                }

                // Online API Loading Indicator
                if (dictState.isLoadingOnline) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.5.dp
                                )
                                Text(
                                    text = "در حال دریافت تعریف کامل آنلاین برای «${dictState.query.trim()}»...",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }

                // Live Online Dictionary Result Card
                dictState.onlineResult?.let { onlineEntry ->
                    item(key = "online_${onlineEntry.word}") {
                        DictionaryEntryCard(
                            entry = onlineEntry,
                            isBookmarked = onlineEntry.word.lowercase() in savedWordNames,
                            isOnlineHighlight = true,
                            onSpeakNormal = { audioManager.speak(onlineEntry.word, slow = false) },
                            onSpeakSlow = { audioManager.speak(onlineEntry.word, slow = true) },
                            onSpeakUk = { audioManager.speak(onlineEntry.word, slow = false, britishAccent = true) },
                            onToggleBookmark = { onToggleBookmark(onlineEntry) }
                        )
                    }
                }

                // Notice if online lookup didn't find exact word
                if (dictState.onlineNotice != null && dictState.onlineResult == null) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = dictState.onlineNotice,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }

                // Offline Curated English-Persian Lexicon
                item {
                    Text(
                        text = if (dictState.query.isBlank()) {
                            "بانک واژگان منتخب انگلیسی به فارسی (${dictState.offlineMatches.size} واژه)"
                        } else {
                            "نتایج بانک آفلاین فارسی-انگلیسی (${dictState.offlineMatches.size})"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                if (dictState.offlineMatches.isEmpty() && dictState.onlineResult == null && !dictState.isLoadingOnline) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "واژه‌ای مطابق جست‌وجوی شما یافت نشد. املای کلمه انگلیسی را بررسی کنید یا کلمه دیگری وارد نمایید.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(20.dp)
                            )
                        }
                    }
                } else {
                    items(dictState.offlineMatches, key = { "offline_${it.word}" }) { entry ->
                        DictionaryEntryCard(
                            entry = entry,
                            isBookmarked = entry.word.lowercase() in savedWordNames,
                            isOnlineHighlight = false,
                            onSpeakNormal = { audioManager.speak(entry.word, slow = false) },
                            onSpeakSlow = { audioManager.speak(entry.word, slow = true) },
                            onSpeakUk = { audioManager.speak(entry.word, slow = false, britishAccent = true) },
                            onToggleBookmark = { onToggleBookmark(entry) }
                        )
                    }
                }
            }

            item {
                NouningoFooter(onNavigateTab = onNavigateTab)
            }
        }
    }
}

@Composable
private fun WordOfTheDayCard(
    entry: DictionaryEntry,
    isBookmarked: Boolean,
    onSpeakNormal: () -> Unit,
    onSpeakSlow: () -> Unit,
    onToggleBookmark: () -> Unit
) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.2.dp, primary.copy(alpha = 0.35f)),
        shadowElevation = 3.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(primary.copy(alpha = 0.14f), secondary.copy(alpha = 0.06f), Color.Transparent)
                    )
                )
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = primary, modifier = Modifier.size(18.dp))
                    Text(
                        text = "واژه برگزیده امروز",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = primary
                    )
                }
                IconButton(onClick = onToggleBookmark) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        contentDescription = "ذخیره در دفترچه",
                        tint = primary
                    )
                }
            }

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = entry.word,
                        fontFamily = PlusJakartaFontFamily,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = entry.phonetic,
                        fontFamily = PlusJakartaFontFamily,
                        style = MaterialTheme.typography.bodySmall,
                        color = primary
                    )
                }
            }

            Text(
                text = entry.persianMeaning,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    onClick = onSpeakNormal,
                    shape = RoundedCornerShape(12.dp),
                    color = primary.copy(alpha = 0.14f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null, tint = primary, modifier = Modifier.size(16.dp))
                        Text("تلفظ عادی", style = MaterialTheme.typography.labelMedium, color = primary, fontWeight = FontWeight.Bold)
                    }
                }
                Surface(
                    onClick = onSpeakSlow,
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(Icons.Rounded.SlowMotionVideo, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                        Text("تلفظ آهسته", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DictionaryEntryCard(
    entry: DictionaryEntry,
    isBookmarked: Boolean,
    isOnlineHighlight: Boolean,
    onSpeakNormal: () -> Unit,
    onSpeakSlow: () -> Unit,
    onSpeakUk: () -> Unit,
    onToggleBookmark: () -> Unit
) {
    val primary = MaterialTheme.colorScheme.primary

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isOnlineHighlight) 1.5.dp else 1.dp,
            color = if (isOnlineHighlight) primary.copy(alpha = 0.65f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
        ),
        shadowElevation = if (isOnlineHighlight) 4.dp else 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = entry.word,
                                fontFamily = PlusJakartaFontFamily,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = primary.copy(alpha = 0.12f)
                            ) {
                                Text(
                                    text = entry.partOfSpeech,
                                    fontFamily = PlusJakartaFontFamily,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = primary,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        if (entry.phonetic.isNotBlank()) {
                            Text(
                                text = entry.phonetic,
                                fontFamily = PlusJakartaFontFamily,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isOnlineHighlight) {
                        Surface(
                            shape = CircleShape,
                            color = primary.copy(alpha = 0.14f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Rounded.CloudDone, contentDescription = null, tint = primary, modifier = Modifier.size(14.dp))
                                Text("آنلاین", style = MaterialTheme.typography.labelSmall, color = primary, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    IconButton(
                        onClick = onToggleBookmark,
                        modifier = Modifier.testTag("bookmark_word_${entry.word}")
                    ) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = "نشان‌گذاری واژه",
                            tint = if (isBookmarked) primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Persian meaning
            Text(
                text = entry.persianMeaning,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            // Audio pronunciation buttons (US, UK, Slow)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AudioPillButton("تلفظ US", onSpeakNormal, primary)
                AudioPillButton("تلفظ UK", onSpeakUk, MaterialTheme.colorScheme.secondary)
                AudioPillButton("آهسته", onSpeakSlow, MaterialTheme.colorScheme.onSurfaceVariant)
            }

            // English Definitions
            if (entry.englishDefinitions.isNotEmpty()) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        entry.englishDefinitions.take(3).forEachIndexed { idx, def ->
                            Text(
                                text = "${idx + 1}. $def",
                                fontFamily = PlusJakartaFontFamily,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Examples
            if (entry.examples.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            entry.examples.take(2).forEach { ex ->
                                Text(
                                    text = "“$ex”",
                                    fontFamily = PlusJakartaFontFamily,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            // Synonyms & Antonyms
            if (entry.synonyms.isNotEmpty()) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Synonyms:",
                            fontFamily = PlusJakartaFontFamily,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = primary,
                            modifier = Modifier.align(Alignment.CenterVertically)
                        )
                        entry.synonyms.forEach { syn ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                            ) {
                                Text(
                                    text = syn,
                                    fontFamily = PlusJakartaFontFamily,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AudioPillButton(label: String, onClick: () -> Unit, tint: Color) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = tint.copy(alpha = 0.12f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = label, tint = tint, modifier = Modifier.size(15.dp))
            Text(text = label, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = tint)
        }
    }
}

@Composable
private fun SavedWordCard(
    savedWord: SavedWord,
    onSpeak: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = savedWord.word,
                            fontFamily = PlusJakartaFontFamily,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold
                        )
                        if (!savedWord.phonetic.isNullOrBlank()) {
                            Text(
                                text = savedWord.phonetic,
                                fontFamily = PlusJakartaFontFamily,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
                Text(
                    text = savedWord.persianMeaning,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
                if (!savedWord.englishDefinition.isNullOrBlank()) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Text(
                            text = savedWord.englishDefinition,
                            fontFamily = PlusJakartaFontFamily,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            IconButton(
                onClick = onSpeak,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f))
            ) {
                Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "پخش تلفظ", tint = MaterialTheme.colorScheme.primary)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف واژه", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}
