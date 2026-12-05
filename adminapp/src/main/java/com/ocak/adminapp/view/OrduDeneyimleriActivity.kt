package com.ocak.adminapp.view

import android.app.AlertDialog
import android.content.DialogInterface
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import com.google.firebase.auth.FirebaseAuth
import com.ocak.adminapp.R
import com.ocak.adminapp.adapter.ViewPagerAdapter
import com.ocak.adminapp.databinding.ActivityShareBinding

class OrduDeneyimleriActivity : AppCompatActivity() {

    private lateinit var binding: ActivityShareBinding


    lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityShareBinding.inflate(layoutInflater)
        setContentView(binding.root)

       auth= FirebaseAuth.getInstance()

        val adapter = ViewPagerAdapter(supportFragmentManager)
        binding.viewPager.adapter = adapter
        binding.tabLayout.setupWithViewPager(binding.viewPager)



    }


    override fun onCreateOptionsMenu(menu: Menu?): Boolean {

        val menuInflater = menuInflater
        menuInflater.inflate(R.menu.ana_menu,menu)


        return super.onCreateOptionsMenu(menu)

    }


    override fun onOptionsItemSelected(item: MenuItem): Boolean {


        if (item.itemId== R.id.cikisYap){

            val alert = AlertDialog.Builder(this)
            alert.setTitle("Çıkış")
            alert.setMessage("Çıkış yapmak istediğinize emin misiniz?")
            alert.setCancelable(false);
            alert.setPositiveButton("Evet") { dialogInterface: DialogInterface, i: Int ->

                Toast.makeText(applicationContext, "Uygulamadan çıkıldı!", Toast.LENGTH_LONG).show()
                auth.signOut()
                val intent = Intent(this, UygulamaGirisActivity::class.java)
                startActivity(intent)
                finish()
            }
            alert.setNegativeButton("Hayır") { dialogInterface: DialogInterface, i: Int ->

            }

            alert.show()

        }

        if(item.itemId== R.id.ordulokasyonlar){
            val intent= Intent(this, OrduSeyahatActivity::class.java)
            startActivity(intent)

        }

        if(item.itemId== R.id.ordu){
            val intent= Intent(this, OrduTanitimActivity::class.java)
            startActivity(intent)
        }

        if (item.itemId == R.id.useroptions){
            val intent = Intent(this, UygulamaAyarlariActivity::class.java)
            startActivity(intent)

        }

        if(item.itemId == R.id.appOptions){
            val intent = Intent(this, UygulamaBilgileriActivity::class.java)
            startActivity(intent)

        }

        if (item.itemId == R.id.ornekYukle) ornekVeriSor(yukle = true)
        if (item.itemId == R.id.ornekKaldir) ornekVeriSor(yukle = false)
        if (item.itemId == R.id.yorumDenetimi) {
            startActivity(Intent(this, YorumDenetimiActivity::class.java))
        }
        if (item.itemId == R.id.ordusporYonetimi) {
            startActivity(Intent(this, OrdusporYonetimiActivity::class.java))
        }
        if(item.itemId == R.id.sinav){

            val intent = Intent(this, NeKadarOrdulusunActivity::class.java)
            startActivity(intent)

        }

        return super.onOptionsItemSelected(item)
    }




    /** Onay alir, ilerleme penceresi acar ve ornek verileri yukler ya da kaldirir. */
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
            .setPositiveButton(if (yukle) "Yükle" else "Kaldır") { _, _ -> ornekVeriCalistir(yukle) }
            .show()
    }

    private fun ornekVeriCalistir(yukle: Boolean) {
        val yazi = android.widget.TextView(this).apply { setPadding(0, 0, 0, 0); textSize = 15f }
        val kap = android.widget.LinearLayout(this).apply {
            orientation = android.widget.LinearLayout.HORIZONTAL
            gravity = android.view.Gravity.CENTER_VERTICAL
            val p = (24 * resources.displayMetrics.density).toInt()
            setPadding(p, p, p, p)
            addView(android.widget.ProgressBar(this@OrduDeneyimleriActivity))
            addView(yazi, android.widget.LinearLayout.LayoutParams(0, -2, 1f).apply { marginStart = p / 2 })
        }
        yazi.text = "Hazırlanıyor…"
        val pencere = AlertDialog.Builder(this)
            .setTitle(if (yukle) "Örnek veriler yükleniyor" else "Örnek veriler kaldırılıyor")
            .setView(kap).setCancelable(false).show()
        window.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        lifecycleScope.launch {
            val sonuc = runCatching {
                val is_ = com.ocak.adminapp.ornek.OrnekVeri(applicationContext) { m -> runOnUiThread { yazi.text = m } }
                if (yukle) is_.yukle() else is_.kaldir()
            }
            window.clearFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            pencere.dismiss()
            if (isFinishing) return@launch
            AlertDialog.Builder(this@OrduDeneyimleriActivity)
                .setTitle(if (sonuc.isSuccess) "Tamamlandı" else "Olmadı")
                .setMessage(sonuc.getOrElse { it.localizedMessage ?: it.toString() } +
                    if (sonuc.isSuccess && yukle) "\n\nŞimdi ziyaretçi uygulamasını açıp Akış, Keşfet, Kültür ve Orduspor bölümlerine göz atın." else "")
                .setPositiveButton("Tamam", null).show()
        }
    }
}
