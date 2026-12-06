package com.ocak.adminapp.ui.hesap

import com.ocak.adminapp.databinding.ActivityUserSettingsBinding
import com.ocak.ordu.core.ui.TemelActivity
import com.ocak.ordu.feature.hesap.EmailDegisimiActivity
import com.ocak.ordu.feature.hesap.HesapSilmeActivity
import com.ocak.ordu.feature.hesap.KullaniciBilgileriActivity
import com.ocak.ordu.feature.hesap.SifreDegistirmeActivity

import android.content.Intent
import android.os.Bundle

/** Hesap ayarlari menusu: profil, e-posta, sifre ve hesabi silme. */
class UygulamaAyarlariActivity : TemelActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val b = ActivityUserSettingsBinding.inflate(layoutInflater)
        setContentView(b.root)
        mapOf(
            b.imageButton9 to KullaniciBilgileriActivity::class.java,
            b.imageButton11 to EmailDegisimiActivity::class.java,
            b.imageButton12 to SifreDegistirmeActivity::class.java,
            b.imageButton15 to HesapSilmeActivity::class.java,
        ).forEach { (dugme, ekran) -> dugme.setOnClickListener { startActivity(Intent(this, ekran)) } }
    }
}
