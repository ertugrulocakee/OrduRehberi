package com.ocak.adminapp.ui.yarisma

import com.ocak.adminapp.databinding.ActivitySinavOlusturBinding
import com.ocak.adminapp.databinding.ItemSoruOlusturBinding
import com.ocak.ordu.core.data.repository.YarismaRepository
import com.ocak.ordu.core.domain.model.Sinav
import com.ocak.ordu.core.domain.model.Soru
import com.ocak.ordu.core.ui.EkranOlayi
import com.ocak.ordu.core.ui.TemelActivity
import com.ocak.ordu.core.ui.TemelViewModel
import com.ocak.ordu.core.ui.kullaniciMesaji
import com.ocak.ordu.core.ui.ortakOlay
import com.ocak.ordu.core.ui.topla

import android.os.Bundle
import androidx.activity.viewModels
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.AndroidEntryPoint
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TestDuzenleDurumu(val mevcut: Sinav? = null, val kaydediliyor: Boolean = false)

/** Sinavi duzenler: mevcut sorulari forma doldurur, eksiksizse kaydeder. */
@HiltViewModel
class TestOlusturViewModel @Inject constructor(private val repo: YarismaRepository) : TemelViewModel<EkranOlayi>() {

    /** Ekranda yazilmis ama henuz kaydedilmemis sinav; ekran donerken korunur. */
    var taslak: Sinav? = null

    private val _durum = MutableStateFlow(TestDuzenleDurumu())
    val durum: StateFlow<TestDuzenleDurumu> = _durum.asStateFlow()

    init {
        viewModelScope.launch {
            val s = runCatching { repo.sinav().firstOrNull() }.getOrNull()
            _durum.update { it.copy(mevcut = s ?: Sinav(emptyList())) }
        }
    }

    fun kaydet(sinav: Sinav) {
        if (_durum.value.kaydediliyor) return
        eksik(sinav)?.let { return olay(EkranOlayi.Mesaj(it)) }
        _durum.update { it.copy(kaydediliyor = true) }
        calistir({ EkranOlayi.Mesaj(it.kullaniciMesaji()) }) {
            try {
                repo.kaydet(sinav)
                olay(EkranOlayi.Mesaj("Sınav kaydedildi"))
                olay(EkranOlayi.Kapat)
            } finally {
                _durum.update { it.copy(kaydediliyor = false) }
            }
        }
    }

    companion object {
        /** Ilk eksigi soru numarasiyla bildirir; null: sinav eksiksiz. */
        fun eksik(s: Sinav): String? {
            s.sorular.forEachIndexed { i, soru ->
                val no = i + 1
                if (soru.metin.isBlank()) return "$no. sorunun metnini yazın"
                if (soru.siklar.size != 4 || soru.siklar.any { it.isBlank() }) return "$no. sorunun dört şıkkını da yazın"
                if (soru.dogruCevap !in listOf("A", "B", "C", "D")) return "$no. sorunun doğru cevabını işaretleyin"
            }
            return null
        }
    }
}

/** "Ne Kadar Ordulusun?" sinavinin 10 sorusunu duzenleme ekrani. */
@AndroidEntryPoint
class TestOlusturActivity : TemelActivity() {

    private lateinit var b: ActivitySinavOlusturBinding
    private lateinit var sorular: List<ItemSoruOlusturBinding>
    private val vm: TestOlusturViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivitySinavOlusturBinding.inflate(layoutInflater)
        setContentView(b.root)
        // Ayni yerlesim 10 kez sisirildigi icin gorunum durumu kaydedilmez (kimlikler cakisir);
        // ekran donerken yazilanlar ViewModel'deki taslakta tutulur.
        b.sorular.isSaveFromParentEnabled = false
        sorular = List(SORU_SAYISI) { i ->
            ItemSoruOlusturBinding.inflate(layoutInflater, b.sorular, true).apply {
                numara.text = "SORU ${i + 1} / $SORU_SAYISI"
            }
        }
        b.sinavOlusturGuncelleButonu.setOnClickListener { vm.kaydet(formdanSinav()) }
        vm.taslak?.let { doldur(it) }
        topla(vm.durum) { d ->
            if (vm.taslak == null && d.mevcut != null) { doldur(d.mevcut); vm.taslak = d.mevcut }
            b.sinavOlusturGuncelleButonu.isEnabled = !d.kaydediliyor
        }
        topla(vm.olaylar) { ortakOlay(it) }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        vm.taslak = formdanSinav()
    }

    private val ItemSoruOlusturBinding.sikMetinleri get() = listOf(sikAMetni, sikBMetni, sikCMetni, sikDMetni)
    private val ItemSoruOlusturBinding.cevapDugmeleri get() = listOf(cevapA, cevapB, cevapC, cevapD)

    private fun formdanSinav() = Sinav(sorular.map { g ->
        Soru(
            metin = g.metin.text.toString().trim(),
            siklar = g.sikMetinleri.map { it.text.toString().trim() },
            dogruCevap = SIKLAR.getOrNull(g.cevapDugmeleri.indexOfFirst { it.isChecked }).orEmpty(),
        )
    })

    private fun doldur(s: Sinav) = s.sorular.zip(sorular).forEach { (soru, g) ->
        g.metin.setText(soru.metin)
        g.sikMetinleri.zip(soru.siklar).forEach { (alan, metin) -> alan.setText(metin) }
        g.cevapDugmeleri.getOrNull(SIKLAR.indexOf(soru.dogruCevap))?.isChecked = true
    }

    private companion object {
        const val SORU_SAYISI = 10
        val SIKLAR = listOf("A", "B", "C", "D")
    }
}
