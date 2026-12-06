package com.ocak.ordu.feature.hesap

import com.ocak.ordu.core.ui.TemelActivity
import com.ocak.ordu.core.ui.topla
import com.ocak.ordu.feature.hesap.databinding.ActivityChangeNameDeleteAccountBinding

import android.os.Bundle
import androidx.activity.viewModels
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class HesapSilmeActivity : TemelActivity() {

    private val vm: HesapViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val b = ActivityChangeNameDeleteAccountBinding.inflate(layoutInflater)
        setContentView(b.root)
        b.imageButton18.setOnClickListener {
            onayla("Sil", "Hesabınızı silmek istediğinize emin misiniz?") { vm.hesabiSil() }
        }
        topla(vm.mesgul) { b.imageButton18.isEnabled = !it }
        hesapOlaylariniIsle(vm)
    }
}
