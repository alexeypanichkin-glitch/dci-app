package com.example.dcimanager

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.net.http.SslError
import android.os.Bundle
import android.view.Gravity
import android.webkit.SslErrorHandler
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageButton
import android.widget.LinearLayout
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView
    private val prefsName = "dci_prefs"
    private val keyUrl = "server_url"
    private val defaultUrl = "https://10.9.1.62" // <-- АДРЕС ПО УМОЛЧАНИЮ

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val rootLayout = FrameLayout(this)

        webView = WebView(this)
        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            databaseEnabled = true
            useWideViewPort = true
            loadWithOverviewMode = true
        }

        webView.webViewClient = object : WebViewClient() {
            @SuppressLint("WebViewClientOnReceivedSslError")
            override fun onReceivedSslError(view: WebView?, handler: SslErrorHandler?, error: SslError?) {
                handler?.proceed()
            }
        }

        // Полупрозрачная кнопка настроек в правом нижнем углу
        val settingsBtn = ImageButton(this).apply {
            setImageResource(android.R.drawable.ic_menu_preferences)
            setBackgroundColor(Color.parseColor("#66000000"))
            alpha = 0.45f
            setPadding(24, 24, 24, 24)
            setOnClickListener {
                showUrlDialog(isFirstRun = false)
            }
        }

        val btnParams = FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.WRAP_CONTENT,
            FrameLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            gravity = Gravity.BOTTOM or Gravity.END
            setMargins(0, 0, 32, 32)
        }

        rootLayout.addView(webView)
        rootLayout.addView(settingsBtn, btnParams)
        setContentView(rootLayout)

        // Проверяем, сохранён ли уже адрес
        val prefs = getSharedPreferences(prefsName, Context.MODE_PRIVATE)
        val savedUrl = prefs.getString(keyUrl, null)

        if (savedUrl.isNullOrBlank()) {
            showUrlDialog(isFirstRun = true)
        } else {
            webView.loadUrl(savedUrl)
        }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (webView.canGoBack()) {
                    webView.goBack()
                } else {
                    finish()
                }
            }
        })
    }

    private fun showUrlDialog(isFirstRun: Boolean) {
        val prefs = getSharedPreferences(prefsName, Context.MODE_PRIVATE)
        val currentUrl = prefs.getString(keyUrl, defaultUrl) ?: defaultUrl

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 24, 48, 12)
        }

        val input = EditText(this).apply {
            setText(currentUrl)
            hint = "https://ip-или-домен"
            setSingleLine(true)
            setSelection(text.length)
        }
        container.addView(input)

        val builder = AlertDialog.Builder(this)
            .setTitle("Адрес DCImanager 6")
            .setView(container)
            .setPositiveButton("Открыть") { _, _ ->
                var newUrl = input.text.toString().trim()
                if (newUrl.isNotEmpty()) {
                    if (!newUrl.startsWith("http://") && !newUrl.startsWith("https://")) {
                        newUrl = "https://$newUrl"
                    }
                    prefs.edit().putString(keyUrl, newUrl).apply()
                    webView.loadUrl(newUrl)
                }
            }

        if (!isFirstRun) {
            builder.setNegativeButton("Отмена", null)
        } else {
            builder.setCancelable(false)
        }

        builder.show()
    }
}
