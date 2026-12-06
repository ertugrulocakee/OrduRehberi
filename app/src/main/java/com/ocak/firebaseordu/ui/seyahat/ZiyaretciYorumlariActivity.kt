package com.ocak.firebaseordu.ui.seyahat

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
import com.ocak.firebaseordu.databinding.ActivityZiyaretciYorumlariBinding
import com.ocak.firebaseordu.databinding.ItemZiyaretciYorumuBinding
import com.ocak.firebaseordu.domain.model.ZiyaretciYorumTuru
import com.ocak.firebaseordu.domain.model.ZiyaretciYorumu
import com.ocak.firebaseordu.ui.ortak.TemelActivity
import com.ocak.firebaseordu.ui.ortak.kisaMesaj
import com.ocak.firebaseordu.ui.ortak.ortakOlay
import com.ocak.firebaseordu.ui.ortak.topla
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
            ZiyaretciYorumTuru.OTEL -> "Otel Yorumları"
            ZiyaretciYorumTuru.RESTORAN -> "Restoran Yorumları"
            ZiyaretciYorumTuru.MEKAN -> "Mekan Yorumları"
            ZiyaretciYorumTuru.ISTASYON -> "İstasyon Yorumları"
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
