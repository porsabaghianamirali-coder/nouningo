package com.example.data

object ProfanityFilter {

    // Normalized Persian & English profanity, slurs, insults, and violent threat stems
    private val blockedEnglishWords = setOf(
        "fuck", "fucker", "fucking", "shit", "bullshit", "bitch", "bastard",
        "asshole", "dick", "pussy", "cunt", "whore", "slut", "motherfucker",
        "retard", "idiot", "moron", "stfu", "wtf", "kill yourself", "kys",
        "murder", "terrorist", "nazi", "rape", "suck my", "dumbass", "jackass"
    )

    private val blockedPersianWords = setOf(
        "فحش", "لعنتی", "احمق", "خفه شو", "گمشو", "عوضی", "اشغال", "آشغال",
        "کثافت", "بی شعور", "بیشعور", "بی ادب", "حرامزاده", "حرومزاده",
        "مادرجنده", "جنده", "کونی", "کیری", "کیر", "کص", "کسکش", "کصکش",
        "کوس", "لاشی", "دیوث", "پدرسگ", "سگ پدر", "مرتیکه", "خر", "الاغ",
        "گاو", "بیشرف", "بی شرف", "تخم سگ", "کثیف", "بکشمت", "میکشمت",
        "بمیر", "بمیری", "تهدید", "کتک", "خونریزی", "نفرت", "توهین", "چرت"
    )

    private val blockedCompactStems = listOf(
        "fuck", "shit", "bitch", "asshole", "cunt", "whore", "slut",
        "مادرجنده", "کسکش", "کصکش", "حرامزاده", "حرومزاده", "بی شرف", "بیشرف",
        "بیشعور", "پدرسگ", "دیوث", "لاشی", "جنده", "کونی"
    )

    private fun normalizeText(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input.lowercase()) {
            when (ch) {
                'ي', 'ئ', 'ى' -> sb.append('ی')
                'ك' -> sb.append('ک')
                'ة' -> sb.append('ه')
                'أ', 'إ', 'آ' -> sb.append('ا')
                // Strip Arabic/Persian diacritics & Tatweel
                '\u064B', '\u064C', '\u064D', '\u064E', '\u064F',
                '\u0650', '\u0651', '\u0652', '\u0640' -> Unit
                // Replace ZWNJ & punctuation with space
                '\u200C', '\u200D', '.', ',', '!', '?', '؟', '،', '-', '_', '/', '\\', '*' -> sb.append(' ')
                // Basic leetspeak normalization
                '@' -> sb.append('a')
                '0' -> sb.append('o')
                '1' -> sb.append('i')
                '3' -> sb.append('e')
                '4' -> sb.append('a')
                '$' -> sb.append('s')
                else -> sb.append(ch)
            }
        }
        // Collapse repeated consecutive characters (e.g. "fuuuuck" -> "fuck", "احمممق" -> "احمق")
        val normalized = sb.toString()
        val deduped = StringBuilder(normalized.length)
        var lastChar: Char? = null
        var repeatCount = 0
        for (c in normalized) {
            if (c == lastChar) {
                repeatCount++
                if (repeatCount < 2) deduped.append(c)
            } else {
                deduped.append(c)
                lastChar = c
                repeatCount = 0
            }
        }
        return deduped.toString().replace(Regex("\\s+"), " ").trim()
    }

    private fun collapseSingleRepeats(input: String): String {
        val sb = StringBuilder(input.length)
        var lastChar: Char? = null
        for (c in input) {
            if (c != lastChar) {
                sb.append(c)
                lastChar = c
            }
        }
        return sb.toString()
    }

    data class FilterResult(
        val isClean: Boolean,
        val reasonFa: String? = null
    )

    fun evaluate(message: String): FilterResult {
        if (message.isBlank()) return FilterResult(true)

        val normalized = normalizeText(message)
        val tokens = normalized.split(" ").filter { it.isNotBlank() }
        val singleCollapsedTokens = tokens.map { collapseSingleRepeats(it) }
        val compact = normalized.replace(" ", "")
        val compactCollapsed = collapseSingleRepeats(compact)

        for (word in blockedEnglishWords) {
            val normWord = normalizeText(word)
            if (normWord.contains(" ")) {
                if (normalized.contains(normWord)) {
                    return FilterResult(
                        isClean = false,
                        reasonFa = "استفاده از الفاظ نامناسب، توهین‌آمیز یا خشونت‌آمیز در انجمن Nouningo مجاز نیست."
                    )
                }
            } else if (normWord in tokens || collapseSingleRepeats(normWord) in singleCollapsedTokens) {
                return FilterResult(
                    isClean = false,
                    reasonFa = "استفاده از الفاظ نامناسب، توهین‌آمیز یا خشونت‌آمیز در انجمن Nouningo مجاز نیست."
                )
            }
        }

        for (word in blockedPersianWords) {
            val normWord = normalizeText(word)
            if (normWord.contains(" ")) {
                if (normalized.contains(normWord)) {
                    return FilterResult(
                        isClean = false,
                        reasonFa = "لطفاً لحن محترمانه انجمن را رعایت کنید؛ ارسال الفاظ خشونت‌آمیز یا توهین‌آمیز مسدود است."
                    )
                }
            } else if (normWord in tokens || collapseSingleRepeats(normWord) in singleCollapsedTokens) {
                return FilterResult(
                    isClean = false,
                    reasonFa = "لطفاً لحن محترمانه انجمن را رعایت کنید؛ ارسال الفاظ خشونت‌آمیز یا توهین‌آمیز مسدود است."
                )
            }
        }

        for (stem in blockedCompactStems) {
            val normStem = normalizeText(stem).replace(" ", "")
            if (compact.contains(normStem) || compactCollapsed.contains(collapseSingleRepeats(normStem))) {
                return FilterResult(
                    isClean = false,
                    reasonFa = "پیام شما حاوی عبارت نامناسب تشخیص داده شد و امکان ارسال آن وجود ندارد."
                )
            }
        }

        return FilterResult(true)
    }
}
