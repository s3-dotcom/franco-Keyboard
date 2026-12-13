package com.example.francokeyboard

enum class CapsMode {
    LOWER, // aa
    TITLE, // Aa (أول حرف كابيتال)
    UPPER  // AA (كل الحروف كابيتال)
}

object FrancoConverter {

    // 1. قاموس عربي ⬅️ فرنكو
    private val arToFrancoDict = mapOf(
        "انا" to "ana",
        "انت" to "enta",
        "انتي" to "enti",
        "انتو" to "ento",
        "احنا" to "e7na",
        "هو" to "howa",
        "هي" to "heya",
        "هما" to "homma",
        "ده" to "da",
        "دي" to "di",
        "دول" to "dol",
        "كده" to "keda",
        "مش" to "mesh",
        "بص" to "bos",
        "بصي" to "bossi",
        "حبيبي" to "7abibi",
        "حبيبتي" to "7abibti",
        "يحبيبي" to "ya 7abibi",
        "يا" to "ya",
        "بخاف" to "ba5af",
        "خايف" to "5ayef",
        "من" to "men",
        "اي" to "ay",
        "ايه" to "eih",
        "ليه" to "leih",
        "فين" to "fein",
        "امتى" to "emta",
        "ازاي" to "ezay",
        "ازيك" to "ezayak",
        "ازيكم" to "ezayokom",
        "عامل" to "3amel",
        "عاملة" to "3amla",
        "عاملين" to "3amlin",
        "حد" to "7ad",
        "مع" to "ma3a",
        "ومع" to "w ma3a",
        "و" to "w",
        "في" to "fi",
        "على" to "3ala",
        "عن" to "3an",
        "عشان" to "3ashan",
        "علشان" to "3alashan",
        "بس" to "bas",
        "طب" to "tab",
        "طيب" to "tayeb",
        "يعني" to "ya3ni",
        "برضو" to "bardo",
        "برضه" to "bardo",
        "ولا" to "wala",
        "او" to "aw",
        "كل" to "kol",
        "حاجة" to "7aga",
        "ناس" to "nas",
        "وقت" to "wa2t",
        "يوم" to "yom",
        "النهاردة" to "elnaharda",
        "بكرة" to "bokra",
        "امبارح" to "embare7",
        "دلوقتي" to "delwa2ti",
        "لسه" to "lessa",
        "قوي" to "awi",
        "جدا" to "gedan",
        "كتير" to "ketir",
        "شوية" to "shwaya",
        "حلو" to "7elw",
        "حلوة" to "7elwa",
        "وحش" to "we7esh",
        "كويس" to "kowayes",
        "كويسة" to "kowaysa",
        "تمام" to "tamam",
        "ماشي" to "mashy",
        "خلاص" to "5alas",
        "صح" to "sa7",
        "غلط" to "8alat",
        "ممكن" to "momken",
        "لازم" to "lazem",
        "عايز" to "3ayez",
        "عايزة" to "3ayza",
        "بحبك" to "ba7ebak",
        "بحبكم" to "ba7ebokom",
        "والله" to "wallahi",
        "ان" to "en",
        "شاء" to "sha2",
        "الله" to "allah",
        "الحمد" to "el7amd",
        "لله" to "lellah",
        "صباح" to "saba7",
        "الخير" to "el5eir",
        "مساء" to "masa2",
        "النور" to "elnoor",
        "تصبح" to "tesba7",
        "خير" to "5eir",
        "شكرا" to "shokran",
        "عفوا" to "3afwan",
        "معلش" to "ma3lesh",
        "اسف" to "asef",
        "اسفة" to "asfa",
        "بجد" to "begad",
        "اكيد" to "akid",
        "فعلا" to "fe3lan",
        "تقريبا" to "ta2riban",
        "البيت" to "elbeit",
        "الشغل" to "elsho8l",
        "الجامعة" to "elgam3a",
        "المدرسة" to "elmadrasa",
        "الموبايل" to "elmobile",
        "الفلوس" to "elfeloos",
        "الدنيا" to "eldonya",
        "الناس" to "elnas",
        "الحياة" to "el7ayah",
        "الوقت" to "elwa2t",
        "قول" to "2ol",
        "قولي" to "2oli",
        "قال" to "2al",
        "بقى" to "ba2a",
        "لا" to "la2",
        "ايوه" to "aywa",
        "اه" to "ah",
        "سلام" to "salam",
        "السلام" to "elsalam",
        "عليكم" to "3aleikom",
        "يلا" to "yalla",
        "تعالى" to "ta3ala",
        "روح" to "ro7",
        "رايح" to "raye7",
        "جاي" to "gay",
        "ماشي" to "mashi",
        "عادي" to "3adi",
        "طبعا" to "tab3an",
        "فاهم" to "fahem",
        "مش فاهم" to "mesh fahem",
        "عارف" to "3aref",
        "شايف" to "shayef",
        "حاسس" to "7ases",
        "مبسوط" to "mabsoot",
        "زعلان" to "za3lan",
        "تعبان" to "ta3ban",
        "جعان" to "ga3an",
        "نايم" to "nayem",
        "صاحي" to "sa7i",
        "شغال" to "sha8al",
        "موجود" to "mawgood",
        "صاحبي" to "sa7bi",
        "اخويا" to "a5oya",
        "اختي" to "o5ti",
        "ماما" to "mama",
        "بابا" to "baba",
        "النهارده" to "elnaharda",
        "بسرعة" to "besor3a",
        "استنى" to "estanna",
        "ثانية" to "sanya",
        "دقيقة" to "de2i2a",
        "ساعة" to "sa3a",
        "كلام" to "kalam",
        "رسالة" to "resala",
        "صورة" to "sora",
        "فيديو" to "video"
    )

    private val arCharMap = mapOf(
        'ا' to "a", 'أ' to "a", 'إ' to "e", 'آ' to "a",
        'ب' to "b", 'ت' to "t", 'ة' to "a", 'ث' to "th",
        'ج' to "g", 'ح' to "7", 'خ' to "5", 'د' to "d",
        'ذ' to "z", 'ر' to "r", 'ز' to "z", 'س' to "s",
        'ش' to "sh", 'ص' to "9", 'ض' to "d", 'ط' to "6",
        'ظ' to "z", 'ع' to "3", 'غ' to "8", 'ف' to "f",
        'ق' to "2", 'ك' to "k", 'ل' to "l", 'م' to "m",
        'ن' to "n", 'ه' to "h", 'و' to "w", 'ؤ' to "2",
        'ي' to "y", 'ى' to "a", 'ئ' to "2", 'ء' to "2",
        '،' to ",", '؟' to "?", '؛' to ";",
        '٠' to "0", '١' to "1", '٢' to "2", '٣' to "3", '٤' to "4",
        '٥' to "5", '٦' to "6", '٧' to "7", '٨' to "8", '٩' to "9"
    )

    // 2. قاموس فرنكو ⬅️ عربي (مع أشهر الاختصارات والكتابات المختلفة)
    private val francoToArDict: Map<String, String> by lazy {
        val map = mutableMapOf<String, String>()
        // عكس القاموس الأساسي
        for ((ar, fr) in arToFrancoDict) {
            if (!fr.contains(" ")) {
                map.putIfAbsent(fr.lowercase(), ar)
            }
        }
        // إضافات واختصارات مشهورة في شات الفرنكو
        val extras = mapOf(
            "msh" to "مش", "mesh" to "مش", "mish" to "مش",
            "bos" to "بص", "boss" to "بص", "bosi" to "بصي",
            "7abibi" to "حبيبي", "7abiby" to "حبيبي", "7bb" to "حبيبي", "7beby" to "حبيبي",
            "7abibti" to "حبيبتي", "7abibty" to "حبيبتي",
            "ya" to "يا", "y" to "يا",
            "ana" to "أنا", "enta" to "إنت", "inta" to "إنت", "anta" to "أنت",
            "enti" to "إنتي", "inti" to "إنتي", "ento" to "إنتو", "into" to "إنتو",
            "e7na" to "إحنا", "i7na" to "إحنا", "a7na" to "إحنا",
            "howa" to "هو", "hwa" to "هو", "heya" to "هي", "hya" to "هي", "homma" to "هما", "homa" to "هما",
            "da" to "ده", "dah" to "ده", "di" to "دي", "de" to "دي", "dy" to "دي", "dol" to "دول",
            "keda" to "كده", "kda" to "كده", "kidah" to "كده",
            "ba5af" to "بخاف", "b5af" to "بخاف", "5ayef" to "خايف", "5ayf" to "خايف",
            "men" to "من", "mn" to "من", "min" to "من",
            "ay" to "أي", "ai" to "أي", "7ad" to "حد", "7d" to "حد",
            "ma3a" to "مع", "m3a" to "مع", "m3" to "مع",
            "w" to "و", "we" to "و", "wa" to "و",
            "fi" to "في", "fe" to "في", "f" to "في",
            "3ala" to "على", "3la" to "على", "ala" to "على",
            "3an" to "عن", "3n" to "عن",
            "3ashan" to "عشان", "3shan" to "عشان", "3alashan" to "علشان",
            "eih" to "إيه", "eh" to "إيه", "eeh" to "إيه", "a" to "إيه",
            "leih" to "ليه", "leh" to "ليه", "leeh" to "ليه",
            "fein" to "فين", "fen" to "فين", "feen" to "فين",
            "emta" to "إمتى", "imta" to "إمتى", "mta" to "إمتى",
            "ezay" to "إزاي", "ezai" to "إزاي", "zay" to "زي",
            "ezayak" to "إزيك", "ezayk" to "إزيك", "zayak" to "إزيك", "ezayek" to "إزيك",
            "3amel" to "عامل", "3aml" to "عامل", "3amla" to "عاملة", "3amlin" to "عاملين", "3amleen" to "عاملين",
            "bas" to "بس", "bs" to "بس", "tab" to "طب", "tb" to "طب",
            "tayeb" to "طيب", "tyb" to "طيب", "6ayeb" to "طيب",
            "ya3ni" to "يعني", "y3ni" to "يعني", "y3ny" to "يعني",
            "bardo" to "برضو", "bardoo" to "برضو", "brdo" to "برضو",
            "wala" to "ولا", "wla" to "ولا", "aw" to "أو",
            "kol" to "كل", "kl" to "كل", "7aga" to "حاجة", "7ga" to "حاجة",
            "wa2t" to "وقت", "w2t" to "وقت", "yom" to "يوم", "youm" to "يوم",
            "elnaharda" to "النهاردة", "naharda" to "النهاردة",
            "bokra" to "بكرة", "bkra" to "بكرة", "embare7" to "إمبارح", "mbare7" to "إمبارح",
            "delwa2ti" to "دلوقتي", "dlw2ti" to "دلوقتي", "dlw2ty" to "دلوقتي", "delwa2ty" to "دلوقتي",
            "lessa" to "لسه", "lesa" to "لسه", "lsa" to "لسه",
            "awi" to "قوي", "awy" to "قوي", "2awi" to "قوي",
            "gedan" to "جداً", "gdn" to "جداً", "geddan" to "جداً",
            "ketir" to "كتير", "kteer" to "كتير", "kter" to "كتير",
            "shwaya" to "شوية", "shwya" to "شوية",
            "7elw" to "حلو", "7lw" to "حلو", "7elwa" to "حلوة", "7lwa" to "حلوة",
            "we7esh" to "وحش", "w7sh" to "وحش",
            "kowayes" to "كويس", "kwayes" to "كويس", "kways" to "كويس", "kwys" to "كويس",
            "tamam" to "تمام", "tmm" to "تمام", "tmam" to "تمام",
            "mashy" to "ماشي", "mashi" to "ماشي", "mshy" to "ماشي",
            "5alas" to "خلاص", "5las" to "خلاص", "khalas" to "خلاص",
            "sa7" to "صح", "9a7" to "صح", "8alat" to "غلط", "ghalat" to "غلط", "3'alat" to "غلط",
            "momken" to "ممكن", "mmkn" to "ممكن", "momkn" to "ممكن",
            "lazem" to "لازم", "lzm" to "لازم", "lazm" to "لازم",
            "3ayez" to "عايز", "3ayz" to "عايز", "3ayza" to "عايزة", "3aiz" to "عايز",
            "ba7ebak" to "بحبك", "b7bk" to "بحبك", "ba7ebek" to "بحبك",
            "wallahi" to "والله", "wlahi" to "والله", "wallahy" to "والله", "wllh" to "والله",
            "inshallah" to "إن شاء الله", "ensha2allah" to "إن شاء الله", "isa" to "إن شاء الله",
            "el7amdulillah" to "الحمد لله", "el7" to "الحمد لله", "el7amd" to "الحمد",
            "saba7" to "صباح", "9aba7" to "صباح", "el5eir" to "الخير", "el5er" to "الخير",
            "masa2" to "مساء", "elnoor" to "النور", "elnour" to "النور",
            "shokran" to "شكراً", "shkran" to "شكراً", "thx" to "شكراً",
            "ma3lesh" to "معلش", "m3lsh" to "معلش", "ma3lsh" to "معلش",
            "asef" to "آسف", "asfa" to "آسفة", "sry" to "آسف",
            "begad" to "بجد", "bgd" to "بجد", "akid" to "أكيد", "akeed" to "أكيد",
            "fe3lan" to "فعلاً", "f3ln" to "فعلاً",
            "2ol" to "قول", "2oli" to "قولي", "2olly" to "قولي", "2al" to "قال",
            "ba2a" to "بقى", "b2a" to "بقى", "la2" to "لأ", "la" to "لا",
            "aywa" to "أيوه", "aiwa" to "أيوه", "ah" to "آه", "aah" to "آه",
            "yalla" to "يلا", "yala" to "يلا", "ta3ala" to "تعالى", "t3ala" to "تعالى",
            "ro7" to "روح", "raye7" to "رايح", "ray7" to "رايح", "gay" to "جاي", "gai" to "جاي",
            "3adi" to "عادي", "3ady" to "عادي", "tab3an" to "طبعاً", "tb3n" to "طبعاً",
            "fahem" to "فاهم", "fahm" to "فاهم", "3aref" to "عارف", "3arf" to "عارف",
            "shayef" to "شايف", "shayf" to "شايف", "mabsoot" to "مبسوط", "za3lan" to "زعلان",
            "ta3ban" to "تعبان", "t3ban" to "تعبان", "nayem" to "نايم", "naym" to "نايم",
            "sa7i" to "صاحي", "sa7y" to "صاحي", "sha8al" to "شغال", "sh8al" to "شغال",
            "sa7bi" to "صاحبي", "sa7by" to "صاحبي", "a5oya" to "أخويا", "a5ouya" to "أخويا",
            "estanna" to "استنى", "stanna" to "استنى", "stna" to "استنى",
            "besor3a" to "بسرعة", "bsor3a" to "بسرعة", "sanya" to "ثانية", "kalam" to "كلام",
            "salam" to "سلام", "3aleikom" to "عليكم", "3likom" to "عليكم", "3lekom" to "عليكم"
        )
        map.putAll(extras)
        map
    }

    /**
     * تحويل كلمة عربي ⬅️ فرنكو مع دعم الكابيتال والسمول
     */
    fun convertWord(rawWord: String, capsMode: CapsMode = CapsMode.LOWER): String {
        if (rawWord.isEmpty()) return ""

        val leadingPunct = rawWord.takeWhile { !it.isLetterOrDigit() }
        val trailingPunct = rawWord.takeLastWhile { !it.isLetterOrDigit() }
        val core = rawWord.removePrefix(leadingPunct).removeSuffix(trailingPunct)

        val baseFranco = if (core.isEmpty()) {
            convertCharByChar(rawWord)
        } else {
            val normalized = normalizeArabic(core)
            val fromDict = arToFrancoDict[normalized]
            if (fromDict != null) {
                convertCharByChar(leadingPunct) + fromDict + convertCharByChar(trailingPunct)
            } else if (normalized.startsWith("ال") && normalized.length > 3) {
                val withoutAl = normalized.substring(2)
                val rootFound = arToFrancoDict[withoutAl]
                if (rootFound != null) {
                    convertCharByChar(leadingPunct) + "el" + rootFound + convertCharByChar(trailingPunct)
                } else {
                    convertCharByChar(rawWord)
                }
            } else {
                convertCharByChar(rawWord)
            }
        }

        return applyCaps(baseFranco, capsMode)
    }

    private fun applyCaps(text: String, capsMode: CapsMode): String {
        return when (capsMode) {
            CapsMode.LOWER -> text.lowercase()
            CapsMode.UPPER -> text.uppercase()
            CapsMode.TITLE -> {
                val chars = text.lowercase().toCharArray()
                for (i in chars.indices) {
                    if (chars[i].isLetter()) {
                        chars[i] = chars[i].uppercaseChar()
                        break
                    }
                }
                String(chars)
            }
        }
    }

    private fun normalizeArabic(text: String): String {
        return text
            .replace('أ', 'ا')
            .replace('إ', 'ا')
            .replace('آ', 'ا')
            .replace('ى', 'ي')
    }

    private fun convertCharByChar(text: String): String {
        val sb = StringBuilder()
        for (i in text.indices) {
            val ch = text[i]
            if (i == 0 && text.startsWith("ال") && text.length > 2) {
                sb.append("el")
                continue
            }
            if (i == 1 && text.startsWith("ال") && text.length > 2) {
                continue
            }
            sb.append(arCharMap[ch] ?: ch)
        }
        return sb.toString()
    }

    /**
     * ترجمة جملة فرنكو كاملة ⬅️ عربي
     */
    fun translateFrancoToArabic(input: String): String {
        if (input.isBlank()) return ""
        val lines = input.split("\n")
        return lines.joinToString("\n") { line ->
            val words = line.split(" ")
            words.joinToString(" ") { token -> translateSingleFrancoToken(token) }
        }
    }

    private fun translateSingleFrancoToken(rawToken: String): String {
        if (rawToken.isBlank()) return rawToken

        // لو الكلمة أصلاً بالعربي نسيبها زي ما هي
        if (rawToken.any { it in '\u0600'..'\u06FF' }) {
            return rawToken
        }

        // لو الكلمة كلها أرقام عادية (زي رقم تليفون أو سنة) نسيبها إلا لو متكررة زي 5555
        if (rawToken.all { it.isDigit() }) {
            if (rawToken.length >= 2 && rawToken.all { it == '5' }) {
                return "خ".repeat(rawToken.length)
            }
            return rawToken
        }

        val leadingPunct = rawToken.takeWhile { !it.isLetterOrDigit() }
        val trailingPunct = rawToken.takeLastWhile { !it.isLetterOrDigit() && it != '\'' }
        val core = rawToken.removePrefix(leadingPunct).removeSuffix(trailingPunct)
        if (core.isEmpty()) return rawToken

        val lower = core.lowercase()

        // 1. البحث المباشر في القاموس
        francoToArDict[lower]?.let { found ->
            return leadingPunct + found + convertTrailingPunctToAr(trailingPunct)
        }

        // 2. تكرار حرف واحد (زي hhhh أو 5555 أو aaaa)
        if (lower.length >= 3 && lower.all { it == lower[0] }) {
            val arCh = singleFrancoCharToAr(lower[0], true)
            return leadingPunct + arCh.repeat(lower.length) + convertTrailingPunctToAr(trailingPunct)
        }

        // 3. لو الكلمة تبدأ بـ el أو al نشوف أصلها في القاموس
        if ((lower.startsWith("el") || lower.startsWith("al")) && lower.length > 3) {
            val root = lower.substring(2)
            francoToArDict[root]?.let { foundRoot ->
                return leadingPunct + "ال" + foundRoot + convertTrailingPunctToAr(trailingPunct)
            }
        }

        // 4. تحويل صوتي ذكي للكلمات اللي مش في القاموس
        val phonetic = francoPhoneticToArabic(lower)
        return leadingPunct + phonetic + convertTrailingPunctToAr(trailingPunct)
    }

    private fun convertTrailingPunctToAr(punct: String): String {
        return punct.replace("?", "؟").replace(",", "،")
    }

    private fun francoPhoneticToArabic(word: String): String {
        val sb = StringBuilder()
        var i = 0

        // البادئة "ال"
        if ((word.startsWith("el") || word.startsWith("al")) && word.length > 3) {
            sb.append("ال")
            i = 2
        }

        while (i < word.length) {
            val rem = word.substring(i)
            val isStart = (i == 0)
            val isEnd = (i == word.length - 1)

            // حروف مركبة من حرفين
            when {
                rem.startsWith("sh") || rem.startsWith("ch") -> { sb.append("ش"); i += 2; continue }
                rem.startsWith("kh") -> { sb.append("خ"); i += 2; continue }
                rem.startsWith("gh") || rem.startsWith("3'") -> { sb.append("غ"); i += 2; continue }
                rem.startsWith("th") -> { sb.append("ث"); i += 2; continue }
                rem.startsWith("ph") -> { sb.append("ف"); i += 2; continue }
                rem.startsWith("6'") -> { sb.append("ظ"); i += 2; continue }
                rem.startsWith("9'") -> { sb.append("ض"); i += 2; continue }
                rem.startsWith("7'") -> { sb.append("خ"); i += 2; continue }
                rem.startsWith("oo") || rem.startsWith("ou") -> { sb.append("و"); i += 2; continue }
                rem.startsWith("ee") || rem.startsWith("ei") || rem.startsWith("ie") -> { sb.append("ي"); i += 2; continue }
                rem.startsWith("aa") -> { sb.append("ا"); i += 2; continue }
            }

            val ch = word[i]
            // تخطي الحرف المتحرك القصير e لو في نص الكلمة ومش في الأول أو الآخر عشان الكلمة تطلع طبيعية
            if (ch == 'e' && !isStart && !isEnd) {
                i++
                continue
            }

            sb.append(singleFrancoCharToAr(ch, isStart, isEnd))
            i++
        }
        return sb.toString()
    }

    private fun singleFrancoCharToAr(ch: Char, isStart: Boolean = false, isEnd: Boolean = false): String {
        return when (ch) {
            '2' -> if (isStart) "أ" else if (isEnd) "ء" else "ق"
            '3' -> "ع"
            '5' -> "خ"
            '6' -> "ط"
            '7' -> "ح"
            '8' -> "غ"
            '9' -> "ص"
            'a' -> if (isStart) "أ" else "ا"
            'b', 'p' -> "ب"
            't' -> "ت"
            'g', 'j' -> "ج"
            'd' -> "د"
            'r' -> "ر"
            'z' -> "ز"
            's' -> "س"
            'f', 'v' -> "ف"
            'q' -> "ق"
            'k' -> "ك"
            'c' -> "ك"
            'l' -> "ل"
            'm' -> "م"
            'n' -> "ن"
            'h' -> "ه"
            'w', 'o', 'u' -> "و"
            'y', 'i' -> "ي"
            'e' -> if (isStart) "إ" else if (isEnd) "ي" else ""
            'x' -> "كس"
            else -> ch.toString()
        }
    }
}
