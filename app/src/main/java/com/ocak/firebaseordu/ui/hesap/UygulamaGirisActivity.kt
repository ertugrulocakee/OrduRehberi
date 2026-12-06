package com.ocak.firebaseordu.ui.hesap

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.ocak.firebaseordu.databinding.ActivityMainBinding
import com.ocak.firebaseordu.ui.anasayfa.AnaSayfaActivity
import com.ocak.firebaseordu.ui.ortak.topla
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class UygulamaGirisActivity : AppCompatActivity() {

    private val vm: HesapViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (vm.dogrulanmisOturumVar) {
            startActivity(Intent(this, AnaSayfaActivity::class.java))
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
