package com.ocak.adminapp.ui.deneyim

import com.ocak.adminapp.R
import com.ocak.adminapp.databinding.ActivityShareBinding
import com.ocak.adminapp.domain.model.DeneyimSekmesi
import com.ocak.adminapp.ui.denetim.YorumDenetimiActivity
import com.ocak.adminapp.ui.hesap.UygulamaAyarlariActivity
import com.ocak.adminapp.ui.orduspor.OrdusporYonetimiActivity
import com.ocak.ordu.core.ui.kisaMesaj
import com.ocak.ordu.core.ui.topla
import com.ocak.ordu.feature.hesap.UygulamaBilgileriActivity
import com.ocak.ordu.feature.hesap.UygulamaGirisActivity
import com.ocak.ordu.feature.rehber.katalog.OrduTanitimActivity
import com.ocak.ordu.feature.rehber.seyahat.OrduSeyahatActivity
import com.ocak.ordu.feature.yarisma.NeKadarOrdulusunActivity

import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.view.Menu
import android.view.MenuItem
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.FragmentStatePagerAdapter
import dagger.hilt.android.AndroidEntryPoint

/** Yonetici ana ekrani: deneyim sekmeleri ve tum yonetim bolumlerine giden menu. */
@AndroidEntryPoint
class OrduDeneyimleriActivity : AppCompatActivity() {

    private val vm: AnaSayfaViewModel by viewModels()
    private var ilerlemePenceresi: AlertDialog? = null
    private var ilerlemeYazisi: TextView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val b = ActivityShareBinding.inflate(layoutInflater)
        setContentView(b.root)
        @Suppress("DEPRECATION")
        b.viewPager.adapter = object : FragmentStatePagerAdapter(supportFragmentManager, BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT) {
            override fun getCount() = DeneyimSekmesi.entries.size
            override fun getItem(position: Int) = DeneyimlerFragment.yeni(DeneyimSekmesi.entries[position])
            override fun getPageTitle(position: Int) = DeneyimSekmesi.entries[position].baslik
        }
        b.tabLayout.setupWithViewPager(b.viewPager)

        topla(vm.ornekIs) { is_ -> if (is_ == null) ilerlemeyiKapat() else ilerlemeyiGoster(is_) }
        topla(vm.olaylar) { o ->
            when (o) {
                AnaSayfaOlayi.GiriseDon -> {
                    kisaMesaj("Uygulamadan çıkıldı!")
                    startActivity(Intent(this, UygulamaGirisActivity::class.java))
                    finish()
                }
                is AnaSayfaOlayi.OrnekVeriBitti -> AlertDialog.Builder(this)
                    .setTitle(if (o.basarili) "Tamamlandı" else "Olmadı")
                    .setMessage(o.mesaj + if (o.basarili && o.yuklendi)
                        "\n\nŞimdi ziyaretçi uygulamasını açıp Akış, Keşfet, Kültür ve Orduspor bölümlerine göz atın." else "")
                    .setPositiveButton("Tamam", null).show()
                is AnaSayfaOlayi.Mesaj -> kisaMesaj(o.metin)
                AnaSayfaOlayi.YetkiYok -> AlertDialog.Builder(this)
                    .setTitle("Yönetici yetkisi yok")
                    .setMessage("Bu hesap yönetici listesinde değil ya da e-postası doğrulanmamış. " +
                        "İçerik ekleme ve silme işlemleri reddedilecek.")
                    .setPositiveButton("Tamam", null).show()
            }
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.ana_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        val hedef = when (item.itemId) {
            R.id.ordulokasyonlar -> OrduSeyahatActivity::class.java
            R.id.ordu -> OrduTanitimActivity::class.java
            R.id.useroptions -> UygulamaAyarlariActivity::class.java
            R.id.appOptions -> UygulamaBilgileriActivity::class.java
            R.id.yorumDenetimi -> YorumDenetimiActivity::class.java
            R.id.ordusporYonetimi -> OrdusporYonetimiActivity::class.java
            R.id.sinav -> NeKadarOrdulusunActivity::class.java
            else -> null
        }
        when {
            hedef != null -> startActivity(Intent(this, hedef))
            item.itemId == R.id.cikisYap -> AlertDialog.Builder(this)
                .setTitle("Çıkış")
                .setMessage("Çıkış yapmak istediğinize emin misiniz?")
                .setNegativeButton("Hayır", null)
                .setPositiveButton("Evet") { _, _ -> vm.cikisYap() }
                .show()
            item.itemId == R.id.ornekYukle -> ornekVeriSor(yukle = true)
            item.itemId == R.id.ornekKaldir -> ornekVeriSor(yukle = false)
            item.itemId == R.id.puanOzetleri -> vm.puanOzetleriniYenile()
            else -> return super.onOptionsItemSelected(item)
        }
        return true
    }

    private fun ornekVeriSor(yukle: Boolean) {
        val mesaj = if (yukle)
            "Uygulamanın her bölümü örnek içerikle doldurulacak:\n\n" +
                "• Yöresel yemekler, türküler, gezi yerleri, oteller, restoranlar, okullar, etkinlikler…\n" +
                "• 6 örnek gezgin hesabı (…ornek@example.com): gönderiler, #etiketler, hikâyeler, yorumlar, puanlar, beğeniler ve takipler\n" +
                "• Orduspor maçları, skor tahminleri ve tribün mesajları\n\n" +
                "Görseller uygulamanın ürettiği tanıtım görselleridir; işletme, medya ve yetkili kayıtları \"(örnek)\" etiketli kurgusal kayıtlardır. " +
                "İstediğiniz zaman menüden \"Örnek verileri kaldır\" ile hepsini silebilirsiniz."
        else
            "Örnek içeriklerin tamamı, örnek gezgin hesapları ve yüklenen görseller silinecek. " +
                "Gerçek kullanıcıların örnek içeriklere yaptığı yorumlar da onlarla birlikte silinir."
        AlertDialog.Builder(this)
            .setTitle(if (yukle) "Örnek veriler yüklensin mi?" else "Örnek veriler kaldırılsın mı?")
            .setMessage(mesaj)
            .setNegativeButton("Vazgeç", null)
            .setPositiveButton(if (yukle) "Yükle" else "Kaldır") { _, _ -> vm.ornekVeri(yukle) }
            .show()
    }

    private fun ilerlemeyiGoster(is_: OrnekVeriIsi) {
        ilerlemeYazisi?.let { it.text = is_.mesaj; return }
        val yazi = TextView(this).apply { textSize = 15f; text = is_.mesaj }
        val p = (24 * resources.displayMetrics.density).toInt()
        val kap = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(p, p, p, p)
            addView(ProgressBar(this@OrduDeneyimleriActivity))
            addView(yazi, LinearLayout.LayoutParams(0, -2, 1f).apply { marginStart = p / 2 })
        }
        ilerlemeYazisi = yazi
        ilerlemePenceresi = AlertDialog.Builder(this)
            .setTitle(if (is_.yukleniyor) "Örnek veriler yükleniyor" else "Örnek veriler kaldırılıyor")
            .setView(kap).setCancelable(false).show()
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }

    private fun ilerlemeyiKapat() {
        ilerlemePenceresi?.dismiss()
        ilerlemePenceresi = null
        ilerlemeYazisi = null
        window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }

    override fun onDestroy() {
        ilerlemePenceresi?.dismiss()
        super.onDestroy()
    }
}
