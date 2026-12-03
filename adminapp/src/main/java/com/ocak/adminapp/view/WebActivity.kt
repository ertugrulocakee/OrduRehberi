package com.ocak.adminapp.view

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.webkit.WebSettings
import android.webkit.WebViewClient
import com.ocak.adminapp.R
import com.ocak.adminapp.databinding.ActivityWebBinding

class WebActivity : AppCompatActivity() {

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