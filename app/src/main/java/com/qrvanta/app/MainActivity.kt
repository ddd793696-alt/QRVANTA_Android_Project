package com.qrvanta.app

import android.annotation.SuppressLint
import android.app.Activity
import android.os.Bundle
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.JavascriptInterface
import android.content.ContentValues
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream

class MainActivity : Activity() {
    private lateinit var webView: WebView

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        webView = WebView(this)
        setContentView(webView)
        webView.settings.javaScriptEnabled = true
        webView.settings.domStorageEnabled = true
        webView.settings.allowFileAccess = true
        webView.webChromeClient = WebChromeClient()
        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView?, url: String?): Boolean {
                if (url != null && (url.startsWith("upi:") || url.startsWith("https://") || url.startsWith("http://"))) {
                    return try {
                        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                        true
                    } catch (_: Exception) {
                        Toast.makeText(this@MainActivity, "No compatible app found.", Toast.LENGTH_SHORT).show()
                        true
                    }
                }
                return false
            }
        }
        webView.addJavascriptInterface(AndroidBridge(), "AndroidBridge")
        webView.loadUrl("file:///android_asset/index.html")
    }

    private fun decodeImage(dataUrl: String): ByteArray? = try {
        val encoded = dataUrl.substringAfter("base64,", "")
        if (encoded.isBlank()) null else android.util.Base64.decode(encoded, android.util.Base64.DEFAULT)
    } catch (_: Exception) { null }

    private fun saveImage(dataUrl: String): Uri? {
        val bytes = decodeImage(dataUrl) ?: return null
        return try {
            if (Build.VERSION.SDK_INT >= 29) {
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, "QRVANTA-${System.currentTimeMillis()}.png")
                    put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                    put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/QRVANTA")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
                val uri = contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return null
                contentResolver.openOutputStream(uri)?.use { it.write(bytes) }
                values.clear(); values.put(MediaStore.Images.Media.IS_PENDING, 0)
                contentResolver.update(uri, values, null, null)
                uri
            } else {
                val dir = getExternalFilesDir(Environment.DIRECTORY_PICTURES) ?: filesDir
                val file = File(dir, "QRVANTA-${System.currentTimeMillis()}.png")
                FileOutputStream(file).use { it.write(bytes) }
                FileProvider.getUriForFile(this, "$packageName.fileprovider", file)
            }
        } catch (_: Exception) { null }
    }

    inner class AndroidBridge {
        @JavascriptInterface
        fun saveQrImage(dataUrl: String): Boolean {
            val uri = saveImage(dataUrl)
            runOnUiThread {
                Toast.makeText(this@MainActivity, if (uri != null) "QR image saved to Pictures/QRVANTA" else "Could not save QR image. Please try again.", Toast.LENGTH_LONG).show()
            }
            return uri != null
        }

        @JavascriptInterface
        fun shareQrImage(dataUrl: String) {
            val uri = saveImage(dataUrl)
            runOnUiThread {
                if (uri == null) {
                    Toast.makeText(this@MainActivity, "Could not prepare QR image for sharing.", Toast.LENGTH_SHORT).show()
                    return@runOnUiThread
                }
                val send = Intent(Intent.ACTION_SEND).apply {
                    type = "image/png"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                startActivity(Intent.createChooser(send, "Share QR image"))
            }
        }

        @JavascriptInterface
        fun shareText(text: String) {
            runOnUiThread {
                val send = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, text)
                }
                startActivity(Intent.createChooser(send, "Share UPI payment link"))
            }
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (webView.canGoBack()) webView.goBack() else super.onBackPressed()
    }
}
