package com.ocak.ordu.feature.hesap

import com.ocak.ordu.core.ui.topla
import com.ocak.ordu.core.ui.yonlendirici
import com.ocak.ordu.feature.hesap.databinding.ActivityMainBinding

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class UygulamaGirisActivity : AppCompatActivity() {

    private val vm: HesapViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (vm.dogrulanmisOturumVar) {
            startActivity(yonlendirici.anaSayfa(this))
            finish()
            return
        }
        val b = ActivityMainBinding.inflate(layoutInflater)
        setContentView(b.root)
        b.buttonGiris.setOnClickListener { vm.girisYap(b.eMailText.text.toString(), b.sifreText.text.toString()) }
        b.button4.setOnClickListener { vm.sifremiUnuttum(b.eMailText.text.toString()) }
        b.buttonKayit.setOnClickListener { startActivity(Intent(this, KullaniciKaydiActivity::class.java)) }
        topla(vm.mesgul) { m -> b.buttonGiris.isEnabled = !m; b.button4.isEnabled = !m }
        hesapOlaylariniIsle(vm)
    }
}
