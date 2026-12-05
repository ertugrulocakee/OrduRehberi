package com.ocak.firebaseordu.ui.ortak

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

/**
 * Alt ekranlarin ortak tabani: ust cubukta geri oku gosterir; oka basmak
 * telefonun geri tusuyla ayni isi yapar (acik formlar, geri dinleyicileri korunur).
 */
open class TemelActivity : AppCompatActivity() {

    override fun onPostCreate(savedInstanceState: Bundle?) {
        super.onPostCreate(savedInstanceState)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}
