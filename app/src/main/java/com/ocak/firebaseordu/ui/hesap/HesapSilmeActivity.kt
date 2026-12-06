package com.ocak.firebaseordu.ui.hesap

import android.os.Bundle
import androidx.activity.viewModels
import com.ocak.firebaseordu.databinding.ActivityChangeNameDeleteAccountBinding
import com.ocak.firebaseordu.ui.ortak.TemelActivity
import com.ocak.firebaseordu.ui.ortak.topla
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
