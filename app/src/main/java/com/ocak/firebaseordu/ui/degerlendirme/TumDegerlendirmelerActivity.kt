package com.ocak.firebaseordu.ui.degerlendirme

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import com.ocak.firebaseordu.R
import com.ocak.firebaseordu.databinding.ActivityTumDegerlendirmelerBinding
import com.ocak.firebaseordu.domain.Hesaplamalar
import com.ocak.firebaseordu.ui.ortak.TemelActivity
import com.ocak.firebaseordu.ui.ortak.kisaMesaj
import com.ocak.firebaseordu.ui.ortak.topla
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class TumDegerlendirmelerActivity : TemelActivity() {

    private val vm: TumDegerlendirmelerViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val b = ActivityTumDegerlendirmelerBinding.inflate(layoutInflater)
        setContentView(b.root)
        vm.baslik.takeIf { it.isNotBlank() }?.let { title = "Yorumlar · $it" }
        val adapter = DegerlendirmeAdapter(vm)
        b.siralama.setOnCheckedStateChangeListener { _, secili -> vm.siralamaSec(secili.firstOrNull() == R.id.siralaFaydali) }
        b.liste.layoutManager = LinearLayoutManager(this)
        b.liste.addItemDecoration(DividerItemDecoration(this, DividerItemDecoration.VERTICAL))
        b.liste.adapter = adapter

        topla(vm.durum) { d ->
            adapter.submitList(d.liste)
            b.bosMesaj.text = d.hata ?: "Henüz değerlendirme yok"
            b.bosMesaj.isVisible = !d.yukleniyor && d.liste.isEmpty()
            b.ozet.text = if (d.ozet.adet == 0) "" else
                "★ ${Hesaplamalar.puanMetni(d.ozet.ortalama)} · ${d.ozet.adet} değerlendirme · ${d.fotoSayisi} fotoğraf"
        }
        topla(vm.olaylar) { if (it is YorumOlayi.Mesaj) kisaMesaj(it.metin) }
    }

    companion object {
        fun intent(c: Context, koleksiyon: String, belgeId: String, baslik: String): Intent =
            Intent(c, TumDegerlendirmelerActivity::class.java)
                .putExtra(TumDegerlendirmelerViewModel.EK_KOLEKSIYON, koleksiyon)
                .putExtra(TumDegerlendirmelerViewModel.EK_ID, belgeId)
                .putExtra(TumDegerlendirmelerViewModel.EK_BASLIK, baslik)
    }
}
