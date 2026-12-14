package com.jarvis.assistant

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.app.ActivityCompat
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {
    private lateinit var status: TextView
    private var tts: TextToSpeech? = null
    private val requestAudio = 100

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(36, 70, 36, 36)
            setBackgroundColor(0xFF071426.toInt())
        }
        val title = TextView(this).apply {
            text = "J.A.R.V.I.S."
            textSize = 32f
            setTextColor(0xFF55C8FF.toInt())
        }
        status = TextView(this).apply {
            text = "नमस्ते! माइक दबाकर हिंदी में आदेश दें।"
            textSize = 18f
            setTextColor(0xFFFFFFFF.toInt())
            setPadding(0, 36, 0, 36)
        }
        val listen = Button(this).apply {
            text = "🎙 बोलकर आदेश दें"
            setOnClickListener { listenNow() }
        }
        layout.addView(title)
        layout.addView(status)
        layout.addView(listen)
        setContentView(layout)
    }

    private fun listenNow() {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.RECORD_AUDIO), requestAudio)
            return
        }
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "hi-IN")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "JARVIS को आदेश दें")
        }
        try {
            startActivityForResult(intent, 101)
        } catch (_: Exception) {
            status.text = "इस फोन पर Speech Recognition उपलब्ध नहीं है।"
        }
    }

    @Deprecated("Android callback")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 101 && resultCode == RESULT_OK) {
            val words = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull().orEmpty()
            status.text = "आपने कहा: $words"
            handleCommand(words.lowercase(Locale("hi", "IN")))
        }
    }

    private fun handleCommand(command: String) {
        when {
            command.contains("youtube") || command.contains("यूट्यूब") ->
                openApp("com.google.android.youtube", "YouTube खोल रहा हूँ।")
            command.contains("chrome") || command.contains("क्रोम") || command.contains("ब्राउज़र") ->
                openApp("com.android.chrome", "Chrome खोल रहा हूँ।")
            command.contains("कैमरा") || command.contains("camera") ->
                launchIntent(Intent("android.media.action.IMAGE_CAPTURE"), "कैमरा खोल रहा हूँ।")
            command.contains("सेटिंग") || command.contains("settings") ->
                launchIntent(Intent(android.provider.Settings.ACTION_SETTINGS), "सेटिंग खोल रहा हूँ।")
            command.contains("समय") || command.contains("time") -> {
                val now = java.text.SimpleDateFormat("hh:mm a", Locale.getDefault()).format(java.util.Date())
                speak("अभी समय है $now")
            }
            command.contains("गूगल पर") || command.contains("सर्च") || command.contains("search") -> {
                val query = command.replace("गूगल पर", "").replace("सर्च करो", "").replace("search", "").trim()
                val web = Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://www.google.com/search?q=" + android.net.Uri.encode(query)))
                launchIntent(web, "Google पर खोज रहा हूँ।")
            }
            else -> speak("यह आदेश अभी मेरी शुरुआती सूची में नहीं है।")
        }
    }

    private fun openApp(packageName: String, message: String) {
        val launch = packageManager.getLaunchIntentForPackage(packageName)
        if (launch != null) {
            speak(message)
            startActivity(launch)
        } else speak("यह ऐप आपके फोन में नहीं मिला।")
    }

    private fun launchIntent(intent: Intent, message: String) {
        if (intent.resolveActivity(packageManager) != null) {
            speak(message)
            startActivity(intent)
        } else speak("यह सुविधा इस फोन पर उपलब्ध नहीं है।")
    }

    private fun speak(message: String) {
        status.text = message
        tts?.speak(message, TextToSpeech.QUEUE_FLUSH, null, "jarvis_reply")
    }

    override fun onInit(statusCode: Int) {
        if (statusCode == TextToSpeech.SUCCESS) tts?.language = Locale("hi", "IN")
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}
