package com.ocak.firebaseordu.ui.kesfet

import android.os.Bundle
import androidx.activity.viewModels
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.recyclerview.widget.GridLayoutManager
import com.google.android.material.chip.Chip
import com.ocak.firebaseordu.R
import com.ocak.firebaseordu.databinding.ActivityKesfetIzgarasiBinding
import com.ocak.firebaseordu.ui.ortak.GonderiIzgaraAdapter
import com.ocak.firebaseordu.ui.ortak.TemelActivity
import com.ocak.firebaseordu.ui.ortak.topla
import dagger.hilt.android.AndroidEntryPoint

/**
 * Instagram'daki Kesfet gibi: fotografli tum deneyimler 3'lu izgarada, populerlige gore.
 * Ustte arama (#etiket, mekan, kullanici) ve gundemdeki etiketler.
 */
@AndroidEntryPoint
class KesfetIzgarasiActivity : TemelActivity() {

    private val vm: KesfetIzgarasiViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val b = ActivityKesfetIzgarasiBinding.inflate(layoutInflater)
        setContentView(b.root)
        val adapter = GonderiIzgaraAdapter()
        b.izgara.layoutManager = GridLayoutManager(this, 3)
        b.izgara.adapter = adapter
        if (savedInstanceState == null) b.arama.setText(vm.durum.value.sorgu)
        b.arama.doAfterTextChanged { vm.ara(it?.toString().orEmpty()) }

        var gundemCizildi = false
        topla(vm.durum) { d ->
            b.yukleniyor.isVisible = d.yukleniyor
            if (!gundemCizildi && !d.yukleniyor) {
                gundemCizildi = true
                d.gundem.forEach { (etiket, adet) ->
                    b.gundem.addView(Chip(this).apply {
                        text = "#$etiket · $adet"
                        setChipIconResource(R.drawable.ic_k_etiket)
                        isChipIconVisible = false
                        setOnClickListener { b.arama.setText("#$etiket"); b.arama.setSelection(b.arama.length()) }
                    })
                }
                b.gundem.isVisible = b.gundem.childCount > 0
            }
            adapter.submitList(d.gorunen)
            b.sonucBasligi.text = d.baslik
            b.bosMesaj.isVisible = d.bosMesaji != null
            b.bosMesaj.text = d.bosMesaji
        }
    }

    companion object {
        const val SORGU = "sorgu"
    }
}
