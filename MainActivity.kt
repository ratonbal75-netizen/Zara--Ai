package ai.zara.assistant

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.RecognitionListener
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {
    private var tts: TextToSpeech? = null
    private var recognizer: SpeechRecognizer? = null
    private lateinit var status: TextView
    private lateinit var input: EditText
    private lateinit var chat: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)
        buildScreen()
    }

    private fun buildScreen() {
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 36, 28, 24)
            gravity = Gravity.CENTER_HORIZONTAL
            setBackgroundColor(0xFF101020.toInt())
        }
        val title = TextView(this).apply {
            text = "ZARA AI"
            textSize = 30f
            setTextColor(0xFFE4D7FF.toInt())
            gravity = Gravity.CENTER
        }
        status = TextView(this).apply {
            text = "হ্যালো জান! আমি ZARA। কী করতে হবে বলো?"
            textSize = 16f
            setTextColor(0xFFFFFFFF.toInt())
            gravity = Gravity.CENTER
            setPadding(8, 18, 8, 18)
        }
        chat = TextView(this).apply {
            text = "ZARA: আমি প্রস্তুত। নিচে লিখে বা মাইক্রোফোনে কথা বলো।"
            textSize = 15f
            setTextColor(0xFFECE7F5.toInt())
            setPadding(12, 12, 12, 12)
        }
        val scroll = ScrollView(this).apply { addView(chat) }
        input = EditText(this).apply {
            hint = "এখানে লিখো..."
            setHintTextColor(0xFFAAA3B8.toInt())
            setTextColor(0xFFFFFFFF.toInt())
            setSingleLine(false)
        }
        page.addView(title)
        page.addView(status)
        page.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        page.addView(input, LinearLayout.LayoutParams(-1, -2))
        page.addView(makeButton("🎙 কথা বলো", ::listen))
        page.addView(makeButton("পাঠাও", ::handleTyped))
        page.addView(makeButton("YouTube খুলুন") { launchPackage("com.google.android.youtube", "YouTube") })
        page.addView(makeButton("WhatsApp খুলুন") { launchPackage("com.whatsapp", "WhatsApp") })
        page.addView(makeButton("Facebook খুলুন") { launchPackage("com.facebook.katana", "Facebook") })
        page.addView(makeButton("Google Maps খুলুন") { launchPackage("com.google.android.apps.maps", "Google Maps") })
        setContentView(page)
    }

    private fun makeButton(label: String, action: () -> Unit): Button =
        Button(this).apply {
            text = label
            setOnClickListener { action() }
        }

    override fun onInit(result: Int) {
        if (result == TextToSpeech.SUCCESS) {
            tts?.language = Locale("bn", "BD")
            tts?.setSpeechRate(0.94f)
        }
    }

    private fun speak(message: String) {
        status.text = message
        tts?.speak(message, TextToSpeech.QUEUE_FLUSH, null, "ZARA_REPLY")
    }

    private fun listen() {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            speak("তোমার ফোনে voice recognition service পাওয়া যাচ্ছে না।")
            return
        }
        recognizer?.destroy()
        recognizer = SpeechRecognizer.createSpeechRecognizer(this).also { sr ->
            sr.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) { status.text = "শুনছি..." }
                override fun onBeginningOfSpeech() {}
                override fun onRmsChanged(rmsdB: Float) {}
                override fun onBufferReceived(buffer: ByteArray?) {}
                override fun onEndOfSpeech() { status.text = "কথা বুঝে নিচ্ছি..." }
                override fun onError(error: Int) { status.text = "শুনতে সমস্যা হয়েছে। আবার চেষ্টা করো।" }
                override fun onResults(results: Bundle?) {
                    val words = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()
                    input.setText(words)
                    handleCommand(words)
                }
                override fun onPartialResults(partialResults: Bundle?) {}
                override fun onEvent(eventType: Int, params: Bundle?) {}
            })
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, "bn-BD")
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "bn-BD")
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
            }
            sr.startListening(intent)
        }
    }

    private fun handleTyped() = handleCommand(input.text.toString())

    private fun handleCommand(raw: String) {
        val command = raw.trim()
        if (command.isBlank()) return
        chat.text = "তুমি: $command\n\n" + chat.text
        val lower = command.lowercase(Locale.ROOT)
        when {
            lower.contains("youtube") || command.contains("ইউটিউব") -> {
                if (lower.contains("search") || command.contains("সার্চ") || command.contains("খুঁজ")) {
                    val q = command.replace(Regex("(?i)youtube|search"), "").trim()
                    openUrl("https://www.youtube.com/results?search_query=${Uri.encode(q)}")
                } else launchPackage("com.google.android.youtube", "YouTube")
            }
            lower.contains("whatsapp") || command.contains("হোয়াটসঅ্যাপ") || command.contains("হোয়াটসঅ্যাপ") ->
                launchPackage("com.whatsapp", "WhatsApp")
            lower.contains("facebook") || command.contains("ফেসবুক") ->
                launchPackage("com.facebook.katana", "Facebook")
            lower.contains("google") || command.contains("গুগল") || command.contains("সার্চ") ->
                openUrl("https://www.google.com/search?q=${Uri.encode(command)}")
            else -> speak("আমি কথাটি পেয়েছি: $command। এই starter সংস্করণে এখনো AI উত্তর সংযুক্ত করা হয়নি।")
        }
    }

    private fun launchPackage(packageName: String, appName: String) {
        val launch = packageManager.getLaunchIntentForPackage(packageName)
        if (launch != null) startActivity(launch)
        else {
            Toast.makeText(this, "$appName ইনস্টল নেই।", Toast.LENGTH_SHORT).show()
            speak("$appName অ্যাপটি ফোনে পাওয়া যাচ্ছে না।")
        }
    }

    private fun openUrl(url: String) {
        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }

    override fun onDestroy() {
        recognizer?.destroy()
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}
