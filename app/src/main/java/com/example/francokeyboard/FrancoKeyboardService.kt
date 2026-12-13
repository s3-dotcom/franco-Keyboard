package com.example.francokeyboard

import android.inputmethodservice.InputMethodService
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat

class FrancoKeyboardService : InputMethodService() {

    private var isFrancoEnabled = true
    private var isSymbolsVisible = false
    private val composingBuffer = StringBuilder()

    private lateinit var btnToggleFranco: Button
    private lateinit var btnSpace: Button
    private lateinit var btnToggleSymbols: Button
    private lateinit var tvPreview: TextView
    private lateinit var layoutArabicKeys: LinearLayout
    private lateinit var layoutSymbolKeys: LinearLayout

    override fun onCreateInputView(): View {
        val rootView = layoutInflater.inflate(R.layout.keyboard_view, null)

        btnToggleFranco = rootView.findViewById(R.id.btnToggleFranco)
        btnSpace = rootView.findViewById(R.id.btnSpace)
        btnToggleSymbols = rootView.findViewById(R.id.btnToggleSymbols)
        tvPreview = rootView.findViewById(R.id.tvPreview)
        layoutArabicKeys = rootView.findViewById(R.id.layoutArabicKeys)
        layoutSymbolKeys = rootView.findViewById(R.id.layoutSymbolKeys)

        attachCharKeyListeners(rootView)

        btnToggleFranco.setOnClickListener {
            commitPendingComposing()
            isFrancoEnabled = !isFrancoEnabled
            updateModeUI()
        }

        rootView.findViewById<Button>(R.id.btnSwitchIme).setOnClickListener {
            commitPendingComposing()
            val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
            imm.showInputMethodPicker()
        }

        btnSpace.setOnClickListener {
            handleSpace()
        }

        rootView.findViewById<Button>(R.id.btnEnter).setOnClickListener {
            handleEnter()
        }

        rootView.findViewById<Button>(R.id.btnBackspaceAr).setOnClickListener {
            handleBackspace()
        }
        rootView.findViewById<Button>(R.id.btnBackspaceSym).setOnClickListener {
            handleBackspace()
        }

        btnToggleSymbols.setOnClickListener {
            isSymbolsVisible = !isSymbolsVisible
            layoutArabicKeys.visibility = if (isSymbolsVisible) View.GONE else View.VISIBLE
            layoutSymbolKeys.visibility = if (isSymbolsVisible) View.VISIBLE else View.GONE
            btnToggleSymbols.text = if (isSymbolsVisible) "أ ب ج" else "؟٣٢١"
        }

        updateModeUI()
        return rootView
    }

    private fun attachCharKeyListeners(view: View) {
        if (view is ViewGroup) {
            for (i in 0 until view.childCount) {
                attachCharKeyListeners(view.getChildAt(i))
            }
        } else if (view is Button) {
            val tag = view.tag?.toString() ?: return
            if (tag.startsWith("char:")) {
                val charStr = tag.removePrefix("char:")
                view.setOnClickListener {
                    handleCharacterInput(charStr)
                }
            }
        }
    }

    private fun handleCharacterInput(charStr: String) {
        val ic = currentInputConnection ?: return

        if (!isFrancoEnabled) {
            ic.commitText(charStr, 1)
            return
        }

        val ch = charStr.firstOrNull() ?: return
        if (!ch.isLetter()) {
            commitPendingComposing()
            val convertedPunct = FrancoConverter.convertWord(charStr)
            ic.commitText(convertedPunct, 1)
            return
        }

        composingBuffer.append(charStr)
        val liveFranco = FrancoConverter.convertWord(composingBuffer.toString())
        tvPreview.text = "${composingBuffer} ➔ $liveFranco"
        ic.setComposingText(liveFranco, 1)
    }

    private fun handleSpace() {
        val ic = currentInputConnection ?: return
        if (composingBuffer.isNotEmpty()) {
            val finalFranco = FrancoConverter.convertWord(composingBuffer.toString())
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
                val liveFranco = FrancoConverter.convertWord(composingBuffer.toString())
                tvPreview.text = "${composingBuffer} ➔ $liveFranco"
                ic.setComposingText(liveFranco, 1)
            }
        } else {
            ic.deleteSurroundingText(1, 0)
        }
    }

    private fun commitPendingComposing() {
        val ic = currentInputConnection ?: return
        if (composingBuffer.isNotEmpty()) {
            val finalFranco = FrancoConverter.convertWord(composingBuffer.toString())
            ic.commitText(finalFranco, 1)
            composingBuffer.clear()
            tvPreview.text = ""
        }
    }

    private fun updateModeUI() {
        if (isFrancoEnabled) {
            btnToggleFranco.text = "فرنكو: شغال"
            btnToggleFranco.setBackgroundColor(ContextCompat.getColor(this, R.color.toggle_on_bg))
            btnSpace.text = "فرنكو (عربي)"
        } else {
            btnToggleFranco.text = "فرنكو: مقفول"
            btnToggleFranco.setBackgroundColor(ContextCompat.getColor(this, R.color.toggle_off_bg))
            btnSpace.text = "العربية"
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
