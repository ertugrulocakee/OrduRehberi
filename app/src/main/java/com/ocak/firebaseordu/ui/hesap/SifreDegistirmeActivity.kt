package com.ocak.firebaseordu.ui.hesap

import android.os.Bundle
import androidx.activity.viewModels
import com.ocak.firebaseordu.databinding.ActivityChangePasswordBinding
import com.ocak.firebaseordu.ui.ortak.TemelActivity
import com.ocak.firebaseordu.ui.ortak.topla
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class SifreDegistirmeActivity : TemelActivity() {

    private val vm: HesapViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val b = ActivityChangePasswordBinding.inflate(layoutInflater)
        setContentView(b.root)
        b.button2.setOnClickListener {
            onayla("Şifre", "Şifreyi değiştirmek istediğinize emin misiniz?") {
                vm.sifreDegistir(b.editNewPasswordText.text.toString(), b.editNewPasswordTextTwo.text.toString())
            }
        }
        topla(vm.mesgul) { b.button2.isEnabled = !it }
        hesapOlaylariniIsle(vm)
    }
}
