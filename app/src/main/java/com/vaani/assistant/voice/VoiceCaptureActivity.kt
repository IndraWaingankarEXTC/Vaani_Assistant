package com.vaani.assistant.voice

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import com.vaani.assistant.core.Vlog

/**
 * Listening through the system's own speech UI.
 *
 * Vaani normally runs its own recogniser so it can listen in the background and stay hands-free.
 * On some phones — HyperOS among them — that recogniser fails from a service context no matter what
 * it is asked for. This is the escape hatch: hand the job to the speech screen the phone already
 * ships, which always works, and take the text back.
 *
 * It costs a visible screen and a tap, so it is a fallback, not the default path.
 */
class VoiceCaptureActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        launch()
    }

    private fun launch() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-IN")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak to Vaani")
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
        }
        runCatching { startActivityForResult(intent, REQ_SPEECH) }
            .onFailure {
                Vlog.e("Capture", "no system speech screen: ${it.message}")
                finish()
            }
    }

    @Deprecated("Kept for the system speech result, which has no newer equivalent.")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != REQ_SPEECH) return
        if (resultCode == RESULT_OK) {
            val text = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
                ?.trim()
            if (!text.isNullOrBlank()) {
                Vlog.i("Capture", "heard: $text")
                VoiceService.runText(this, text)
            }
        }
        finish()
    }

    private companion object {
        const val REQ_SPEECH = 4101
    }
}
