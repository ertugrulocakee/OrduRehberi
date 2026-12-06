package com.ocak.ordu.feature.hesap

import com.ocak.ordu.core.ui.TemelActivity
import com.ocak.ordu.core.ui.gorselYukle
import com.ocak.ordu.core.ui.topla
import com.ocak.ordu.feature.hesap.databinding.ActivityChangePictureBinding

import android.os.Bundle
import androidx.activity.viewModels
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class KullaniciBilgileriActivity : TemelActivity() {

    private val vm: HesapViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val b = ActivityChangePictureBinding.inflate(layoutInflater)
        setContentView(b.root)
        topla(vm.kullanici) { k ->
            if (k == null) return@topla
            if (k.ad.isNotBlank()) b.kullaniciadigoster.text = k.ad
            if (k.eposta.isNotBlank()) b.kullaniciemailgoster.text = k.eposta
            if (k.resim.isNotBlank()) {
                b.profilresmigoster.setPadding(0, 0, 0, 0)
                b.profilresmigoster.imageTintList = null
                b.profilresmigoster.gorselYukle(k.resim)
            }
        }
    }
}
