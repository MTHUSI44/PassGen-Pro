package com.example.passgenpro

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.materialswitch.MaterialSwitch
import kotlin.random.Random

class MainActivity : AppCompatActivity() {

    private lateinit var editTextLength: EditText
    private lateinit var seekBarLength: SeekBar
    private lateinit var buttonGenerate: Button
    private lateinit var editTextGeneratedPassword: EditText
    private lateinit var textViewStrength: TextView
    private lateinit var buttonCopy: Button
    private lateinit var imageViewCopyIcon: ImageView
    
    // Customization Switches
    private lateinit var switchUppercase: MaterialSwitch
    private lateinit var switchNumbers: MaterialSwitch
    private lateinit var switchSymbols: MaterialSwitch

    // New Buttons
    private lateinit var buttonTips: Button
    private lateinit var buttonHistory: Button

    // History list
    private val passwordHistory = mutableListOf<String>()
    private val MAX_HISTORY_SIZE = 5

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Initialize Views
        editTextLength = findViewById(R.id.editTextTextLength)
        seekBarLength = findViewById(R.id.seekBarLength)
        buttonGenerate = findViewById(R.id.buttonGenerate)
        editTextGeneratedPassword = findViewById(R.id.editTextGeneratedPassword)
        textViewStrength = findViewById(R.id.textViewStrength)
        buttonCopy = findViewById(R.id.buttonCopy)
        imageViewCopyIcon = findViewById(R.id.imageViewCopyIcon)
        
        // Initialize Switches
        switchUppercase = findViewById(R.id.switchUppercase)
        switchNumbers = findViewById(R.id.switchNumbers)
        switchSymbols = findViewById(R.id.switchSymbols)

        // Initialize New Buttons
        buttonTips = findViewById(R.id.buttonTips)
        buttonHistory = findViewById(R.id.buttonHistory)

        // Set default values
        val defaultLength = 12
        seekBarLength.max = 32
        seekBarLength.progress = defaultLength
        editTextLength.setText(defaultLength.toString())

        // SeekBar change listener
        seekBarLength.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) {
                    val length = if (progress < 4) 4 else progress
                    if (length != progress) seekBar?.progress = length
                    editTextLength.setText(length.toString())
                }
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        // Length EditText change listener
        editTextLength.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                val input = s.toString()
                if (input.isNotEmpty()) {
                    val length = input.toIntOrNull() ?: 0
                    if (length in 0..32) seekBarLength.progress = length
                    else if (length > 32) seekBarLength.progress = 32
                }
            }
        })

        // Password EditText change listener (for manual entry)
        editTextGeneratedPassword.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                val password = s.toString()
                if (password.isNotEmpty()) {
                    updateStrengthIndicator(password)
                } else {
                    textViewStrength.text = ""
                }
            }
        })

        // Generate button click listener
        buttonGenerate.setOnClickListener {
            val lengthStr = editTextLength.text.toString()
            if (lengthStr.isNotEmpty()) {
                val length = lengthStr.toIntOrNull() ?: 0
                if (length in 4..50) {
                    val password = generatePassword(length)
                    if (password.isNotEmpty()) {
                        editTextGeneratedPassword.setText(password)
                        updateStrengthIndicator(password)
                        addToHistory(password)
                    }
                } else {
                    val msg = if (length < 4) "Min length is 4" else "Max length is 50"
                    Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
                }
            }
        }

        // Copy actions
        buttonCopy.setOnClickListener { copyToClipboard() }
        imageViewCopyIcon.setOnClickListener { copyToClipboard() }

        // Tips button listener
        buttonTips.setOnClickListener { showTipsDialog() }

        // History button listener
        buttonHistory.setOnClickListener { showHistoryDialog() }
    }

    private fun generatePassword(length: Int): String {
        var charset = "abcdefghijklmnopqrstuvwxyz"
        if (switchUppercase.isChecked) charset += "ABCDEFGHIJKLMNOPQRSTUVWXYZ"
        if (switchNumbers.isChecked) charset += "0123456789"
        if (switchSymbols.isChecked) charset += "!@#$%^&*()_+"

        if (charset.isEmpty()) {
            Toast.makeText(this, getString(R.string.error_no_option), Toast.LENGTH_SHORT).show()
            return ""
        }

        return (1..length)
            .map { charset[Random.nextInt(charset.length)] }
            .joinToString("")
    }

    private fun updateStrengthIndicator(password: String) {
        val length = password.length
        val hasNumbers = password.any { it.isDigit() }
        val hasSymbols = password.any { !it.isLetterOrDigit() }
        val hasUpper = password.any { it.isUpperCase() }
        val hasLower = password.any { it.isLowerCase() }
        
        var score = 0
        if (length >= 8) score++
        if (length >= 12) score++
        if (hasNumbers) score++
        if (hasSymbols) score++
        if (hasUpper) score++
        if (hasLower) score++

        when {
            score <= 2 -> {
                textViewStrength.text = getString(R.string.strength_format, getString(R.string.strength_weak))
                textViewStrength.setTextColor(Color.RED)
            }
            score <= 4 -> {
                textViewStrength.text = getString(R.string.strength_format, getString(R.string.strength_medium))
                textViewStrength.setTextColor(Color.parseColor("#FFA500"))
            }
            else -> {
                textViewStrength.text = getString(R.string.strength_format, getString(R.string.strength_strong))
                textViewStrength.setTextColor(Color.GREEN)
            }
        }
    }

    private fun addToHistory(password: String) {
        if (passwordHistory.size >= MAX_HISTORY_SIZE) {
            passwordHistory.removeAt(0)
        }
        passwordHistory.add(password)
    }

    private fun showTipsDialog() {
        val tips = arrayOf(
            getString(R.string.tip_1),
            getString(R.string.tip_2),
            getString(R.string.tip_3)
        ).joinToString("\n\n")

        AlertDialog.Builder(this)
            .setTitle(R.string.tips_title)
            .setMessage(tips)
            .setPositiveButton(R.string.close, null)
            .show()
    }

    private fun showHistoryDialog() {
        if (passwordHistory.isEmpty()) {
            Toast.makeText(this, R.string.no_history, Toast.LENGTH_SHORT).show()
            return
        }

        val historyItems = passwordHistory.reversed().toTypedArray()
        
        AlertDialog.Builder(this)
            .setTitle(R.string.history_title)
            .setItems(historyItems) { _, which ->
                val selectedPassword = historyItems[which]
                editTextGeneratedPassword.setText(selectedPassword)
                // Strength indicator will be updated by TextWatcher
                copyToClipboard(selectedPassword)
            }
            .setNeutralButton(R.string.clear_history) { _, _ ->
                passwordHistory.clear()
                Toast.makeText(this, "History cleared", Toast.LENGTH_SHORT).show()
            }
            .setPositiveButton(R.string.close, null)
            .show()
    }

    private fun copyToClipboard(password: String? = null) {
        val textToCopy = password ?: editTextGeneratedPassword.text.toString()
        if (textToCopy.isNotEmpty()) {
            val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val clip = ClipData.newPlainText("Generated Password", textToCopy)
            clipboard.setPrimaryClip(clip)
            Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show()
        }
    }
}
