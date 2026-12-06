package com.ocak.firebaseordu.ui.anasayfa

import com.ocak.ordu.core.ui.metin
import com.ocak.ordu.core.ui.R as MR

import com.ocak.firebaseordu.R
import com.ocak.firebaseordu.databinding.ActivityAnaSayfaBinding
import com.ocak.firebaseordu.ui.akis.AkisFragment
import com.ocak.firebaseordu.ui.bildirim.BildirimlerActivity
import com.ocak.firebaseordu.ui.hesap.UygulamaAyarlariActivity
import com.ocak.firebaseordu.ui.kesfet.KesfetFragment
import com.ocak.firebaseordu.ui.kesfet.KesfetIzgarasiActivity
import com.ocak.firebaseordu.ui.kultur.KulturFragment
import com.ocak.firebaseordu.ui.ortak.Gezinme
import com.ocak.firebaseordu.ui.profil.ProfilFragment
import com.ocak.ordu.core.ui.topla
import com.ocak.ordu.feature.hesap.UygulamaBilgileriActivity
import com.ocak.ordu.feature.hesap.UygulamaGirisActivity
import com.ocak.ordu.feature.rehber.katalog.OrduTanitimActivity
import com.ocak.ordu.feature.rehber.seyahat.OrduSeyahatActivity
import com.ocak.ordu.feature.yarisma.NeKadarOrdulusunActivity

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.activity.viewModels
import dagger.hilt.android.AndroidEntryPoint

/**
 * Uygulamanin yeni ana ekrani: Akis (sosyal), Kesfet (puanli mekanlar),
 * Kultur (Ordu kulturu) ve Profil sekmeleri.
 */
@AndroidEntryPoint
class AnaSayfaActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAnaSayfaBinding
    private val vm: AnaSayfaViewModel by viewModels()
    private var okunmamisBildirim = 0
    private var bildirimRozeti: android.widget.TextView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAnaSayfaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        topla(vm.okunmamis) { okunmamisBildirim = it; rozetiGuncelle() }

        binding.altMenu.setOnItemSelectedListener { oge ->
            sekmeyiAc(oge.itemId)
            true
        }
        binding.altMenu.setOnItemReselectedListener { oge ->
            (supportFragmentManager.findFragmentByTag(oge.itemId.toString()) as? EnBasaKaydirilabilir)?.enBasaKaydir()
        }
        if (savedInstanceState == null) {
            // Akis zaten varsayilan secili oldugundan selectedItemId atamak "yeniden secildi"
            // olayini tetikler ve sekme hic yuklenmez; ilk sekme dogrudan acilir.
            binding.altMenu.selectedItemId = R.id.nav_akis
            if (supportFragmentManager.findFragmentByTag(R.id.nav_akis.toString()) == null) sekmeyiAc(R.id.nav_akis)
        } else {
            basligiGuncelle(binding.altMenu.selectedItemId)
        }
    }

    private fun sekmeyiAc(id: Int) {
        val fm = supportFragmentManager
        val islem = fm.beginTransaction()
        fm.fragments.forEach { islem.hide(it) }
        val etiket = id.toString()
        val mevcut = fm.findFragmentByTag(etiket)
        if (mevcut != null) {
            islem.show(mevcut)
        } else {
            islem.add(R.id.anaIcerik, yeniSekme(id), etiket)
        }
        islem.commit()
        basligiGuncelle(id)
    }

    private fun yeniSekme(id: Int): Fragment = when (id) {
        R.id.nav_kesfet -> KesfetFragment()
        R.id.nav_orduspor -> com.ocak.firebaseordu.ui.orduspor.OrdusporFragment()
        R.id.nav_kultur -> KulturFragment()
        R.id.nav_profil -> ProfilFragment.yeni(vm.benimUid)
        else -> AkisFragment()
    }

    private fun basligiGuncelle(id: Int) {
        supportActionBar?.title = when (id) {
            R.id.nav_kesfet -> metin(MR.string.ordu_yu_kesfet)
            R.id.nav_orduspor -> "Orduspor"
            R.id.nav_kultur -> metin(MR.string.ordu_kulturu)
            R.id.nav_profil -> metin(MR.string.profilim)
            else -> metin(MR.string.ordu_deneyimleri)
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.ana_menu, menu)
        val zil = menu.findItem(R.id.bildirimler)
        zil.actionView?.let { v ->
            bildirimRozeti = v.findViewById(R.id.bildirimSayisi)
            v.setOnClickListener { onOptionsItemSelected(zil) }
        }
        rozetiGuncelle()
        return true
    }

    private fun rozetiGuncelle() {
        val r = bildirimRozeti ?: return
        val metin = AnaSayfaViewModel.rozetMetni(okunmamisBildirim)
        r.visibility = if (metin != null) android.view.View.VISIBLE else android.view.View.GONE
        r.text = metin
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        val hedef = when (item.itemId) {
            R.id.ordulokasyonlar -> OrduSeyahatActivity::class.java
            R.id.ordu -> OrduTanitimActivity::class.java
            R.id.useroptions -> UygulamaAyarlariActivity::class.java
            R.id.appOptions -> UygulamaBilgileriActivity::class.java
            R.id.sinav -> NeKadarOrdulusunActivity::class.java
            R.id.bildirimler -> BildirimlerActivity::class.java
            R.id.kesfetIzgarasi -> KesfetIzgarasiActivity::class.java
            R.id.yorumlarim -> {
                Gezinme.yorumlariniAc(this, vm.benimUid); return true
            }
            R.id.cikisYap -> {
                cikisYap(); return true
            }
            else -> return super.onOptionsItemSelected(item)
        }
        startActivity(Intent(this, hedef))
        return true
    }

    private fun cikisYap() {
        AlertDialog.Builder(this)
            .setTitle(metin(MR.string.cikis_2))
            .setMessage(metin(MR.string.cikis_yapmak_istediginize_emin))
            .setPositiveButton(metin(MR.string.evet)) { _, _ ->
                vm.cikisYap()
                Toast.makeText(applicationContext, metin(MR.string.uygulamadan_cikildi), Toast.LENGTH_LONG).show()
                startActivity(Intent(this, UygulamaGirisActivity::class.java))
                finish()
            }
            .setNegativeButton(metin(MR.string.hayir), null)
            .show()
    }
}

/** Alt menude ayni sekmeye tekrar dokununca listeyi basa saran sekmeler. */
interface EnBasaKaydirilabilir {
    fun enBasaKaydir()
}
