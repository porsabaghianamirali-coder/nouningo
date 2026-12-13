package com.example.ui.screens


import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Spellcheck
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.data.CurriculumData
import com.example.data.Lesson
import com.example.data.SkillType
import com.example.data.UserProfile
import com.example.ui.components.FloatingFeatureCard
import com.example.ui.components.NouningoFooter
import com.example.ui.theme.PlusJakartaFontFamily
import com.example.ui.theme.SkillGrammarIndigo
import com.example.ui.theme.SkillListeningBlue
import com.example.ui.theme.SkillSpeakingCyan
import com.example.ui.theme.SkillVocabAzure
import com.example.ui.theme.SuccessMint

@Composable
fun LandingLearningScreen(
    profile: UserProfile?,
    savedWordsCount: Int,
    onOpenLesson: (Lesson) -> Unit,
    onNavigateTab: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedSkill by rememberSaveable { mutableStateOf(SkillType.VOCABULARY) }
    var selectedLevel by rememberSaveable { mutableStateOf("A1") }
    val completedIds = profile?.completedLessonIds?.toSet() ?: emptySet()
    val totalLessons = CurriculumData.allLessons.size
    val skillLessons = CurriculumData.lessonsForSkill(selectedSkill).filter { it.level == selectedLevel }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWide = maxWidth >= 640.dp

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 1040.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // 1. Persian Welcome Hero Card
            item {
                WelcomeHeroBanner(
                    displayName = profile?.displayName?.takeIf { it.isNotBlank() } ?: "زبان‌آموز عزیز",
                    level = profile?.englishLevel ?: "A2",
                    completedCount = completedIds.size,
                    totalLessons = totalLessons,
                    savedWordsCount = savedWordsCount,
                    onStartFirstLesson = {
                        val nextLesson = CurriculumData.allLessons.firstOrNull { it.id !in completedIds }
                            ?: CurriculumData.allLessons.first()
                        onOpenLesson(nextLesson)
                    }
                )
            }

            // 2. Section Title for the 3 Floating Feature Containers
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "امکانات کلیدی Nouningo",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "روی هر کارت نگه دارید یا لمس کنید تا با انیمیشن شناور وارد بخش مربوطه شوید.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // 3. The 3 Responsive Floating Feature Containers (Horizontal on wide/landscape, Vertical on portrait)
            item {
                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        FloatingFeatureCard(
                            titleFa = "آموزش جامع ۴ مهارت",
                            subtitleFa = "درس‌های طبقه‌بندی‌شده Listening، Vocabulary، Grammar و Speaking با صوت و تمرین گفتار.",
                            badgeFa = "۱۶ درس فعال",
                            icon = Icons.Rounded.School,
                            accentColor = SkillVocabAzure,
                            testTag = "feature_card_learning",
                            onClick = {
                                val next = skillLessons.firstOrNull { it.id !in completedIds } ?: skillLessons.first()
                                onOpenLesson(next)
                            },
                            modifier = Modifier.weight(1f)
                        )
                        FloatingFeatureCard(
                            titleFa = "دیکشنری کامل آنلاین و آفلاین",
                            subtitleFa = "جست‌وجوی آنی انگلیسی و فارسی، فونتیک IPA، تلفظ آمریکایی و بریتانیایی، مثال و دفترچه لغات.",
                            badgeFa = "تلفظ زنده",
                            icon = Icons.Rounded.Translate,
                            accentColor = SkillListeningBlue,
                            testTag = "feature_card_dictionary",
                            onClick = { onNavigateTab(1) },
                            modifier = Modifier.weight(1f)
                        )
                        FloatingFeatureCard(
                            titleFa = "کتابخانه منابع و انجمن چت",
                            subtitleFa = "معرفی کامل برترین کتاب‌های انگلیسی + چت درسی و آزاد با فیلتر هوشمند محترمانه.",
                            badgeFa = "۱۰ کتاب + چت زنده",
                            icon = Icons.Rounded.Forum,
                            accentColor = SkillSpeakingCyan,
                            testTag = "feature_card_community",
                            onClick = { onNavigateTab(2) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FloatingFeatureCard(
                            titleFa = "آموزش جامع ۴ مهارت انگلیسی",
                            subtitleFa = "درس‌های ساختاریافته Listening، Vocabulary، Grammar و Speaking با واژگان کلیدی، پخش صوتی و تمرین میکروفون.",
                            badgeFa = "۱۶ درس تعاملی",
                            icon = Icons.Rounded.School,
                            accentColor = SkillVocabAzure,
                            testTag = "feature_card_learning",
                            onClick = {
                                val next = skillLessons.firstOrNull { it.id !in completedIds } ?: skillLessons.first()
                                onOpenLesson(next)
                            }
                        )
                        FloatingFeatureCard(
                            titleFa = "دیکشنری کامل آنلاین و آفلاین",
                            subtitleFa = "جست‌وجوی فوری انگلیسی و فارسی با اتصال آنلاین، تلفظ صوتی عادی و آهسته، مترادف‌ها و ذخیره در پروفایل.",
                            badgeFa = "تلفظ صوتی",
                            icon = Icons.Rounded.Translate,
                            accentColor = SkillListeningBlue,
                            testTag = "feature_card_dictionary",
                            onClick = { onNavigateTab(1) }
                        )
                        FloatingFeatureCard(
                            titleFa = "کتاب‌های برتر و انجمن گفتگو",
                            subtitleFa = "بررسی کامل کتاب‌های معروف گرامر و لغت + معاشرت سالم و پرسش‌وپاسخ زنده زبان‌آموزان.",
                            badgeFa = "کتابخانه + انجمن",
                            icon = Icons.Rounded.AutoStories,
                            accentColor = SkillSpeakingCyan,
                            testTag = "feature_card_community",
                            onClick = { onNavigateTab(2) }
                        )
                    }
                }
            }

            // 4. Four-Skill Learning Hub Header
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "مسیر آموزش چهار مهارت اصلی",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(SkillType.entries) { skill ->
                            val isSelected = skill == selectedSkill
                            val accent = skillColor(skill)
                            val doneInSkill = CurriculumData.lessonsForSkill(skill).count { it.id in completedIds }
                            val totalInSkill = CurriculumData.lessonsForSkill(skill).size

                            Surface(
                                onClick = { selectedSkill = skill },
                                shape = RoundedCornerShape(18.dp),
                                color = if (isSelected) accent else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    1.2.dp,
                                    if (isSelected) accent else MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                                ),
                                shadowElevation = if (isSelected) 6.dp else 1.dp,
                                modifier = Modifier.testTag("skill_tab_${skill.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = skillIcon(skill),
                                        contentDescription = skill.persianTitle,
                                        tint = if (isSelected) Color.White else accent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Column {
                                        Text(
                                            text = skill.persianTitle,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                        )
                                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                            Text(
                                                text = "${skill.englishTitle} • $doneInSkill/$totalInSkill",
                                                fontFamily = PlusJakartaFontFamily,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (isSelected) Color.White.copy(alpha = 0.85f)
                                                else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Active Skill Description Banner
                    val activeAccent = skillColor(selectedSkill)
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = activeAccent.copy(alpha = 0.1f),
                        border = BorderStroke(1.dp, activeAccent.copy(alpha = 0.25f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = skillIcon(selectedSkill),
                                contentDescription = null,
                                tint = activeAccent,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = selectedSkill.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            // CEFR level selector
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "انتخاب سطح زبان (۹۰ درس تخصصی)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(CurriculumData.levels) { level ->
                            val selected = selectedLevel == level
                            Surface(
                                onClick = { selectedLevel = level },
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
                            ) {
                                Text(
                                    text = "$level • ${CurriculumData.lessonsForLevel(level).size}",
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                    Text(
                        text = "هر سطح شامل ۱۵ درس است؛ هر درس پنج بخش دیکته، لغت، گرامر، لیسنینگ و اسپیکینگ دارد.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // 5. Lessons List for the Selected Skill
            items(skillLessons, key = { it.id }) { lesson ->
                val isCompleted = lesson.id in completedIds
                LessonRowCard(
                    lesson = lesson,
                    accent = skillColor(lesson.skill),
                    isCompleted = isCompleted,
                    onClick = { onOpenLesson(lesson) }
                )
            }

            // 6. Branded Nouningo Footer
            item {
                NouningoFooter(onNavigateTab = onNavigateTab)
            }
        }
    }
}

@Composable
private fun WelcomeHeroBanner(
    displayName: String,
    level: String,
    completedCount: Int,
    totalLessons: Int,
    savedWordsCount: Int,
    onStartFirstLesson: () -> Unit
) {
    val targetProgress = if (totalLessons > 0) completedCount.toFloat() / totalLessons else 0f
    val progress = targetProgress
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary

    Surface(
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 4.dp,
        border = BorderStroke(1.dp, primary.copy(alpha = 0.28f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            primary.copy(alpha = 0.16f),
                            secondary.copy(alpha = 0.08f),
                            Color.Transparent
                        )
                    )
                )
                .padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = primary.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = "خوش آمدی، $displayName",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = primary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Text(
                        text = "سطح $level",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = primary.copy(alpha = 0.09f),
                border = BorderStroke(1.dp, primary.copy(alpha = 0.18f))
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier.size(38.dp).clip(CircleShape).background(primary.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.School, contentDescription = null, tint = primary, modifier = Modifier.size(21.dp))
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("ماموریت امروزت", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.ExtraBold, color = primary)
                        Text(
                            text = if (completedCount == 0) "با یک درس کوتاه شروع کن؛ قدم اول مهمه!" else "ادامه بده؛ هر درس تو را به هدفت نزدیک‌تر می‌کند.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Text(
                text = "یادگیری انگلیسی، ساده، علمی و با انگیزه هر روزه",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = "در Nouningo چهار مهارت اصلی را با درس‌های تعاملی تمرین کن، لغات را با تلفظ واقعی یاد بگیر و در انجمن با دیگر زبان‌آموزان هم‌مسیر شو.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Progress Bar & Stats
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "پیشرفت کل: $completedCount از $totalLessons درس",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "$savedWordsCount لغت در دفترچه",
                        style = MaterialTheme.typography.labelMedium,
                        color = primary,
                        fontWeight = FontWeight.Bold
                    )
                }
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape),
                    color = primary,
                    trackColor = MaterialTheme.colorScheme.primaryContainer
                )
            }

            Button(
                onClick = onStartFirstLesson,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = primary),
                modifier = Modifier
                    .height(50.dp)
                    .testTag("hero_start_learning_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = "شروع یادگیری",
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (completedCount == 0) "شروع اولین درس" else "ادامه مسیر یادگیری",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun LessonRowCard(
    lesson: Lesson,
    accent: Color,
    isCompleted: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (isCompleted) SuccessMint.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
        ),
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag("lesson_card_${lesson.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (isCompleted) SuccessMint.copy(alpha = 0.16f) else accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                if (isCompleted) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = "تکمیل‌شده",
                        tint = SuccessMint,
                        modifier = Modifier.size(26.dp)
                    )
                } else {
                    Text(
                        text = "${lesson.lessonNumber}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = accent
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "درس ${lesson.lessonNumber}: ${lesson.titleFa}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                        text = lesson.titleEn,
                        fontFamily = PlusJakartaFontFamily,
                        style = MaterialTheme.typography.bodySmall,
                        color = accent,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "سطح ${lesson.level}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${lesson.items.size} نکته و واژه",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${lesson.durationMinutes} دقیقه",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Surface(
                shape = CircleShape,
                color = accent.copy(alpha = 0.12f)
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = "ورود به درس",
                    tint = accent,
                    modifier = Modifier.padding(8.dp).size(20.dp)
                )
            }
        }
    }
}

fun skillColor(skill: SkillType): Color = when (skill) {
    SkillType.LISTENING -> SkillListeningBlue
    SkillType.VOCABULARY -> SkillVocabAzure
    SkillType.GRAMMAR -> SkillGrammarIndigo
    SkillType.SPEAKING -> SkillSpeakingCyan
}

fun skillIcon(skill: SkillType): ImageVector = when (skill) {
    SkillType.LISTENING -> Icons.Rounded.Headphones
    SkillType.VOCABULARY -> Icons.Rounded.MenuBook
    SkillType.GRAMMAR -> Icons.Rounded.Spellcheck
    SkillType.SPEAKING -> Icons.Rounded.RecordVoiceOver
}
