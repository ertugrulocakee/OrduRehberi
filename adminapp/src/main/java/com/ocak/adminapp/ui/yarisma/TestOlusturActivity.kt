package com.ocak.adminapp.ui.yarisma

import android.os.Bundle
import android.widget.EditText
import android.widget.RadioGroup
import androidx.activity.viewModels
import androidx.lifecycle.viewModelScope
import com.ocak.adminapp.data.repository.FirebaseYarismaRepository
import com.ocak.adminapp.data.repository.YarismaRepository
import com.ocak.adminapp.databinding.ActivitySinavOlusturBinding
import com.ocak.adminapp.domain.model.Sinav
import com.ocak.adminapp.domain.model.Soru
import com.ocak.adminapp.ui.ortak.EkranOlayi
import com.ocak.adminapp.ui.ortak.TemelActivity
import com.ocak.adminapp.ui.ortak.TemelViewModel
import com.ocak.adminapp.ui.ortak.kullaniciMesaji
import com.ocak.adminapp.ui.ortak.ortakOlay
import com.ocak.adminapp.ui.ortak.topla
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
    private val vm: TestOlusturViewModel by viewModels()

    private inline fun <reified T> bul(ad: String): T =
        b.root.findViewById<android.view.View>(resources.getIdentifier(ad, "id", packageName)) as T

    private fun soruMetni(n: String) = bul<EditText>("soru${n}Olustur")
    private fun sik(n: String, s: String) = bul<EditText>("soru$n${s}Olustur")
    private fun cevapAlani(n: String) = bul<RadioGroup>("soru${n}Alani")
    private fun cevapDugmesi(n: String, s: String) = resources.getIdentifier("soru$n$s", "id", packageName)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivitySinavOlusturBinding.inflate(layoutInflater)
        setContentView(b.root)
        b.sinavOlusturGuncelleButonu.setOnClickListener { vm.kaydet(formdanSinav()) }
        var dolduruldu = savedInstanceState != null
        topla(vm.durum) { d ->
            if (!dolduruldu && d.mevcut != null) { doldur(d.mevcut); dolduruldu = true }
            b.sinavOlusturGuncelleButonu.isEnabled = !d.kaydediliyor
        }
        topla(vm.olaylar) { ortakOlay(it) }
    }

    private fun formdanSinav() = Sinav(SIRA.map { n ->
        Soru(
            metin = soruMetni(n).text.toString().trim(),
            siklar = SIKLAR.map { sik(n, it).text.toString().trim() },
            dogruCevap = SIKLAR.firstOrNull { cevapAlani(n).checkedRadioButtonId == cevapDugmesi(n, it) }.orEmpty(),
        )
    })

    private fun doldur(s: Sinav) = s.sorular.zip(SIRA).forEach { (soru, n) ->
        soruMetni(n).setText(soru.metin)
        SIKLAR.zip(soru.siklar).forEach { (h, metin) -> sik(n, h).setText(metin) }
        if (soru.dogruCevap in SIKLAR) cevapAlani(n).check(cevapDugmesi(n, soru.dogruCevap))
    }

    private companion object {
        val SIRA = FirebaseYarismaRepository.SIRA
        val SIKLAR = listOf("A", "B", "C", "D")
    }
}
