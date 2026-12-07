package com.hisab.assistant.voice

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import java.util.*

data class ParsedVoiceResult(
    val isComplete: Boolean,
    val missingQuestion: String = "",
    val shopOrPerson: String = "",
    val totalAmount: Double = 0.0,
    val paidAmount: Double = 0.0,
    val dueAmount: Double = 0.0,
    val type: String = "SHOP_DUE"
)

class SmartVoiceAssistant(
    private val context: Context,
    private val onStateChange: (isListening: Boolean, userText: String, botReply: String) -> Unit,
    private val onTransactionParsed: (ParsedVoiceResult) -> Unit
) {
    private var speechRecognizer: SpeechRecognizer? = null
    private var tts: TextToSpeech? = null
    private var isSessionActive = false

    init {
        tts = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale("bn", "BD")
            }
        }
    }

    fun startVoiceSession(knownShops: List<String>, knownCategories: List<String>) {
        isSessionActive = true
        listenNext(knownShops, knownCategories)
    }

    fun stopVoiceSession() {
        isSessionActive = false
        speechRecognizer?.stopListening()
        speechRecognizer?.destroy()
        tts?.stop()
    }

    private fun listenNext(knownShops: List<String>, knownCategories: List<String>) {
        if (!isSessionActive) return

        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context)
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "bn-BD")
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        }

        speechRecognizer?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                onStateChange(true, "", "আমি শুনছি, বলুন...")
            }

            override fun onPartialResults(partialResults: Bundle?) {
                val text = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull() ?: ""
                if (text.isNotEmpty()) onStateChange(true, text, "")
            }

            override fun onResults(results: Bundle?) {
                val spokenText = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull() ?: ""
                processSpokenText(spokenText, knownShops, knownCategories)
            }

            override fun onError(error: Int) {
                if (isSessionActive) {
                    speakAndContinue("দুঃখিত, বুঝতে পারিনি। আবার বলবেন কি?", knownShops, knownCategories)
                }
            }

            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })

        speechRecognizer?.startListening(intent)
    }

    private fun processSpokenText(text: String, knownShops: List<String>, knownCategories: List<String>) {
        // বাংলা সংখ্যাকে ইংরেজি সংখ্যায় রূপান্তর
        val normalized = convertBanglaDigits(text)
        val numbers = Regex("\\d+(\\.\\d+)?").findAll(normalized).map { it.value.toDouble() }.toList()

        // সেভ করা দোকান বা ব্যক্তির নাম খোঁজা
        val matchedShop = knownShops.firstOrNull { normalized.contains(it, ignoreCase = true) }

        if (matchedShop == null) {
            speakAndContinue("কোন দোকান বা ব্যক্তির কথা বলছেন? নামটি স্পষ্ট করে বলুন।", knownShops, knownCategories)
            return
        }

        if (numbers.isEmpty()) {
            speakAndContinue("$matchedShop-এ কত টাকা খরচ বা লেনদেন হয়েছে?", knownShops, knownCategories)
            return
        }

        val totalCost = numbers[0]
        val paid = if (numbers.size > 1 && (normalized.contains("জমা") || normalized.contains("দিয়েছি") || normalized.contains("দিলাম"))) {
            numbers[1]
        } else if (normalized.contains("বাকি")) {
            0.0
        } else {
            totalCost
        }

        val due = (totalCost - paid).coerceAtLeast(0.0)

        val result = ParsedVoiceResult(
            isComplete = true,
            shopOrPerson = matchedShop,
            totalAmount = totalCost,
            paidAmount = paid,
            dueAmount = due
        )

        onTransactionParsed(result)

        val reply = "$matchedShop-এ মোট ${totalCost.toInt()} টাকা খরচ, ${paid.toInt()} টাকা জমা এবং ${due.toInt()} টাকা বাকি হিসেবে সংরক্ষণ করা হয়েছে। আর কিছু যোগ করবেন?"
        speakAndContinue(reply, knownShops, knownCategories)
    }

    private fun speakAndContinue(reply: String, knownShops: List<String>, knownCategories: List<String>) {
        onStateChange(false, "", reply)
        tts?.speak(reply, TextToSpeech.QUEUE_FLUSH, null, "TTS_ID")
        // কথা বলা শেষ হলে আবার শুনতে শুরু করবে
        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
            if (isSessionActive) listenNext(knownShops, knownCategories)
        }, 4500)
    }

    private fun convertBanglaDigits(input: String): String {
        val bn = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')
        val en = charArrayOf('0', '1', '2', '3', '4', '5', '6', '7', '8', '9')
        var result = input
        for (i in bn.indices) {
            result = result.replace(bn[i], en[i])
        }
        return result
    }
}
