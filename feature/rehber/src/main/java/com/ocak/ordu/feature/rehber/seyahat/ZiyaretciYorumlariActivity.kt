package com.ocak.ordu.feature.rehber.seyahat

import com.ocak.ordu.core.ui.metin
import com.ocak.ordu.core.ui.R as MR

import com.ocak.ordu.core.domain.model.ZiyaretciYorumTuru
import com.ocak.ordu.core.domain.model.ZiyaretciYorumu
import com.ocak.ordu.core.ui.TemelActivity
import com.ocak.ordu.core.ui.kisaMesaj
import com.ocak.ordu.core.ui.ortakOlay
import com.ocak.ordu.core.ui.topla
import com.ocak.ordu.feature.rehber.databinding.ActivityZiyaretciYorumlariBinding
import com.ocak.ordu.feature.rehber.databinding.ItemZiyaretciYorumuBinding

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.activity.viewModels
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import dagger.hilt.android.AndroidEntryPoint

/** Otel, restoran, gezi yeri ve istasyon yorumlarinin ortak listesi. */
@AndroidEntryPoint
class ZiyaretciYorumlariActivity : TemelActivity() {

    private val vm: ZiyaretciYorumlariViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val b = ActivityZiyaretciYorumlariBinding.inflate(layoutInflater)
        setContentView(b.root)
        title = when (vm.tur) {
            ZiyaretciYorumTuru.OTEL -> metin(MR.string.otel_yorumlari)
            ZiyaretciYorumTuru.RESTORAN -> metin(MR.string.restoran_yorumlari)
            ZiyaretciYorumTuru.MEKAN -> metin(MR.string.mekan_yorumlari)
            ZiyaretciYorumTuru.ISTASYON -> metin(MR.string.istasyon_yorumlari)
        }
        val adapter = Adapter(vm::sil)
        b.liste.layoutManager = LinearLayoutManager(this)
        b.liste.adapter = adapter
        topla(vm.durum) { d ->
            adapter.submitList(d.satirlar)
            b.bosMesaj.isVisible = d.bos
            d.hata?.let { kisaMesaj(it) }
        }
        topla(vm.olaylar) { ortakOlay(it) }
    }

    private class Adapter(private val sil: (ZiyaretciYorumu) -> Unit) :
        ListAdapter<ZiyaretciYorumSatiri, Adapter.Satir>(object : DiffUtil.ItemCallback<ZiyaretciYorumSatiri>() {
            override fun areItemsTheSame(a: ZiyaretciYorumSatiri, b: ZiyaretciYorumSatiri) = a.yorum.id == b.yorum.id
            override fun areContentsTheSame(a: ZiyaretciYorumSatiri, b: ZiyaretciYorumSatiri) = a == b
        }) {
        class Satir(val b: ItemZiyaretciYorumuBinding) : RecyclerView.ViewHolder(b.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
            Satir(ItemZiyaretciYorumuBinding.inflate(LayoutInflater.from(parent.context), parent, false))

        override fun onBindViewHolder(h: Satir, position: Int) {
            val s = getItem(position)
            h.b.kullanici.text = s.yorum.kullaniciAdi
            h.b.metin.text = s.yorum.metin
            h.b.puan.text = s.yorum.puan
            h.b.sil.isVisible = s.silinebilir
            h.b.sil.setOnClickListener { sil(s.yorum) }
        }
    }

    companion object {
        fun intent(context: Context, tur: ZiyaretciYorumTuru, belgeId: String): Intent =
            Intent(context, ZiyaretciYorumlariActivity::class.java)
                .putExtra(ZiyaretciYorumlariViewModel.EK_TUR, tur.name)
                .putExtra(ZiyaretciYorumlariViewModel.EK_ID, belgeId)
    }
}
