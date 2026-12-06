package com.ocak.firebaseordu.ui.hesap

import android.os.Bundle
import androidx.activity.viewModels
import com.ocak.firebaseordu.databinding.ActivityNewEmailBinding
import com.ocak.firebaseordu.ui.ortak.TemelActivity
import com.ocak.firebaseordu.ui.ortak.topla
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
