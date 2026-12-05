package com.ocak.firebaseordu.ui.profil

import com.ocak.firebaseordu.data.repository.DegerlendirmeDepo
import com.ocak.firebaseordu.data.repository.SosyalDepo
import com.ocak.firebaseordu.domain.Degerlendirmeler
import com.ocak.firebaseordu.domain.Hesaplamalar
import com.ocak.firebaseordu.ui.degerlendirme.DegerlendirmeAdapter
import com.ocak.firebaseordu.ui.ortak.TemelActivity
import android.os.Bundle
import android.text.SpannableStringBuilder
import android.text.style.RelativeSizeSpan
import android.text.style.StyleSpan
import androidx.core.text.inSpans
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import com.ocak.firebaseordu.databinding.ActivityKullaniciYorumlariBinding
import kotlinx.coroutines.launch

/** Bir kullanicinin tum icerik turlerinde yazdigi degerlendirmeler ("Yorumlarim"). */
class KullaniciYorumlariActivity : TemelActivity() {

    private lateinit var b: ActivityKullaniciYorumlariBinding
    private lateinit var adapter: DegerlendirmeAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityKullaniciYorumlariBinding.inflate(layoutInflater)
        setContentView(b.root)
        val uid = intent.getStringExtra(UID).orEmpty()
        title = if (uid == SosyalDepo.aktifUid) "Yorumlarım" else "Değerlendirmeleri"
        adapter = DegerlendirmeAdapter(this, icerikAdiGoster = true)
        b.liste.layoutManager = LinearLayoutManager(this)
        b.liste.addItemDecoration(DividerItemDecoration(this, DividerItemDecoration.VERTICAL))
        b.liste.adapter = adapter
    }

    override fun onResume() {
        super.onResume()
        val uid = intent.getStringExtra(UID).orEmpty()
        lifecycleScope.launch {
            val liste = runCatching { DegerlendirmeDepo.kullanicininkiler(uid) }.getOrDefault(emptyList())
            adapter.submitList(liste)
            b.bosMesaj.isVisible = liste.isEmpty()
            b.ozetKutusu.isVisible = liste.isNotEmpty()
            b.sayi.text = kutu(liste.size.toString(), "değerlendirme")
            b.ortalama.text = kutu("★ " + Hesaplamalar.puanMetni(Degerlendirmeler.ozetle(liste).ortalama), "verdiği ortalama")
            b.faydali.text = kutu(liste.sumOf { it.faydaliSayisi }.toString(), "faydalı oy")
        }
    }

    private fun kutu(deger: String, etiket: String) = SpannableStringBuilder()
        .inSpans(StyleSpan(android.graphics.Typeface.BOLD), RelativeSizeSpan(1.4f)) { append(deger) }
        .append("\n").append(etiket)

    companion object {
        const val UID = "uid"
    }
}
