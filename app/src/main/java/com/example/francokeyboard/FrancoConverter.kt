package com.example.francokeyboard

object FrancoConverter {

    private val smartDictionary = mapOf(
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
        "الوقت" to "elwa2t"
    )

    private val charMap = mapOf(
        'ا' to "a",
        'أ' to "a",
        'إ' to "e",
        'آ' to "a",
        'ب' to "b",
        'ت' to "t",
        'ة' to "a",
        'ث' to "th",
        'ج' to "g",
        'ح' to "7",
        'خ' to "5",
        'د' to "d",
        'ذ' to "z",
        'ر' to "r",
        'ز' to "z",
        'س' to "s",
        'ش' to "sh",
        'ص' to "9",
        'ض' to "d",
        'ط' to "6",
        'ظ' to "z",
        'ع' to "3",
        'غ' to "8",
        'ف' to "f",
        'ق' to "2",
        'ك' to "k",
        'ل' to "l",
        'م' to "m",
        'ن' to "n",
        'ه' to "h",
        'و' to "w",
        'ؤ' to "2",
        'ي' to "y",
        'ى' to "a",
        'ئ' to "2",
        'ء' to "2",
        '،' to ",",
        '؟' to "?",
        '؛' to ";",
        '٠' to "0",
        '١' to "1",
        '٢' to "2",
        '٣' to "3",
        '٤' to "4",
        '٥' to "5",
        '٦' to "6",
        '٧' to "7",
        '٨' to "8",
        '٩' to "9"
    )

    fun convertWord(rawWord: String): String {
        if (rawWord.isEmpty()) return ""

        val leadingPunct = rawWord.takeWhile { !it.isLetterOrDigit() }
        val trailingPunct = rawWord.takeLastWhile { !it.isLetterOrDigit() }
        val core = rawWord.removePrefix(leadingPunct).removeSuffix(trailingPunct)

        if (core.isEmpty()) {
            return convertCharByChar(rawWord)
        }

        val normalized = normalizeArabic(core)

        smartDictionary[normalized]?.let { found ->
            return convertCharByChar(leadingPunct) + found + convertCharByChar(trailingPunct)
        }

        if (normalized.startsWith("ال") && normalized.length > 3) {
            val withoutAl = normalized.substring(2)
            smartDictionary[withoutAl]?.let { foundRoot ->
                return convertCharByChar(leadingPunct) + "el" + foundRoot + convertCharByChar(trailingPunct)
            }
        }

        return convertCharByChar(rawWord)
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
            sb.append(charMap[ch] ?: ch)
        }
        return sb.toString()
    }
}
