package com.example.francokeyboard

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.inputmethodservice.InputMethodService
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class FrancoKeyboardService : InputMethodService() {

    private var isFrancoEnabled = true
    private var isEnglishLayout = false
    private var isSymbolsVisible = false
    private var isTranslatorOpen = false

    private var francoCapsMode = CapsMode.LOWER
    private var englishShiftState = 0 // 0 = lower, 1 = single upper, 2 = caps lock

    private val composingBuffer = StringBuilder()
    private val englishKeyViews = mutableListOf<TextView>()

    private lateinit var btnToggleFranco: TextView
    private lateinit var btnCapsMode: TextView
    private lateinit var btnOpenTranslator: TextView
    private lateinit var btnSpace: TextView
    private lateinit var btnToggleSymbols: TextView
    private lateinit var btnShiftEn: TextView
    private lateinit var tvPreview: TextView

    private lateinit var layoutKeyboardContainer: LinearLayout
    private lateinit var layoutTranslatorPanel: LinearLayout
    private lateinit var layoutArabicKeys: LinearLayout
    private lateinit var layoutEnglishKeys: LinearLayout
    private lateinit var layoutSymbolKeys: LinearLayout

    private lateinit var tvPanelSource: TextView
    private lateinit var tvPanelResult: TextView

    override fun onCreateInputView(): View {
        val rootView = layoutInflater.inflate(R.layout.keyboard_view, null)

        btnToggleFranco = rootView.findViewById(R.id.btnToggleFranco)
        btnCapsMode = rootView.findViewById(R.id.btnCapsMode)
        btnOpenTranslator = rootView.findViewById(R.id.btnOpenTranslator)
        btnSpace = rootView.findViewById(R.id.btnSpace)
        btnToggleSymbols = rootView.findViewById(R.id.btnToggleSymbols)
        btnShiftEn = rootView.findViewById(R.id.btnShiftEn)
        tvPreview = rootView.findViewById(R.id.tvPreview)

        layoutKeyboardContainer = rootView.findViewById(R.id.layoutKeyboardContainer)
        layoutTranslatorPanel = rootView.findViewById(R.id.layoutTranslatorPanel)
        layoutArabicKeys = rootView.findViewById(R.id.layoutArabicKeys)
        layoutEnglishKeys = rootView.findViewById(R.id.layoutEnglishKeys)
        layoutSymbolKeys = rootView.findViewById(R.id.layoutSymbolKeys)

        tvPanelSource = rootView.findViewById(R.id.tvPanelSource)
        tvPanelResult = rootView.findViewById(R.id.tvPanelResult)

        englishKeyViews.clear()
        attachKeyListeners(rootView)

        // زرار تشغيل/إيقاف الفرنكو
        btnToggleFranco.setOnClickListener {
            commitPendingComposing()
            if (isEnglishLayout) {
                isEnglishLayout = false
                isSymbolsVisible = false
            }
            isFrancoEnabled = !isFrancoEnabled
            updateAllUI()
        }

        // زرار كابيتال وسمول للفرنكو (aa -> Aa -> AA)
        btnCapsMode.setOnClickListener {
            francoCapsMode = when (francoCapsMode) {
                CapsMode.LOWER -> CapsMode.TITLE
                CapsMode.TITLE -> CapsMode.UPPER
                CapsMode.UPPER -> CapsMode.LOWER
            }
            // تحديث الكلمة الحالية لو المستخدم بيكتبها
            if (composingBuffer.isNotEmpty() && isFrancoEnabled) {
                val live = FrancoConverter.convertWord(composingBuffer.toString(), francoCapsMode)
                tvPreview.text = "${composingBuffer} ➔ $live"
                currentInputConnection?.setComposingText(live, 1)
            }
            updateAllUI()
        }

        // زرار فتح/إغلاق المترجم المدمج (فرنكو ⬅️ عربي)
        btnOpenTranslator.setOnClickListener {
            commitPendingComposing()
            isTranslatorOpen = !isTranslatorOpen
            updateAllUI()
            if (isTranslatorOpen) {
                pasteAndTranslateFromClipboard(silent = true)
            }
        }

        rootView.findViewById<TextView>(R.id.btnCloseTranslator).setOnClickListener {
            isTranslatorOpen = false
            updateAllUI()
        }

        rootView.findViewById<TextView>(R.id.btnPanelPaste).setOnClickListener {
            pasteAndTranslateFromClipboard(silent = false)
        }

        rootView.findViewById<TextView>(R.id.btnPanelCopy).setOnClickListener {
            val translated = tvPanelResult.text?.toString() ?: ""
            if (translated.isNotBlank() && !translated.startsWith("الترجمة بالعربي")) {
                val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                clipboard.setPrimaryClip(ClipData.newPlainText("Arabic Translation", translated))
                Toast.makeText(this, "تم نسخ الترجمة بالعربي", Toast.LENGTH_SHORT).show()
            }
        }

        rootView.findViewById<TextView>(R.id.btnPanelInsert).setOnClickListener {
            val translated = tvPanelResult.text?.toString() ?: ""
            if (translated.isNotBlank() && !translated.startsWith("الترجمة بالعربي")) {
                currentInputConnection?.commitText(translated, 1)
                isTranslatorOpen = false
                updateAllUI()
            }
        }

        // زرار تبديل اللغة (عربي/فرنكو ↔ إنجليزي) - والضغطة المطولة تفتح قائمة كيبوردات الموبايل
        val btnSwitchLang = rootView.findViewById<TextView>(R.id.btnSwitchLang)
        btnSwitchLang.setOnClickListener {
            commitPendingComposing()
            isSymbolsVisible = false
            isEnglishLayout = !isEnglishLayout
            updateAllUI()
        }
        btnSwitchLang.setOnLongClickListener {
            commitPendingComposing()
            val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
            imm.showInputMethodPicker()
            true
        }

        // زرار Shift في لوحة الإنجليزي (كابيتال وسمول)
        btnShiftEn.setOnClickListener {
            englishShiftState = (englishShiftState + 1) % 3
            updateAllUI()
        }

        // زرار الأرقام والرموز
        btnToggleSymbols.setOnClickListener {
            commitPendingComposing()
            isSymbolsVisible = !isSymbolsVisible
            updateAllUI()
        }

        // المسافة والإدخال
        btnSpace.setOnClickListener { handleSpace() }
        rootView.findViewById<TextView>(R.id.btnEnter).setOnClickListener { handleEnter() }

        // زراير المسح (مع ضغطة مطولة لمسح كلمة كاملة)
        val backspaceIds = listOf(R.id.btnBackspaceAr, R.id.btnBackspaceEn, R.id.btnBackspaceSym)
        for (id in backspaceIds) {
            val btn = rootView.findViewById<TextView>(id)
            btn.setOnClickListener { handleBackspace() }
            btn.setOnLongClickListener {
                handleDeleteWord()
                true
            }
        }

        updateAllUI()
        return rootView
    }

    private fun attachKeyListeners(view: View) {
        val tag = view.tag?.toString()
        if (tag != null) {
            if (tag.startsWith("char:")) {
                val parts = tag.split("|")
                val charStr = parts[0].removePrefix("char:")
                val longStr = parts.getOrNull(1)?.removePrefix("long:")

                view.setOnClickListener {
                    handleArabicOrSymbolInput(charStr)
                }
                if (!longStr.isNullOrEmpty()) {
                    view.setOnLongClickListener {
                        commitPendingComposing()
                        currentInputConnection?.commitText(longStr, 1)
                        true
                    }
                }
                return
            } else if (tag.startsWith("en:") && view is TextView) {
                val baseChar = tag.removePrefix("en:")
                englishKeyViews.add(view)
                view.setOnClickListener {
                    handleEnglishInput(baseChar)
                }
                return
            }
        }

        if (view is ViewGroup) {
            for (i in 0 until view.childCount) {
                attachKeyListeners(view.getChildAt(i))
            }
        }
    }

    private fun handleEnglishInput(baseChar: String) {
        val ic = currentInputConnection ?: return
        commitPendingComposing()
        val outChar = if (englishShiftState > 0) baseChar.uppercase() else baseChar.lowercase()
        ic.commitText(outChar, 1)
        if (englishShiftState == 1) {
            englishShiftState = 0
            updateAllUI()
        }
    }

    private fun handleArabicOrSymbolInput(charStr: String) {
        val ic = currentInputConnection ?: return

        if (!isFrancoEnabled || isEnglishLayout) {
            ic.commitText(charStr, 1)
            return
        }

        val ch = charStr.firstOrNull() ?: return
        if (!ch.isLetter()) {
            commitPendingComposing()
            val convertedPunct = FrancoConverter.convertWord(charStr, CapsMode.LOWER)
            ic.commitText(convertedPunct, 1)
            return
        }

        composingBuffer.append(charStr)
        val liveFranco = FrancoConverter.convertWord(composingBuffer.toString(), francoCapsMode)
        tvPreview.text = "${composingBuffer} ➔ $liveFranco"
        ic.setComposingText(liveFranco, 1)
    }

    private fun handleSpace() {
        val ic = currentInputConnection ?: return
        if (composingBuffer.isNotEmpty()) {
            val finalFranco = FrancoConverter.convertWord(composingBuffer.toString(), francoCapsMode)
            ic.commitText("$finalFranco ", 1)
            composingBuffer.clear()
            tvPreview.text = ""
        } else {
            ic.commitText(" ", 1)
        }
    }

    private fun handleEnter() {
        val ic = currentInputConnection ?: return
        commitPendingComposing()
        ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER))
        ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER))
    }

    private fun handleBackspace() {
        val ic = currentInputConnection ?: return
        if (composingBuffer.isNotEmpty()) {
            composingBuffer.deleteCharAt(composingBuffer.length - 1)
            if (composingBuffer.isEmpty()) {
                ic.setComposingText("", 1)
                tvPreview.text = ""
            } else {
                val liveFranco = FrancoConverter.convertWord(composingBuffer.toString(), francoCapsMode)
                tvPreview.text = "${composingBuffer} ➔ $liveFranco"
                ic.setComposingText(liveFranco, 1)
            }
        } else {
            ic.deleteSurroundingText(1, 0)
        }
    }

    private fun handleDeleteWord() {
        val ic = currentInputConnection ?: return
        if (composingBuffer.isNotEmpty()) {
            composingBuffer.clear()
            ic.setComposingText("", 1)
            tvPreview.text = ""
        } else {
            val before = ic.getTextBeforeCursor(25, 0)?.toString() ?: ""
            if (before.isNotEmpty()) {
                val trimmed = before.trimEnd()
                val lastSpace = trimmed.lastIndexOf(' ')
                val deleteCount = if (lastSpace == -1) before.length else before.length - lastSpace
                ic.deleteSurroundingText(deleteCount, 0)
            }
        }
    }

    private fun commitPendingComposing() {
        val ic = currentInputConnection ?: return
        if (composingBuffer.isNotEmpty()) {
            val finalFranco = FrancoConverter.convertWord(composingBuffer.toString(), francoCapsMode)
            ic.commitText(finalFranco, 1)
            composingBuffer.clear()
            tvPreview.text = ""
        }
    }

    private fun pasteAndTranslateFromClipboard(silent: Boolean) {
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = clipboard.primaryClip
        val copiedText = clip?.getItemAt(0)?.coerceToText(this)?.toString()?.trim() ?: ""

        if (copiedText.isEmpty()) {
            if (!silent) {
                Toast.makeText(this, "الحافظة فاضية - انسخ رسالة فرنكو الأول", Toast.LENGTH_SHORT).show()
            }
            return
        }

        tvPanelSource.text = "النص: $copiedText"
        tvPanelResult.text = FrancoConverter.translateFrancoToArabic(copiedText)
    }

    private fun updateAllUI() {
        // المترجم vs الكيبورد
        layoutTranslatorPanel.visibility = if (isTranslatorOpen) View.VISIBLE else View.GONE
        layoutKeyboardContainer.visibility = if (isTranslatorOpen) View.GONE else View.VISIBLE
        btnOpenTranslator.setBackgroundResource(if (isTranslatorOpen) R.drawable.chip_blue_bg else R.drawable.chip_off_bg)

        // اختيار اللوحة الظاهرة
        layoutSymbolKeys.visibility = if (isSymbolsVisible) View.VISIBLE else View.GONE
        layoutArabicKeys.visibility = if (!isSymbolsVisible && !isEnglishLayout) View.VISIBLE else View.GONE
        layoutEnglishKeys.visibility = if (!isSymbolsVisible && isEnglishLayout) View.VISIBLE else View.GONE

        // زرار الفرنكو
        if (isFrancoEnabled && !isEnglishLayout) {
            btnToggleFranco.text = "فرنكو: شغال"
            btnToggleFranco.setBackgroundResource(R.drawable.chip_on_bg)
        } else if (isEnglishLayout) {
            btnToggleFranco.text = "English"
            btnToggleFranco.setBackgroundResource(R.drawable.chip_blue_bg)
        } else {
            btnToggleFranco.text = "عربي عادي"
            btnToggleFranco.setBackgroundResource(R.drawable.chip_off_bg)
        }

        // زرار الكابيتال والسمول في الشريط العلوي
        when (francoCapsMode) {
            CapsMode.LOWER -> {
                btnCapsMode.text = "aa"
                btnCapsMode.setBackgroundResource(R.drawable.chip_off_bg)
            }
            CapsMode.TITLE -> {
                btnCapsMode.text = "Aa"
                btnCapsMode.setBackgroundResource(R.drawable.chip_blue_bg)
            }
            CapsMode.UPPER -> {
                btnCapsMode.text = "AA"
                btnCapsMode.setBackgroundResource(R.drawable.chip_blue_bg)
            }
        }

        // زرار المسافة والرموز
        btnSpace.text = when {
            isEnglishLayout -> "English"
            isFrancoEnabled -> "فرنكو"
            else -> "العربية"
        }
        btnToggleSymbols.text = when {
            isSymbolsVisible && isEnglishLayout -> "ABC"
            isSymbolsVisible -> "أ ب ج"
            isEnglishLayout -> "?123"
            else -> "؟٣٢١"
        }

        // تحديث شكل حروف الإنجليزي (كابيتال / سمول) وزرار Shift
        val showUpper = englishShiftState > 0
        for (tv in englishKeyViews) {
            val base = tv.tag?.toString()?.removePrefix("en:") ?: continue
            tv.text = if (showUpper) base.uppercase() else base.lowercase()
        }
        when (englishShiftState) {
            0 -> {
                btnShiftEn.text = "⇧"
                btnShiftEn.setBackgroundResource(R.drawable.key_special_bg)
            }
            1 -> {
                btnShiftEn.text = "⬆"
                btnShiftEn.setBackgroundResource(R.drawable.chip_blue_bg)
            }
            2 -> {
                btnShiftEn.text = "⇪"
                btnShiftEn.setBackgroundResource(R.drawable.chip_blue_bg)
            }
        }
    }

    override fun onFinishInput() {
        super.onFinishInput()
        composingBuffer.clear()
        if (::tvPreview.isInitialized) {
            tvPreview.text = ""
        }
    }
}
