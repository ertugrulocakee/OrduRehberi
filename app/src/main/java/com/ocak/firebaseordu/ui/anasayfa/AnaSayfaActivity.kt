package com.ocak.firebaseordu.ui.anasayfa

import com.ocak.firebaseordu.R
import com.ocak.firebaseordu.data.repository.BildirimDepo
import com.ocak.firebaseordu.data.repository.SosyalDepo
import com.ocak.firebaseordu.ui.akis.AkisFragment
import com.ocak.firebaseordu.ui.bildirim.BildirimlerActivity
import com.ocak.firebaseordu.ui.hesap.UygulamaAyarlariActivity
import com.ocak.firebaseordu.ui.hesap.UygulamaBilgileriActivity
import com.ocak.firebaseordu.ui.hesap.UygulamaGirisActivity
import com.ocak.firebaseordu.ui.katalog.OrduTanitimActivity
import com.ocak.firebaseordu.ui.kesfet.KesfetFragment
import com.ocak.firebaseordu.ui.kesfet.KesfetIzgarasiActivity
import com.ocak.firebaseordu.ui.kultur.KulturFragment
import com.ocak.firebaseordu.ui.ortak.Gezinme
import com.ocak.firebaseordu.ui.profil.ProfilFragment
import com.ocak.firebaseordu.ui.seyahat.OrduSeyahatActivity
import com.ocak.firebaseordu.ui.yarisma.NeKadarOrdulusunActivity
import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.google.firebase.auth.FirebaseAuth
import com.ocak.firebaseordu.databinding.ActivityAnaSayfaBinding

/**
 * Uygulamanin yeni ana ekrani: Akis (sosyal), Kesfet (puanli mekanlar),
 * Kultur (Ordu kulturu) ve Profil sekmeleri.
 */
class AnaSayfaActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAnaSayfaBinding
    private var bildirimDinleyici: com.google.firebase.firestore.ListenerRegistration? = null
    private var okunmamisBildirim = 0
    private var bildirimRozeti: android.widget.TextView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAnaSayfaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        SosyalDepo.aktifKullaniciyiKaydet()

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
        R.id.nav_profil -> ProfilFragment.yeni(SosyalDepo.aktifUid.orEmpty())
        else -> AkisFragment()
    }

    private fun basligiGuncelle(id: Int) {
        supportActionBar?.title = when (id) {
            R.id.nav_kesfet -> "Ordu'yu Keşfet"
            R.id.nav_orduspor -> "Orduspor"
            R.id.nav_kultur -> "Ordu Kültürü"
            R.id.nav_profil -> "Profilim"
            else -> "Ordu Deneyimleri"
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

    override fun onStart() {
        super.onStart()
        bildirimDinleyici = BildirimDepo.dinle { liste ->
            okunmamisBildirim = liste.count { !it.okundu }
            rozetiGuncelle()
        }
    }

    override fun onStop() {
        bildirimDinleyici?.remove()
        bildirimDinleyici = null
        super.onStop()
    }

    private fun rozetiGuncelle() {
        val r = bildirimRozeti ?: return
        r.visibility = if (okunmamisBildirim > 0) android.view.View.VISIBLE else android.view.View.GONE
        r.text = if (okunmamisBildirim > 9) "9+" else okunmamisBildirim.toString()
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
                Gezinme.yorumlariniAc(this, SosyalDepo.aktifUid.orEmpty()); return true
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
            .setTitle("Çıkış")
            .setMessage("Çıkış yapmak istediğinize emin misiniz?")
            .setPositiveButton("Evet") { _, _ ->
                FirebaseAuth.getInstance().signOut()
                Toast.makeText(applicationContext, "Uygulamadan çıkıldı!", Toast.LENGTH_LONG).show()
                startActivity(Intent(this, UygulamaGirisActivity::class.java))
                finish()
            }
            .setNegativeButton("Hayır", null)
            .show()
    }
}

/** Alt menude ayni sekmeye tekrar dokununca listeyi basa saran sekmeler. */
interface EnBasaKaydirilabilir {
    fun enBasaKaydir()
}
