package com.example.francokeyboard

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.text.Editable
import android.text.TextWatcher
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val btnEnable = findViewById<TextView>(R.id.btnEnableKeyboard)
        val btnSelect = findViewById<TextView>(R.id.btnSelectKeyboard)
        val etFrancoInput = findViewById<EditText>(R.id.etFrancoInput)
        val tvArabicOutput = findViewById<TextView>(R.id.tvArabicOutput)
        val btnPasteFranco = findViewById<TextView>(R.id.btnPasteFranco)
        val btnCopyArabic = findViewById<TextView>(R.id.btnCopyArabic)

        btnEnable.setOnClickListener {
            startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
        }

        btnSelect.setOnClickListener {
            val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
            imm.showInputMethodPicker()
        }

        // ترجمة فورية بمجرد الكتابة أو اللصق
        etFrancoInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                val text = s?.toString()?.trim() ?: ""
                if (text.isEmpty()) {
                    tvArabicOutput.text = "الترجمة بالعربي هتظهر هنا..."
                } else {
                    tvArabicOutput.text = FrancoConverter.translateFrancoToArabic(text)
                }
            }
        })

        btnPasteFranco.setOnClickListener {
            val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val clip = clipboard.primaryClip
            val copied = clip?.getItemAt(0)?.coerceToText(this)?.toString() ?: ""
            if (copied.isBlank()) {
                Toast.makeText(this, "الحافظة فاضية - انسخ رسالة فرنكو الأول", Toast.LENGTH_SHORT).show()
            } else {
                etFrancoInput.setText(copied)
                etFrancoInput.setSelection(copied.length)
            }
        }

        btnCopyArabic.setOnClickListener {
            val translated = tvArabicOutput.text?.toString() ?: ""
            if (translated.isNotBlank() && !translated.startsWith("الترجمة بالعربي")) {
                val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                clipboard.setPrimaryClip(ClipData.newPlainText("Arabic Translation", translated))
                Toast.makeText(this, "تم نسخ الترجمة", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
