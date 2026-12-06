package com.ocak.firebaseordu.ui.gonderi

import com.ocak.ordu.core.ui.metin
import com.ocak.ordu.core.ui.R as MR

import com.ocak.firebaseordu.databinding.ActivityGonderiDetayBinding
import com.ocak.firebaseordu.domain.model.AkisGonderisi
import com.ocak.firebaseordu.ui.akis.AkisAdapter
import com.ocak.firebaseordu.ui.ortak.Gezinme
import com.ocak.ordu.core.ui.TemelActivity
import com.ocak.ordu.core.ui.ortakOlay
import com.ocak.ordu.core.ui.topla

import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.core.view.isVisible
import androidx.activity.viewModels
import dagger.hilt.android.AndroidEntryPoint
import androidx.recyclerview.widget.LinearLayoutManager

/** Izgaradan (Kesfet, profil) acilan tek gonderi: akistaki kartin aynisi, canli. */
@AndroidEntryPoint
class GonderiDetayActivity : TemelActivity(), AkisAdapter.Olaylar {

    private lateinit var b: ActivityGonderiDetayBinding
    private val adapter = AkisAdapter(this)
    private val vm: GonderiDetayViewModel by viewModels()
    override val benimUid: String? get() = vm.benimUid

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityGonderiDetayBinding.inflate(layoutInflater)
        setContentView(b.root)
        b.liste.layoutManager = LinearLayoutManager(this)
        b.liste.adapter = adapter
        topla(vm.durum) { d ->
            adapter.submitList(listOfNotNull(d.gonderi))
            b.bosMesaj.isVisible = !d.yukleniyor && d.gonderi == null
            d.gonderi?.let { title = it.kullaniciAdi.ifBlank { metin(MR.string.deneyim_2) } }
        }
        topla(vm.olaylar) { ortakOlay(it) }
    }

    override fun begen(gonderi: AkisGonderisi, begen: Boolean) = vm.begen(gonderi, begen)

    override fun yorumlar(gonderi: AkisGonderisi) = Gezinme.yorumlariAc(this, gonderi.id)
    override fun paylas(gonderi: AkisGonderisi) = Gezinme.paylas(this, gonderi)
    override fun profil(uid: String) = Gezinme.profiliAc(this, uid)

    override fun sil(gonderi: AkisGonderisi) {
        AlertDialog.Builder(this)
            .setTitle(metin(MR.string.deneyimi_sil))
            .setMessage(metin(MR.string.bu_paylasim_kalici_olarak_silinecek))
            .setPositiveButton(metin(MR.string.sil_2)) { _, _ -> vm.gonderiSil(gonderi) }
            .setNegativeButton(metin(MR.string.vazgec), null)
            .show()
    }



    companion object {
        const val GONDERI_ID = "gonderiId"
    }
}
