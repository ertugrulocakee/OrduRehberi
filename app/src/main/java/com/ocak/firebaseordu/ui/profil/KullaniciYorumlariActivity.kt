package com.ocak.firebaseordu.ui.profil

import com.ocak.ordu.core.ui.metin
import com.ocak.ordu.core.ui.R as MR

import com.ocak.firebaseordu.databinding.ActivityKullaniciYorumlariBinding
import com.ocak.firebaseordu.domain.Hesaplamalar
import com.ocak.firebaseordu.ui.degerlendirme.DegerlendirmeAdapter
import com.ocak.firebaseordu.ui.degerlendirme.KullaniciYorumlariViewModel
import com.ocak.firebaseordu.ui.degerlendirme.YorumOlayi
import com.ocak.ordu.core.ui.TemelActivity
import com.ocak.ordu.core.ui.kisaMesaj
import com.ocak.ordu.core.ui.topla

import android.os.Bundle
import android.text.SpannableStringBuilder
import android.text.style.RelativeSizeSpan
import android.text.style.StyleSpan
import androidx.activity.viewModels
import androidx.core.text.inSpans
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import dagger.hilt.android.AndroidEntryPoint

/** Bir kullanicinin tum icerik turlerinde yazdigi degerlendirmeler ("Yorumlarim"). */
@AndroidEntryPoint
class KullaniciYorumlariActivity : TemelActivity() {

    private val vm: KullaniciYorumlariViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val b = ActivityKullaniciYorumlariBinding.inflate(layoutInflater)
        setContentView(b.root)
        val adapter = DegerlendirmeAdapter(vm, icerikAdiGoster = true)
        b.liste.layoutManager = LinearLayoutManager(this)
        b.liste.addItemDecoration(DividerItemDecoration(this, DividerItemDecoration.VERTICAL))
        b.liste.adapter = adapter
        topla(vm.durum) { d ->
            title = if (d.benimMi) metin(MR.string.yorumlarim) else metin(MR.string.degerlendirmeleri)
            adapter.submitList(d.liste)
            b.bosMesaj.isVisible = !d.yukleniyor && d.liste.isEmpty()
            b.ozetKutusu.isVisible = d.liste.isNotEmpty()
            b.sayi.text = kutu(d.liste.size.toString(), metin(MR.string.degerlendirme_2))
            b.ortalama.text = kutu("★ " + Hesaplamalar.puanMetni(d.ortalama), metin(MR.string.verdigi_ortalama))
            b.faydali.text = kutu(d.faydaliOy.toString(), metin(MR.string.faydali_oy))
        }
        topla(vm.olaylar) { if (it is YorumOlayi.Mesaj) kisaMesaj(it.metin) }
    }

    override fun onResume() {
        super.onResume()
        vm.yenile()
    }

    private fun kutu(deger: String, etiket: String) = SpannableStringBuilder()
        .inSpans(StyleSpan(android.graphics.Typeface.BOLD), RelativeSizeSpan(1.4f)) { append(deger) }
        .append("\n").append(etiket)

    companion object {
        const val UID = KullaniciYorumlariViewModel.EK_UID
    }
}
