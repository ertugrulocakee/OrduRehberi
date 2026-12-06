package com.ocak.ordu.feature.hesap

import com.ocak.ordu.core.ui.TemelActivity
import com.ocak.ordu.core.ui.topla
import com.ocak.ordu.feature.hesap.databinding.ActivityNewEmailBinding

import android.os.Bundle
import androidx.activity.viewModels
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class EmailDegisimiActivity : TemelActivity() {

    private val vm: HesapViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val b = ActivityNewEmailBinding.inflate(layoutInflater)
        setContentView(b.root)
        b.button.setOnClickListener {
            onayla("E-mail", "E-mail adresinizi güncellemek istediğinize emin misiniz?") {
                vm.epostaDegistir(b.editNewEmailText.text.toString())
            }
        }
        topla(vm.mesgul) { b.button.isEnabled = !it }
        hesapOlaylariniIsle(vm)
    }
}
