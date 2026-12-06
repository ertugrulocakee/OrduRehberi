package com.ocak.ordu.feature.hesap

import com.ocak.ordu.core.ui.metin
import com.ocak.ordu.core.ui.R as MR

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
            onayla(metin(MR.string.sil_2), metin(MR.string.hesabinizi_silmek_istediginize_emin)) { vm.hesabiSil() }
        }
        topla(vm.mesgul) { b.imageButton18.isEnabled = !it }
        hesapOlaylariniIsle(vm)
    }
}
