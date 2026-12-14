package com.jarvis.assistant

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.view.View
import android.widget.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {
    private lateinit var status: TextView
    private lateinit var input: EditText
    private lateinit var root: LinearLayout
    private var tts: TextToSpeech? = null
    private val prefs by lazy { getSharedPreferences("jarvis", MODE_PRIVATE) }
    private var language = "hi-IN"
    private var lightMode = false

    private val bg get() = if (lightMode) 0xFFF2F6FC.toInt() else 0xFF071426.toInt()
    private val panel get() = if (lightMode) 0xFFFFFFFF.toInt() else 0xFF10243B.toInt()
    private val primary get() = if (lightMode) 0xFF10243B.toInt() else 0xFFFFFFFF.toInt()
    private val muted get() = if (lightMode) 0xFF52657A.toInt() else 0xFF9DB2C9.toInt()
    private val cyan = 0xFF55C8FF.toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        language = prefs.getString("language", "hi-IN") ?: "hi-IN"
        lightMode = prefs.getBoolean("light", false)
        tts = TextToSpeech(this, this)
        renderHome()
    }

    private fun renderHome() {
        val scroll = ScrollView(this).apply { setBackgroundColor(bg); isFillViewport = true }
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(24), dp(22), dp(28))
            setBackgroundColor(bg)
        }
        scroll.addView(root)

        val top = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        val heading = TextView(this).apply {
            text = "J.A.R.V.I.S."; textSize = 29f; letterSpacing = .08f
            setTextColor(cyan); typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
        }
        top.addView(heading, LinearLayout.LayoutParams(0, -2, 1f))
        val settings = TextView(this).apply {
            text = "⚙"; textSize = 27f; gravity = Gravity.CENTER; setTextColor(primary)
            setPadding(dp(12), dp(4), dp(4), dp(4)); setOnClickListener { showSettings() }
        }
        top.addView(settings)
        root.addView(top)

        val subtitle = TextView(this).apply {
            text = if (language == "hi-IN") "आपका स्मार्ट वॉइस असिस्टेंट" else "YOUR PERSONAL VOICE ASSISTANT"
            textSize = 11f; letterSpacing = .16f; setTextColor(muted); setPadding(0, dp(5), 0, dp(14))
        }
        root.addView(subtitle)

        val orb = AssistantOrb(this).apply { setOnClickListener { listenNow() } }
        root.addView(orb, LinearLayout.LayoutParams(-1, dp(190)).apply { bottomMargin = dp(8) })
        val hint = TextView(this).apply {
            text = if (language == "hi-IN") "नमस्ते! मैं आपकी क्या मदद करूँ?" else "HELLO! HOW CAN I HELP YOU?"
            textSize = 18f; gravity = Gravity.CENTER; setTextColor(primary); setPadding(0, dp(3), 0, dp(14))
        }
        root.addView(hint)

        status = TextView(this).apply {
            text = if (language == "hi-IN") "तैयार हूँ — माइक दबाकर बोलें या नीचे लिखें।" else "Ready — tap the mic or type a command below."
            textSize = 14f; gravity = Gravity.CENTER; setTextColor(muted); setPadding(dp(12), dp(12), dp(12), dp(12))
            background = rounded(panel, 14)
        }
        root.addView(status, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(14) })

        val mic = Button(this).apply {
            text = if (language == "hi-IN") "🎙  बोलकर आदेश दें" else "🎙  SPEAK TO JARVIS"
            isAllCaps = false; textSize = 16f; setTextColor(0xFF041321.toInt())
            background = rounded(cyan, 16); setOnClickListener { listenNow() }
        }
        root.addView(mic, LinearLayout.LayoutParams(-1, dp(54)).apply { bottomMargin = dp(12) })

        input = EditText(this).apply {
            hint = if (language == "hi-IN") "यहाँ अपना आदेश लिखें..." else "Type a command..."
            textSize = 15f; setTextColor(primary); setHintTextColor(muted)
            setSingleLine(true); setPadding(dp(15), 0, dp(12), 0); background = rounded(panel, 14)
        }
        root.addView(input, LinearLayout.LayoutParams(-1, dp(52)).apply { bottomMargin = dp(9) })
        val send = Button(this).apply {
            text = if (language == "hi-IN") "आदेश भेजें" else "SEND COMMAND"
            isAllCaps = false; setTextColor(primary); background = rounded(0xFF1B3A58.toInt(), 14)
            setOnClickListener { val cmd = input.text.toString().trim(); if (cmd.isNotEmpty()) handleCommand(cmd) }
        }
        root.addView(send, LinearLayout.LayoutParams(-1, dp(48)).apply { bottomMargin = dp(20) })

        val quickTitle = TextView(this).apply {
            text = if (language == "hi-IN") "QUICK ACTIONS" else "QUICK ACTIONS"
            textSize = 11f; letterSpacing = .15f; setTextColor(muted); setPadding(0, 0, 0, dp(10))
        }
        root.addView(quickTitle)
        val row1 = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        addQuick(row1, "▶", "YouTube") { openApp("com.google.android.youtube", "YouTube") }
        addQuick(row1, "🌐", "Chrome") { openApp("com.android.chrome", "Chrome") }
        addQuick(row1, "📞", if (language == "hi-IN") "कॉल" else "Call") { dialNumber("") }
        root.addView(row1)
        val row2 = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        addQuick(row2, "💬", "SMS") { composeSms("") }
        addQuick(row2, "⏰", if (language == "hi-IN") "अलार्म" else "Alarm") { setAlarm(7, 0) }
        addQuick(row2, "⚙", if (language == "hi-IN") "सेटिंग" else "Settings") { startActivity(Intent(android.provider.Settings.ACTION_SETTINGS)) }
        root.addView(row2)

        val foot = TextView(this).apply {
            text = "JARVIS  •  ${if (language == "hi-IN") "आपकी अनुमति, आपका नियंत्रण" else "YOUR PERMISSION, YOUR CONTROL"}"
            textSize = 10f; gravity = Gravity.CENTER; setTextColor(muted); setPadding(0, dp(22), 0, 0)
        }
        root.addView(foot)
        setContentView(scroll)
    }

    private fun addQuick(row: LinearLayout, emoji: String, label: String, action: () -> Unit) {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER
            background = rounded(panel, 15); setPadding(dp(4), dp(13), dp(4), dp(12)); setOnClickListener { action() }
        }
        card.addView(TextView(this).apply { text = emoji; textSize = 22f; gravity = Gravity.CENTER; setTextColor(cyan) })
        card.addView(TextView(this).apply { text = label; textSize = 12f; gravity = Gravity.CENTER; setTextColor(primary); setPadding(0, dp(5), 0, 0) })
        row.addView(card, LinearLayout.LayoutParams(0, dp(82), 1f).apply { setMargins(0, 0, dp(8), dp(8)) })
    }

    private fun showSettings() {
        val options = arrayOf(
            if (language == "hi-IN") "भाषा बदलें" else "Change language",
            if (lightMode) "डार्क थीम" else "लाइट थीम",
            if (language == "hi-IN") "फोन की सेटिंग" else "Phone settings",
            if (language == "hi-IN") "ऐप के बारे में" else "About JARVIS"
        )
        AlertDialog.Builder(this).setTitle("JARVIS Settings").setItems(options) { _, which ->
            when (which) {
                0 -> AlertDialog.Builder(this).setTitle("Language / भाषा")
                    .setSingleChoiceItems(arrayOf("हिंदी", "English"), if (language == "hi-IN") 0 else 1) { dialog, choice ->
                        language = if (choice == 0) "hi-IN" else "en-US"
                        prefs.edit().putString("language", language).apply()
                        tts?.language = Locale.forLanguageTag(language)
                        dialog.dismiss(); renderHome()
                    }.setNegativeButton("Cancel", null).show()
                1 -> { lightMode = !lightMode; prefs.edit().putBoolean("light", lightMode).apply(); renderHome() }
                2 -> startActivity(Intent(android.provider.Settings.ACTION_SETTINGS))
                3 -> AlertDialog.Builder(this).setTitle("JARVIS").setMessage(
                    "Voice assistant starter. Microphone is used only after you tap the mic. Background wake-word listening is not enabled in this version."
                ).setPositiveButton("OK", null).show()
            }
        }.setNegativeButton("Close", null).show()
    }

    private fun listenNow() {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), 100); return
        }
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, language)
            putExtra(RecognizerIntent.EXTRA_PROMPT, if (language == "hi-IN") "JARVIS को आदेश दें" else "Speak to JARVIS")
        }
        try { startActivityForResult(intent, 101) }
        catch (_: Exception) { setStatus("Speech recognition इस फोन पर उपलब्ध नहीं है।") }
    }

    @Deprecated("Android callback")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 101 && resultCode == RESULT_OK) {
            val words = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull().orEmpty()
            setStatus("आपने कहा: $words"); handleCommand(words)
        }
    }

    private fun handleCommand(raw: String) {
        val c = raw.lowercase(Locale.ROOT)
        when {
            c.contains("youtube") || c.contains("यूट्यूब") -> openApp("com.google.android.youtube", "YouTube")
            c.contains("chrome") || c.contains("क्रोम") || c.contains("ब्राउज़र") -> openApp("com.android.chrome", "Chrome")
            c.contains("whatsapp") || c.contains("व्हाट्सएप") -> openApp("com.whatsapp", "WhatsApp")
            c.contains("instagram") || c.contains("इंस्टाग्राम") -> openApp("com.instagram.android", "Instagram")
            c.contains("camera") || c.contains("कैमरा") -> launch(Intent("android.media.action.IMAGE_CAPTURE"), "कैमरा")
            c.contains("setting") || c.contains("सेटिंग") -> launch(Intent(android.provider.Settings.ACTION_SETTINGS), "सेटिंग")
            c.contains("time") || c.contains("समय") || c.contains("कितने बजे") -> {
                val now = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date()); speak("अभी समय है $now")
            }
            c.contains("alarm") || c.contains("अलार्म") -> {
                val match = Regex("(\\d{1,2})[:.]?(\\d{2})?").find(c)
                val hour = match?.groupValues?.get(1)?.toIntOrNull() ?: 7
                val minute = match?.groupValues?.get(2)?.toIntOrNull() ?: 0
                setAlarm(hour.coerceIn(0, 23), minute.coerceIn(0, 59))
            }
            c.contains("call") || c.contains("कॉल") || c.contains("फोन लगाओ") -> {
                val number = Regex("[+]?\\d[\\d -]{7,}").find(raw)?.value?.replace(" ", "")?.replace("-", "") ?: ""
                dialNumber(number)
            }
            c.contains("message") || c.contains("sms") || c.contains("मैसेज") || c.contains("संदेश") -> {
                val number = Regex("[+]?\\d[\\d -]{7,}").find(raw)?.value?.replace(" ", "")?.replace("-", "") ?: ""
                composeSms(number)
            }
            c.contains("search") || c.contains("सर्च") || c.contains("गूगल") -> {
                val query = raw.replace(Regex("(?i)google|search|गूगल पर|सर्च करो|सर्च"), "").trim()
                launch(Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://www.google.com/search?q=" + android.net.Uri.encode(query))), "Google Search")
            }
            else -> speak("यह आदेश अभी उपलब्ध नहीं है। ऐप खोलने, कॉल, SMS, अलार्म या सर्च के लिए कहें।")
        }
    }

    private fun openApp(pkg: String, name: String) {
        val i = packageManager.getLaunchIntentForPackage(pkg)
        if (i != null) { speak("$name खोल रहा हूँ"); startActivity(i) }
        else speak("$name आपके फोन में नहीं मिला।")
    }
    private fun dialNumber(number: String) {
        val uri = if (number.isBlank()) android.net.Uri.parse("tel:") else android.net.Uri.parse("tel:$number")
        launch(Intent(Intent.ACTION_DIAL, uri), "डायलर खोल रहा हूँ। कॉल करने से पहले नंबर जाँच लें।")
    }
    private fun composeSms(number: String) {
        val uri = if (number.isBlank()) android.net.Uri.parse("smsto:") else android.net.Uri.parse("smsto:$number")
        launch(Intent(Intent.ACTION_SENDTO, uri), "मैसेज ऐप खोल रहा हूँ। भेजने से पहले संदेश जाँचें।")
    }
    private fun setAlarm(hour: Int, minute: Int) {
        val i = Intent(android.provider.AlarmClock.ACTION_SET_ALARM).apply {
            putExtra(android.provider.AlarmClock.EXTRA_HOUR, hour)
            putExtra(android.provider.AlarmClock.EXTRA_MINUTES, minute)
            putExtra(android.provider.AlarmClock.EXTRA_SKIP_UI, false)
        }
        launch(i, "अलार्म सेट करने के लिए घड़ी ऐप खोल रहा हूँ।")
    }
    private fun launch(intent: Intent, message: String) {
        if (intent.resolveActivity(packageManager) != null) { speak(message); startActivity(intent) }
        else speak("यह सुविधा इस फोन पर उपलब्ध नहीं है।")
    }
    private fun setStatus(message: String) { status.text = message }
    private fun speak(message: String) {
        setStatus(message)
        tts?.speak(message, TextToSpeech.QUEUE_FLUSH, null, "jarvis_reply")
    }
    override fun onInit(code: Int) { if (code == TextToSpeech.SUCCESS) tts?.language = Locale.forLanguageTag(language) }
    override fun onDestroy() { tts?.stop(); tts?.shutdown(); super.onDestroy() }

    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply { setColor(color); cornerRadius = dp(radius).toFloat() }
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private class AssistantOrb(context: android.content.Context) : View(context) {
        private val outer = Paint(3).apply { color = 0x3355C8FF; style = Paint.Style.STROKE; strokeWidth = 3f }
        private val inner = Paint(3).apply { color = 0xFF55C8FF.toInt(); style = Paint.Style.STROKE; strokeWidth = 5f }
        private val fill = Paint(3).apply { color = 0xFF102E49.toInt(); style = Paint.Style.FILL }
        private val text = Paint(3).apply { color = 0xFFFFFFFF.toInt(); textSize = 42f; textAlign = Paint.Align.CENTER; typeface = Typeface.create("sans-serif-light", Typeface.NORMAL) }
        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            val cx = width / 2f; val cy = height / 2f; val r = (height.coerceAtMost(width) * .34f)
            canvas.drawCircle(cx, cy, r * 1.42f, outer)
            canvas.drawCircle(cx, cy, r * 1.2f, outer)
            canvas.drawCircle(cx, cy, r, fill)
            canvas.drawCircle(cx, cy, r, inner)
            canvas.drawText("J", cx, cy + 15f, text)
        }
    }
}
