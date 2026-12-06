package com.ocak.ordu.core.ui

import com.ocak.ordu.core.ui.databinding.ActivityWebBinding

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.webkit.WebSettings
import android.webkit.WebViewClient

class WebActivity : TemelActivity() {

    private lateinit var binding: ActivityWebBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityWebBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val web=intent.getStringExtra("web").toString()
        binding.webView.webViewClient= WebViewClient()
        binding.webView.loadUrl(web)
        val webSettings : WebSettings = binding.webView.settings
        webSettings.javaScriptEnabled=true

    }

    override fun onBackPressed() {
        if (binding.webView.canGoBack()){
            binding.webView.goBack()
        }else{
            super.onBackPressed()
        }


    }
}