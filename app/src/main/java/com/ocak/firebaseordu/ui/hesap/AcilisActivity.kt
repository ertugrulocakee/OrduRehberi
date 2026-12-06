package com.ocak.firebaseordu.ui.hesap

import com.ocak.firebaseordu.R
import com.ocak.ordu.feature.hesap.UygulamaGirisActivity

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.os.Handler
import android.os.Looper

class AcilisActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_acilis)
        supportActionBar?.hide()

        Handler(Looper.getMainLooper()).postDelayed({
            val intent = Intent(this,UygulamaGirisActivity::class.java)
            startActivity(intent)
            finish()
        },3000)



    }
}