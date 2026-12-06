package com.ocak.firebaseordu.ui.gonderi

import com.ocak.firebaseordu.R
import com.ocak.firebaseordu.domain.Hesaplamalar
import com.ocak.firebaseordu.domain.model.GonderiYorumu
import com.ocak.firebaseordu.ui.ortak.Gezinme
import com.ocak.firebaseordu.ui.ortak.TemelActivity
import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.activity.viewModels
import com.ocak.firebaseordu.ui.ortak.kisaMesaj
import com.ocak.firebaseordu.ui.ortak.topla
import dagger.hilt.android.AndroidEntryPoint
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.ocak.firebaseordu.databinding.ActivityGonderiYorumlariBinding
import com.ocak.firebaseordu.databinding.ItemGonderiYorumuBinding
import com.squareup.picasso.Picasso

/** Bir deneyim paylasimina yazilan yorumlar; anlik guncellenir. */
@AndroidEntryPoint
class GonderiYorumlariActivity : TemelActivity() {

    private lateinit var binding: ActivityGonderiYorumlariBinding
    private val vm: GonderiYorumlariViewModel by viewModels()
    private val adapter = YorumAdapter({ vm.benimUid }) { yorum -> silmeyiSor(yorum) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityGonderiYorumlariBinding.inflate(layoutInflater)
        setContentView(binding.root)
        supportActionBar?.title = "Yorumlar"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        if (intent.getStringExtra(GONDERI_ID).isNullOrBlank()) { finish(); return }

        binding.liste.layoutManager = LinearLayoutManager(this).apply { stackFromEnd = true }
        binding.liste.adapter = adapter
        binding.gonder.setOnClickListener { vm.gonder(binding.yorumKutusu.text.toString()) }

        topla(vm.durum) { d ->
            val yorumlar = d.yorumlar
            adapter.submitList(yorumlar) {
                if (yorumlar.isNotEmpty()) binding.liste.scrollToPosition(yorumlar.size - 1)
            }
            binding.bosMesaj.isVisible = d.bos
        }
        topla(vm.gonderimSuruyor) { binding.gonder.isEnabled = !it }
        topla(vm.olaylar) { o ->
            when (o) {
                is GonderiYorumOlayi.Mesaj -> kisaMesaj(o.metin)
                GonderiYorumOlayi.Gonderildi -> binding.yorumKutusu.text.clear()
            }
        }
    }


    private fun silmeyiSor(yorum: GonderiYorumu) {
        if (yorum.uid != vm.benimUid) return
        AlertDialog.Builder(this)
            .setMessage("Yorumunuz silinsin mi?")
            .setPositiveButton("Sil") { _, _ -> vm.sil(yorum) }
            .setNegativeButton("Vazgeç", null)
            .show()
    }

    override fun onSupportNavigateUp(): Boolean {
        finish(); return true
    }


    private class YorumAdapter(private val benimUid: () -> String?, private val uzunBasma: (GonderiYorumu) -> Unit) :
        ListAdapter<GonderiYorumu, YorumAdapter.T>(object : DiffUtil.ItemCallback<GonderiYorumu>() {
            override fun areItemsTheSame(a: GonderiYorumu, b: GonderiYorumu) = a.id == b.id
            override fun areContentsTheSame(a: GonderiYorumu, b: GonderiYorumu) = a == b
        }) {
        class T(val b: ItemGonderiYorumuBinding) : RecyclerView.ViewHolder(b.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
            T(ItemGonderiYorumuBinding.inflate(LayoutInflater.from(parent.context), parent, false))

        override fun onBindViewHolder(holder: T, position: Int) {
            val y = getItem(position)
            holder.b.baslik.text = y.kullaniciAdi
            holder.b.metin.text = y.metin
            holder.b.zaman.text = Hesaplamalar.zamanOnce(System.currentTimeMillis(), y.tarihMs) +
                    if (y.uid == benimUid()) " · silmek için basılı tut" else ""
            if (y.kullaniciResmi.startsWith("http")) {
                Picasso.get().load(y.kullaniciResmi).placeholder(R.drawable.ic_nav_profil).into(holder.b.avatar)
            } else holder.b.avatar.setImageResource(R.drawable.ic_nav_profil)
            holder.b.avatar.setOnClickListener { Gezinme.profiliAc(it.context, y.uid) }
            holder.b.root.setOnLongClickListener { uzunBasma(y); true }
        }
    }

    companion object {
        const val GONDERI_ID = "gonderiId"
    }
}
