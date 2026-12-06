package com.ocak.ordu.feature.hesap

import com.ocak.ordu.core.ui.metin
import com.ocak.ordu.core.ui.R as MR

import com.ocak.ordu.core.ui.TemelActivity
import com.ocak.ordu.core.ui.topla
import com.ocak.ordu.feature.hesap.databinding.ActivityChangePasswordBinding

import android.os.Bundle
import androidx.activity.viewModels
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class SifreDegistirmeActivity : TemelActivity() {

    private val vm: HesapViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val b = ActivityChangePasswordBinding.inflate(layoutInflater)
        setContentView(b.root)
        b.button2.setOnClickListener {
            onayla(metin(MR.string.sifre), metin(MR.string.sifreyi_degistirmek_istediginize)) {
                vm.sifreDegistir(b.editNewPasswordText.text.toString(), b.editNewPasswordTextTwo.text.toString())
            }
        }
        topla(vm.mesgul) { b.button2.isEnabled = !it }
        hesapOlaylariniIsle(vm)
    }
}
