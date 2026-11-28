package com.leitorfree.app

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.Locale

class MainActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    private lateinit var webView: WebView
    private var tts: TextToSpeech? = null
    private var ttsReady = false

    private val filePickerLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.data?.let { uri ->
                try {
                    val sb = StringBuilder()
                    contentResolver.openInputStream(uri)?.use { inputStream ->
                        BufferedReader(InputStreamReader(inputStream)).use { reader ->
                            var line: String?
                            while (reader.readLine().also { line = it } != null) {
                                sb.append(line).append("\n")
                            }
                        }
                    }
                    val safeText = JSONObject.quote(sb.toString())
                    runOnUiThread {
                        webView.evaluateJavascript("window.onNativeFileLoaded($safeText);", null)
                    }
                } catch (e: Exception) {
                    val err = JSONObject.quote("Erro ao ler arquivo: ${e.message}")
                    runOnUiThread {
                        webView.evaluateJavascript("window.onNativeError($err);", null)
                    }
                }
            }
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        tts = TextToSpeech(this, this)

        webView = WebView(this)
        setContentView(webView)

        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            allowFileAccess = true
        }
        webView.webViewClient = WebViewClient()
        webView.webChromeClient = WebChromeClient()
        webView.addJavascriptInterface(TTSBridge(), "AndroidTTS")
        webView.loadUrl("file:///android_asset/index.html")
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts?.language = Locale("pt", "BR")
            ttsReady = true

            tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    runOnUiThread {
                        webView.evaluateJavascript("window.onTTSStart('$utteranceId');", null)
                    }
                }

                override fun onDone(utteranceId: String?) {
                    runOnUiThread {
                        webView.evaluateJavascript("window.onTTSDone('$utteranceId');", null)
                    }
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    runOnUiThread {
                        webView.evaluateJavascript("window.onTTSError('$utteranceId');", null)
                    }
                }
            })

            runOnUiThread {
                webView.evaluateJavascript("window.onTTSReady && window.onTTSReady();", null)
            }
        }
    }

    inner class TTSBridge {
        @JavascriptInterface
        fun speak(text: String, utteranceId: String, rate: Float, pitch: Float, voiceName: String) {
            if (!ttsReady) return
            tts?.setSpeechRate(rate)
            tts?.setPitch(pitch)
            if (voiceName.isNotEmpty()) {
                tts?.voices?.firstOrNull { it.name == voiceName }?.let {
                    tts?.voice = it
                }
            }
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
        }

        @JavascriptInterface
        fun stop() {
            tts?.stop()
        }

        @JavascriptInterface
        fun getVoices(): String {
            val arr = JSONArray()
            if (!ttsReady) return arr.toString()
            val voices = tts?.voices?.sortedBy {
                val loc = it.locale.toLanguageTag()
                when {
                    loc.startsWith("pt-BR") -> 0
                    loc.startsWith("pt") -> 1
                    loc.startsWith("en") -> 2
                    loc.startsWith("es") -> 3
                    else -> 4
                }
            } ?: emptyList()

            for (v in voices) {
                val obj = JSONObject()
                obj.put("name", v.name)
                obj.put("locale", v.locale.toLanguageTag())
                obj.put("label", "${v.locale.displayLanguage} (${v.locale.country}) - ${v.name.takeLast(8)}")
                arr.put(obj)
            }
            return arr.toString()
        }

        @JavascriptInterface
        fun openFilePicker() {
            val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "text/*"
            }
            filePickerLauncher.launch(intent)
        }
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}
