package com.ocak.adminapp.ui.hesap

import android.os.Bundle
import androidx.activity.viewModels
import com.ocak.adminapp.databinding.ActivityChangeNameDeleteAccountBinding
import com.ocak.adminapp.ui.ortak.TemelActivity
import com.ocak.adminapp.ui.ortak.topla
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
