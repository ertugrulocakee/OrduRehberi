package com.ocak.adminapp.ui.hesap

import com.ocak.adminapp.R
import com.ocak.ordu.feature.hesap.UygulamaGirisActivity

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Acilis gorseli; kisa sure sonra giris ekranina gecer (giris yapilmissa oradan ana ekrana). */
class AcilisActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_acilis)
        supportActionBar?.hide()
        lifecycleScope.launch {
            delay(SURE_MS)
            startActivity(Intent(this@AcilisActivity, UygulamaGirisActivity::class.java))
            finish()
        }
    }

    private companion object { const val SURE_MS = 1500L }
}
