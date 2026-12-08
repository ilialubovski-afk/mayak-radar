package com.mayak.radar.util

enum class ModerationBlockReason {
    NONE,
    PROFANITY,
    PHONE_NUMBER,
    LINK_OR_CONTACT
}

data class ModerationResult(
    val isAllowed: Boolean,
    val reason: ModerationBlockReason = ModerationBlockReason.NONE
) {
    val stringKey: String?
        get() = when (reason) {
            ModerationBlockReason.NONE -> null
            ModerationBlockReason.PROFANITY -> "moderation_profanity"
            ModerationBlockReason.PHONE_NUMBER -> "moderation_phone"
            ModerationBlockReason.LINK_OR_CONTACT -> "moderation_link"
        }
}

/**
 * Multi-layer content moderation & privacy guard:
 * 1. Profanity & insults filter (RU + EN/ES/FR/DE/IT/TR/PL/AR/ZH), resistant to spaces ("б л я т ь"),
 *    punctuation ("х.у.й"), masking ("п***ц", "с*ка"), leetspeak ("пи3дец", "д3бил", "с@к@") and homoglyphs.
 * 2. Phone number guard catching standard digits, spaced/dotted digits ("8 9 1 8 ..."), lookalikes ("89О012З4567"),
 *    spelled-out words ("восемь девятьсот восемнадцать...", "eight nine zero..."), and mixed words + digits.
 * 3. URL & messenger handle blocker.
 */
object AntiSpam {

    private val urlRegex = Regex(
        """(https?://|www\.|t\.me/|wa\.me/|telegram\.me/|instagram\.com/|vk\.com/|@[a-z0-9_]{3,}|\b[a-z0-9-]{2,}\.(ru|com|net|org|me|io|rf|de|tr|fr|es|it|pl|cn)\b)""",
        RegexOption.IGNORE_CASE
    )

    private val directPhoneRegex = Regex("""(?:\+?\d[\s\-()._/\\,]*){7,}""")
    private val lookalikeTokenRegex = Regex("""^[0-9oOоОзЗlI|]+$""")
    private val spacedLettersRegex = Regex("""(?:(?<=\s)|^)[a-zа-яё0-9@$!*](?:[\s.\-_*]+[a-zа-яё0-9@$!*]){2,}(?=\s|$)""")
    private val repeatCyrRegex = Regex("""([а-я])\1{2,}""")

    private val zhDigits = setOf('零', '〇', '一', '二', '三', '四', '五', '六', '七', '八', '九', '壹', '贰', '叁', '肆', '伍', '陆', '柒', '捌', '玖')
    private val arDigits = setOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')

    private val numWords: Map<String, Int> = mapOf(
        // Russian
        "ноль" to 1, "нуль" to 1, "нолик" to 1, "ноля" to 1,
        "один" to 1, "одна" to 1, "единица" to 1, "единичка" to 1, "раз" to 1,
        "два" to 1, "две" to 1, "двойка" to 1, "двоечка" to 1,
        "три" to 1, "тройка" to 1, "троечка" to 1,
        "четыре" to 1, "четверка" to 1, "четвёрка" to 1,
        "пять" to 1, "пятерка" to 1, "пятёрка" to 1,
        "шесть" to 1, "шестерка" to 1, "шестёрка" to 1,
        "семь" to 1, "семерка" to 1, "семёрка" to 1,
        "восемь" to 1, "восьмерка" to 1, "восьмёрка" to 1,
        "девять" to 1, "девятка" to 1, "девяточка" to 1,
        "десять" to 2, "одиннадцать" to 2, "двенадцать" to 2, "тринадцать" to 2, "четырнадцать" to 2,
        "пятнадцать" to 2, "шестнадцать" to 2, "семнадцать" to 2, "восемнадцать" to 2, "девятнадцать" to 2,
        "двадцать" to 2, "тридцать" to 2, "сорок" to 2, "пятьдесят" to 2, "шестьдесят" to 2,
        "семьдесят" to 2, "восемьдесят" to 2, "девяносто" to 2,
        "сто" to 3, "двести" to 3, "триста" to 3, "четыреста" to 3, "пятьсот" to 3,
        "шестьсот" to 3, "семьсот" to 3, "восемьсот" to 3, "девятьсот" to 3,
        // English
        "zero" to 1, "oh" to 1, "one" to 1, "two" to 1, "three" to 1, "four" to 1, "five" to 1,
        "six" to 1, "seven" to 1, "eight" to 1, "nine" to 1,
        "ten" to 2, "eleven" to 2, "twelve" to 2, "thirteen" to 2, "fourteen" to 2, "fifteen" to 2,
        "sixteen" to 2, "seventeen" to 2, "eighteen" to 2, "nineteen" to 2,
        "twenty" to 2, "thirty" to 2, "forty" to 2, "fifty" to 2, "sixty" to 2,
        "seventy" to 2, "eighty" to 2, "ninety" to 2,
        // German
        "null" to 1, "eins" to 1, "zwei" to 1, "drei" to 1, "vier" to 1, "fünf" to 1, "funf" to 1,
        "sechs" to 1, "sieben" to 1, "acht" to 1, "neun" to 1,
        // Turkish
        "sıfır" to 1, "sifir" to 1, "bir" to 1, "iki" to 1, "üç" to 1, "uc" to 1, "dört" to 1, "dort" to 1,
        "beş" to 1, "bes" to 1, "altı" to 1, "alti" to 1, "yedi" to 1, "sekiz" to 1, "dokuz" to 1,
        // Spanish / Italian / French / Polish
        "cero" to 1, "uno" to 1, "dos" to 1, "tres" to 1, "cuatro" to 1, "cinco" to 1, "seis" to 1, "siete" to 1, "ocho" to 1, "nueve" to 1,
        "due" to 1, "tre" to 1, "quattro" to 1, "cinque" to 1, "sei" to 1, "sette" to 1, "otto" to 1, "nove" to 1,
        "zéro" to 1, "un" to 1, "deux" to 1, "trois" to 1, "quatre" to 1, "cinq" to 1, "sept" to 1, "huit" to 1, "neuf" to 1,
        "jeden" to 1, "dwa" to 1, "trzy" to 1, "cztery" to 1, "pięć" to 1, "piec" to 1, "sześć" to 1, "szesc" to 1, "siedem" to 1, "osiem" to 1, "dziewięć" to 1, "dziewiec" to 1
    )

    private val numWordsSortedLong = numWords.keys.filter { it.length >= 3 }.sortedByDescending { it.length }

    private val phoneTriggers = setOf(
        "плюс", "plus", "тел", "телефон", "номер", "звони", "позвони", "набери", "набрать",
        "ватсап", "воцап", "вацап", "whatsapp", "watsap", "телега", "телеграм", "telegram",
        "вайбер", "viber", "phone", "call", "tel", "handy", "nummer", "ara", "telefon", "numara",
        "llamar", "llámame", "numéro", "appelle", "chiama", "zadzwoń", "numer"
    )

    private val connectors = setOf(
        "плюс", "plus", "тире", "дефис", "пробел", "и", "and", "dash", "-", "+", "(", ")", ".", ",", "/", "_"
    )

    private val ruWhitelist = setOf(
        "страхуй", "страхую", "страхует", "страховка", "страховать", "подстрахуй", "подстраховать",
        "ребенок", "ребёнок", "ребенка", "ребёнка", "ребенку",
        "употреблять", "употребление", "оскорблять", "оскорбление", "истреблять", "углублять",
        "скипидар", "мандарин", "мандарины", "команда", "хлеб", "хлеба", "хлебу", "колебать",
        "стебель", "мебель", "мебели", "дебит", "дебетовая", "дебетовую", "тебе", "себе", "небо",
        "психолог", "психиатр", "мудрый", "мудрость", "лоханка", "лохматый",
        "козлик", "баранина", "баранка", "уродился", "урожай", "творог", "сукно", "суконный", "посуда", "песок"
    )

    private val cyrMapZ = mapOf(
        'a' to 'а', '@' to 'а', '4' to 'а',
        'b' to 'в', '6' to 'б',
        'c' to 'с', '$' to 'с',
        'e' to 'е', 'ё' to 'е',
        'h' to 'н', 'k' to 'к', 'm' to 'м',
        'o' to 'о', '0' to 'о',
        'p' to 'р', 't' to 'т', 'x' to 'х',
        'y' to 'у', 'u' to 'у', 'n' to 'п',
        'i' to 'и', '1' to 'и', '!' to 'и',
        'l' to 'л', 'd' to 'д', 'g' to 'г',
        'z' to 'з', '3' to 'з',
        's' to 'с', 'v' to 'в', 'w' to 'ш', 'f' to 'ф', 'r' to 'р'
    )

    private val cyrMapE = cyrMapZ + ('3' to 'е')

    private val ruProfanityPatterns = listOf(
        Regex("""(?<![а-я])ху[йяеиюё]"""),
        Regex("""(?<![а-я])наху[йяе]"""),
        Regex("""(?<![а-я])поху[йяе]"""),
        Regex("""(?<![а-я])оху[еи]"""),
        Regex("""(?<![а-я])аху[еи]"""),
        Regex("""(?<![а-я])заху[яйе]"""),
        Regex("""(?<![а-я])ниху[яй]"""),
        Regex("""пизд"""),
        Regex("""(?<![а-я])п[ие]зд"""),
        Regex("""(?<![а-я])бля[дт]?"""),
        Regex("""(?<![а-я])бл[яь]"""),
        Regex("""(?<![а-я])еб[ауоеиёялн]"""),
        Regex("""(?<![а-я])ёб[ауоеиялн]?"""),
        Regex("""(?<![а-я])[зпнвуо]а?[её]б[ауоеиялтн]"""),
        Regex("""(?<![а-я])вы[её]б"""),
        Regex("""(?<![а-я])долбо[её]б"""),
        Regex("""(?<![а-я])уеб[аои]к"""),
        Regex("""(?<![а-я])муд[аои]к"""),
        Regex("""(?<![а-я])мудил"""),
        Regex("""(?<![а-я])мудозвон"""),
        Regex("""(?<![а-я])сук[аиуео]"""),
        Regex("""(?<![а-я])сучк[аиуе]"""),
        Regex("""(?<![а-я])сучар"""),
        Regex("""(?<![а-я])пидор"""),
        Regex("""(?<![а-я])пидар"""),
        Regex("""(?<![а-я])педик"""),
        Regex("""(?<![а-я])г[ао]ндон"""),
        Regex("""(?<![а-я])шлюх"""),
        Regex("""(?<![а-я])шалав"""),
        Regex("""(?<![а-я])мраз[ьией]"""),
        Regex("""(?<![а-я])твар[ьией]"""),
        Regex("""(?<![а-я])ублюд"""),
        Regex("""(?<![а-я])вырод[оа]к"""),
        Regex("""(?<![а-я])сволоч"""),
        Regex("""(?<![а-я])скотин"""),
        Regex("""(?<![а-я])гнид[аыуе]"""),
        Regex("""(?<![а-я])падал[ьи]"""),
        Regex("""(?<![а-я])д[еи]бил"""),
        Regex("""(?<![а-я])идиот"""),
        Regex("""(?<![а-я])кретин"""),
        Regex("""(?<![а-я])дегенерат"""),
        Regex("""(?<![а-я])имбецил"""),
        Regex("""(?<![а-я])урод[ыауо]?(?![иа]л)"""),
        Regex("""(?<![а-я])придур[оа]к"""),
        Regex("""(?<![а-я])туп[оаы][йяе]"""),
        Regex("""(?<![а-я])тупиц"""),
        Regex("""(?<![а-я])чмо(?:шник)?(?![а-я])"""),
        Regex("""(?<![а-я])лох(?:и|а|у|ов|ом)?(?![а-я])"""),
        Regex("""(?<![а-я])коз[её]л"""),
        Regex("""(?<![а-я])козлин"""),
        Regex("""(?<![а-я])баран(?:ы|а|у|ом)?(?![а-я])"""),
        Regex("""(?<![а-я])даун(?:ы|а|у|ом)?(?![а-я])"""),
        Regex("""(?<![а-я])залуп"""),
        Regex("""(?<![а-я])херн"""),
        Regex("""(?<![а-я])нахер"""),
        Regex("""(?<![а-я])похер"""),
        Regex("""(?<![а-я])жоп[аыуе]""")
    )

    private val maskedProfanityPatterns = listOf(
        Regex("""(?<![а-я])п[*#@_]{1,4}[дц]"""),
        Regex("""(?<![а-я])б[*#@_]{1,3}[дт]"""),
        Regex("""(?<![а-я])х[*#@_]{1,2}[йяе]"""),
        Regex("""(?<![а-я])с[*#@_]{1,2}к[аиу]"""),
        Regex("""(?<![а-я])е[*#@_]{1,3}[тнл]""")
    )

    private val multiProfanityPatterns = listOf(
        Regex("""\bf+u+c+k+"""),
        Regex("""\bf+c+k+\b"""),
        Regex("""\bs+h+i+t+"""),
        Regex("""\bb+i+t+c+h+"""),
        Regex("""\ba+s+s+h+o+l+e+"""),
        Regex("""\bb+a+s+t+a+r+d+"""),
        Regex("""\bc+u+n+t+\b"""),
        Regex("""\bd+i+c+k+h+e+a+d+"""),
        Regex("""\bm+o+t+h+e+r+f+u+c+k+"""),
        Regex("""\b(whore|slut|moron\w*|retard\w*|idiot\w*)\b"""),
        Regex("""\b(puta\w*|cabr[oó]n\w*|pendejo\w*|gilipollas|mierda)\b"""),
        Regex("""\b(merde|putain|connard\w*|salope|encul[eé]\w*)\b"""),
        Regex("""\b(arschloch\w*|schei[sß]e?|hurensohn|wichser|fotze)\b"""),
        Regex("""\b(cazzo|stronzo\w*|merda|vaffanculo|puttana)\b"""),
        Regex("""\b(orospu\w*|siktir\w*|am[ıi]na|piç|yarrak|göt)\b"""),
        Regex("""\b(kurwa\w*|chuj\w*|pierdol\w*|jeba[cć]\w*|skurwysyn\w*)\b"""),
        Regex("""操你妈|草泥马|傻逼|傻b|妈的|去死|滚蛋|白痴|蠢货"""),
        Regex("""كس أمك|ابن الكلب|حمار|غبي|تافه|لعنة|شرموطة""")
    )

    fun validate(text: String): ModerationResult {
        if (text.isBlank()) return ModerationResult(true)
        if (containsProfanityOrInsult(text)) {
            return ModerationResult(false, ModerationBlockReason.PROFANITY)
        }
        if (containsPhoneNumber(text)) {
            return ModerationResult(false, ModerationBlockReason.PHONE_NUMBER)
        }
        if (urlRegex.containsMatchIn(text)) {
            return ModerationResult(false, ModerationBlockReason.LINK_OR_CONTACT)
        }
        return ModerationResult(true)
    }

    fun containsForbiddenContent(text: String): Boolean = !validate(text).isAllowed

    fun sanitizeIncoming(text: String): String {
        val res = validate(text)
        return if (res.isAllowed) text else "••• [filtered]"
    }

    fun containsPhoneNumber(text: String): Boolean {
        val low = text.lowercase()

        // 1. Direct digit sequences separated by spaces, dots, dashes, parens, underscores
        for (m in directPhoneRegex.findAll(low)) {
            val digitsOnly = m.value.count { it.isDigit() }
            if (digitsOnly >= 7) return true
        }

        // 2. Chinese / Arabic numeral runs
        if (low.count { it in zhDigits } >= 7) return true
        if (low.count { it in arDigits } >= 7) return true

        // 3. Token-based analysis for words ("восемь девятьсот..."), mixed digits+words, lookalikes
        val tokens = low.split(Regex("""[\s,.;:!?()\[\]{}\-_/\\]+""")).filter { it.isNotBlank() }
        val hasTrigger = tokens.any { it in phoneTriggers }

        var maxRunDigits = 0
        var totalNumDigits = 0
        var curRun = 0
        var nonNumGap = 0

        for (tok in tokens) {
            val clean = tok.trimStart('+')
            val digitWeight = tokenDigitWeight(clean)
            if (digitWeight > 0) {
                curRun += digitWeight
                totalNumDigits += digitWeight
                nonNumGap = 0
                if (curRun > maxRunDigits) maxRunDigits = curRun
            } else if (tok in connectors || clean in connectors) {
                continue
            } else {
                nonNumGap++
                if (nonNumGap > 1) curRun = 0
            }
        }

        if (maxRunDigits >= 7) return true
        if (hasTrigger && (maxRunDigits >= 6 || totalNumDigits >= 7)) return true
        return false
    }

    private fun tokenDigitWeight(tok: String): Int {
        if (tok.isEmpty()) return 0
        if (tok.all { it.isDigit() }) return tok.length
        if (tok.all { it in zhDigits }) return tok.length
        if (tok.all { it in arDigits }) return tok.length

        // Lookalike mixed alphanumeric phone obfuscation like 89О012З4567
        if (lookalikeTokenRegex.matches(tok) && tok.any { it.isDigit() }) {
            val digits = tok.count { it.isDigit() }
            if (digits * 2 >= tok.length) return tok.length
        }

        numWords[tok]?.let { return it }

        // Glued spelled-out digits without spaces: "восемьдевятьодинвосемь"
        if (tok.length >= 6) {
            var rest = tok
            var matched = 0
            for (w in numWordsSortedLong) {
                while (rest.contains(w)) {
                    rest = rest.replaceFirst(w, "")
                    matched += numWords[w] ?: 1
                }
            }
            if (matched >= 4 && rest.length <= 3) return matched
        }
        return 0
    }

    fun containsProfanityOrInsult(text: String): Boolean {
        val low = text.lowercase()

        // Strip whitelisted everyday Russian words before checking stems
        val masked = low.split(Regex("""(?<=\s)|(?=\s)""")).joinToString("") { part ->
            val bare = part.filter { it in 'а'..'я' || it == 'ё' || it in 'a'..'z' }
            if (bare in ruWhitelist) " " else part
        }

        // Masked asterisk profanity check (e.g. "п***ц", "х*й", "с*ка")
        if (maskedProfanityPatterns.any { it.containsMatchIn(masked) }) return true

        val collapsed = collapseSpacedLetters(masked)

        // Check both Cyrillic leetspeak mappings (3 -> з AND 3 -> е)
        val normZ = normalizeCyr(collapsed, cyrMapZ)
        val normE = normalizeCyr(collapsed, cyrMapE)
        val strippedZ = normZ.replace(Regex("""[._\-*]+"""), "")
        val strippedE = normE.replace(Regex("""[._\-*]+"""), "")

        for (pat in ruProfanityPatterns) {
            if (pat.containsMatchIn(normZ) || pat.containsMatchIn(normE) ||
                pat.containsMatchIn(strippedZ) || pat.containsMatchIn(strippedE)
            ) {
                return true
            }
        }

        // Multilingual Latin + ZH + AR check
        val latLeet = collapsed
            .replace('@', 'a')
            .replace('0', 'o')
            .replace('1', 'i')
            .replace('3', 'e')
            .replace('$', 's')
            .replace('!', 'i')

        for (pat in multiProfanityPatterns) {
            if (pat.containsMatchIn(collapsed) || pat.containsMatchIn(latLeet)) return true
        }
        return false
    }

    private fun collapseSpacedLetters(input: String): String =
        spacedLettersRegex.replace(input) { m ->
            m.value.replace(Regex("""[\s.\-_*]+"""), "")
        }

    private fun normalizeCyr(input: String, map: Map<Char, Char>): String {
        val mapped = buildString(input.length) {
            for (ch in input) append(map[ch] ?: ch)
        }
        return repeatCyrRegex.replace(mapped, "$1")
    }
}
