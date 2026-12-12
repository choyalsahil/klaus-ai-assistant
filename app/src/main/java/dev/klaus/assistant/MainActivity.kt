package dev.klaus.assistant

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioManager
import android.os.Bundle
import android.provider.Settings
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {
    private lateinit var output: TextView
    private var tts: TextToSpeech? = null
    private val speechRequest = 41
    private val micRequest = 42

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(36, 48, 36, 36)
            gravity = Gravity.CENTER_HORIZONTAL
        }
        layout.addView(TextView(this).apply { text = "KLAUS"; textSize = 34f })
        layout.addView(TextView(this).apply { text = "Your charming, slightly mischievous assistant — v0.1"; textSize = 16f })
        layout.addView(Button(this).apply { text = "🎙 Listen"; setOnClickListener { listen() } })
        layout.addView(Button(this).apply { text = "Accessibility settings"; setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) } })
        layout.addView(Button(this).apply { text = "Provider: Offline commands (AI coming later)"; isEnabled = false })
        output = TextView(this).apply { text = "Try: open Chrome, open settings, volume up, scroll down, click Search, type hello"; textSize = 18f }
        layout.addView(output)
        setContentView(ScrollView(this).apply { addView(layout) })
    }

    private fun listen() {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), micRequest)
            return
        }
        try {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault().toLanguageTag())
                putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak to KLAUS")
            }
            startActivityForResult(intent, speechRequest)
        } catch (e: Exception) { respond("Speech recognition is unavailable on this device.") }
    }

    @Deprecated("Legacy activity result API used to avoid extra dependencies")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == speechRequest && resultCode == RESULT_OK) {
            val command = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull() ?: return
            output.text = "You: $command"
            execute(command)
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == micRequest && grantResults.firstOrNull() == PackageManager.PERMISSION_GRANTED) listen()
    }

    private fun execute(raw: String) {
        val command = raw.trim().lowercase(Locale.ROOT)
        when {
            command.contains("open chrome") -> {
                val launch = packageManager.getLaunchIntentForPackage("com.android.chrome")
                if (launch != null) { startActivity(launch); respond("Chrome, coming right up.") }
                else respond("Chrome isn't installed, darling.")
            }
            command.contains("open settings") -> { startActivity(Intent(Settings.ACTION_SETTINGS)); respond("Settings it is.") }
            command.contains("volume up") || command.contains("volume down") -> {
                val audio = getSystemService(AUDIO_SERVICE) as AudioManager
                audio.adjustStreamVolume(AudioManager.STREAM_MUSIC, if (command.contains("up")) AudioManager.ADJUST_RAISE else AudioManager.ADJUST_LOWER, AudioManager.FLAG_SHOW_UI)
                respond("Consider it adjusted.")
            }
            command.startsWith("click ") || command.startsWith("tap ") -> {
                val target = raw.substringAfter(' ').trim()
                respond(if (KlausAccessibilityService.active?.tapText(target) == true) "Tapped $target." else "Couldn't find $target. Enable Accessibility and keep the target screen visible.")
            }
            command.contains("scroll down") -> respond(if (KlausAccessibilityService.active?.scrollDown() == true) "Scrolled." else "Nothing scrollable found.")
            command.startsWith("type ") -> respond(if (KlausAccessibilityService.active?.typeText(raw.substringAfter(' ')) == true) "Typed it." else "Select an editable field first.")
            command.contains("hello") || command.contains("hi klaus") -> respond("Hello, love. What trouble shall we get into today?")
            else -> respond("Not quite in my repertoire yet. Try a device command.")
        }
    }

    private fun respond(message: String) {
        output.text = "${output.text}\nKLAUS: $message"
        tts?.speak(message, TextToSpeech.QUEUE_FLUSH, null, "klaus-reply")
    }

    override fun onInit(status: Int) { if (status == TextToSpeech.SUCCESS) tts?.language = Locale.UK }
    override fun onDestroy() { tts?.stop(); tts?.shutdown(); super.onDestroy() }
}
