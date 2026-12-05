package com.ocak.firebaseordu.ui.yarisma

import com.ocak.firebaseordu.R
import com.ocak.firebaseordu.ui.ortak.TemelActivity
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import com.google.firebase.firestore.FirebaseFirestore
import com.ocak.firebaseordu.databinding.ActivitySinavGirisBinding

class NeKadarOrdulusunActivity : TemelActivity() {

    private lateinit var binding: ActivitySinavGirisBinding

    var testSoruBir=""
    var testSoruIki =""
    var testSoruUc=""
    var testSoruDort=""
    var testSoruBes=""
    var testSoruAlti=""
    var testSoruYedi=""
    var testSoruSekiz=""
    var testSoruDokuz=""
    var testSoruOn=""
    var testBirCevap=""
    var testIkiCevap=""
    var testUcCevap=""
    var testDortCevap=""
    var testBesCevap=""
    var testAltiCevap=""
    var testYediCevap=""
    var testSekizCevap=""
    var testDokuzCevap=""
    var testOnCevap=""

    var soruTestBirA=""
    var soruTestBirB=""
    var soruTestBirC=""
    var soruTestBirD=""
    var soruTestIkiA=""
    var soruTestIkiB=""
    var soruTestIkiC=""
    var soruTestIkiD=""
    var soruTestUcA=""
    var soruTestUcB=""
    var soruTestUcC=""
    var soruTestUcD=""
    var soruTestDortA=""
    var soruTestDortB=""
    var soruTestDortC=""
    var soruTestDortD=""
    var soruTestBesA=""
    var soruTestBesB=""
    var soruTestBesC=""
    var soruTestBesD=""
    var soruTestAltiA=""
    var soruTestAltiB=""
    var soruTestAltiC=""
    var soruTestAltiD=""
    var soruTestYediA=""
    var soruTestYediB=""
    var soruTestYediC=""
    var soruTestYediD=""
    var soruTestSekizA=""
    var soruTestSekizB=""
    var soruTestSekizC=""
    var soruTestSekizD=""
    var soruTestDokuzA=""
    var soruTestDokuzB=""
    var soruTestDokuzC=""
    var soruTestDokuzD=""
    var soruTestOnA=""
    var soruTestOnB=""
    var soruTestOnC=""
    var soruTestOnD=""

    var kullaniciBirCevap=""
    var kullaniciIkiCevap=""
    var kullaniciUcCevap=""
    var kullaniciDortCevap=""
    var kullaniciBesCevap=""
    var kullaniciAltiCevap=""
    var kullaniciYediCevap=""
    var kullaniciSekizCevap=""
    var kullaniciDokuzCevap=""
    var kullaniciOnCevap=""

    private val dokuman="QnMBGnHiEiRpmFErYsho"

    private  lateinit var  database : FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySinavGirisBinding.inflate(layoutInflater)
        setContentView(binding.root)

        database= FirebaseFirestore.getInstance()

        binding.sinavSonucBilgisi.visibility = View.GONE
        verileriAl()

    }

    fun sinavSonuc(view: View){

        var puan = 0

        if (kullaniciBirCevap !="" && kullaniciIkiCevap != "" && kullaniciUcCevap !="" && kullaniciDortCevap != "" && kullaniciBesCevap != "" && kullaniciAltiCevap!="" && kullaniciYediCevap !="" && kullaniciSekizCevap !="" && kullaniciDokuzCevap != "" && kullaniciOnCevap !=""){


            if (kullaniciBirCevap == testBirCevap){
                puan = puan +10

            }

            if (kullaniciIkiCevap == testIkiCevap){
                puan = puan +10

            }

            if (kullaniciUcCevap == testUcCevap){
                puan = puan +10

            }
            if (kullaniciDortCevap == testDortCevap){
                puan = puan +10

            }
            if (kullaniciBesCevap == testBesCevap){
                puan = puan +10

            }
            if (kullaniciAltiCevap == testAltiCevap){
                puan = puan +10

            }
            if (kullaniciYediCevap == testYediCevap){
                puan = puan +10

            }
            if (kullaniciSekizCevap == testSekizCevap){
                puan = puan +10

            }
            if (kullaniciDokuzCevap == testDokuzCevap){
                puan = puan +10

            }
            if (kullaniciOnCevap == testOnCevap){
                puan = puan +10

            }

            val unvan = when {
                puan >= 90 -> "Sen tam bir Ordulusun! 🌰"
                puan >= 70 -> "Ordu'yu çok iyi tanıyorsun"
                puan >= 40 -> "Fena değil, biraz daha gezmelisin"
                else -> "Ordu seni bekliyor, keşfe çık!"
            }
            binding.sinavSonucBilgisi.text = "$puan / 100\n$unvan"
            binding.sinavSonucBilgisi.visibility = View.VISIBLE
            binding.root.post { (binding.root as? android.widget.ScrollView)?.smoothScrollTo(0, binding.sinavSonucBilgisi.top) }



        }else{
            Toast.makeText(this,"Çözülmemiş soru var!", Toast.LENGTH_SHORT).show()
            return

        }

    }


    fun verileriAl(){


        database.collection("Test").document(dokuman).addSnapshotListener { snapshot, exception ->

            if (exception != null){

                Toast.makeText(this,exception.localizedMessage, Toast.LENGTH_LONG).show()

            }else{

                if (snapshot != null){


                    testSoruBir = snapshot.getString("soruBir").orEmpty()
                    testSoruIki = snapshot.getString("soruIki").orEmpty()
                    testSoruUc = snapshot.getString("soruUc").orEmpty()
                    testSoruDort = snapshot.getString("soruDort").orEmpty()
                    testSoruBes = snapshot.getString("soruBes").orEmpty()
                    testSoruAlti = snapshot.getString("soruAlti").orEmpty()
                    testSoruYedi = snapshot.getString("soruYedi").orEmpty()
                    testSoruSekiz = snapshot.getString("soruSekiz").orEmpty()
                    testSoruDokuz = snapshot.getString("soruDokuz").orEmpty()
                    testSoruOn = snapshot.getString("soruOn").orEmpty()

                    testBirCevap = snapshot.getString("cevapBir").orEmpty()
                    testIkiCevap = snapshot.getString("cevapIki").orEmpty()
                    testUcCevap = snapshot.getString("cevapUc").orEmpty()
                    testDortCevap = snapshot.getString("cevapDort").orEmpty()
                    testBesCevap = snapshot.getString("cevapBes").orEmpty()
                    testAltiCevap = snapshot.getString("cevapAlti").orEmpty()
                    testYediCevap = snapshot.getString("cevapYedi").orEmpty()
                    testSekizCevap = snapshot.getString("cevapSekiz").orEmpty()
                    testDokuzCevap = snapshot.getString("cevapDokuz").orEmpty()
                    testOnCevap = snapshot.getString("cevapOn").orEmpty()

                    soruTestBirA = snapshot.getString("soruBirA").orEmpty()
                    soruTestBirB = snapshot.getString("soruBirB").orEmpty()
                    soruTestBirC = snapshot.getString("soruBirC").orEmpty()
                    soruTestBirD = snapshot.getString("soruBirD").orEmpty()
                    soruTestIkiA = snapshot.getString("soruIkiA").orEmpty()
                    soruTestIkiB = snapshot.getString("soruIkiB").orEmpty()
                    soruTestIkiC = snapshot.getString("soruIkiC").orEmpty()
                    soruTestIkiD = snapshot.getString("soruIkiD").orEmpty()
                    soruTestUcA = snapshot.getString("soruUcA").orEmpty()
                    soruTestUcB = snapshot.getString("soruUcB").orEmpty()
                    soruTestUcC = snapshot.getString("soruUcC").orEmpty()
                    soruTestUcD = snapshot.getString("soruUcD").orEmpty()
                    soruTestDortA = snapshot.getString("soruDortA").orEmpty()
                    soruTestDortB = snapshot.getString("soruDortB").orEmpty()
                    soruTestDortC = snapshot.getString("soruDortC").orEmpty()
                    soruTestDortD = snapshot.getString("soruDortD").orEmpty()
                    soruTestBesA = snapshot.getString("soruBesA").orEmpty()
                    soruTestBesB = snapshot.getString("soruBesB").orEmpty()
                    soruTestBesC = snapshot.getString("soruBesC").orEmpty()
                    soruTestBesD = snapshot.getString("soruBesD").orEmpty()
                    soruTestAltiA = snapshot.getString("soruAltiA").orEmpty()
                    soruTestAltiB = snapshot.getString("soruAltiB").orEmpty()
                    soruTestAltiC = snapshot.getString("soruAltiC").orEmpty()
                    soruTestAltiD = snapshot.getString("soruAltiD").orEmpty()
                    soruTestYediA = snapshot.getString("soruYediA").orEmpty()
                    soruTestYediB = snapshot.getString("soruYediB").orEmpty()
                    soruTestYediC = snapshot.getString("soruYediC").orEmpty()
                    soruTestYediD = snapshot.getString("soruYediD").orEmpty()
                    soruTestSekizA = snapshot.getString("soruSekizA").orEmpty()
                    soruTestSekizB = snapshot.getString("soruSekizB").orEmpty()
                    soruTestSekizC = snapshot.getString("soruSekizC").orEmpty()
                    soruTestSekizD = snapshot.getString("soruSekizD").orEmpty()
                    soruTestDokuzA = snapshot.getString("soruDokuzA").orEmpty()
                    soruTestDokuzB = snapshot.getString("soruDokuzB").orEmpty()
                    soruTestDokuzC = snapshot.getString("soruDokuzC").orEmpty()
                    soruTestDokuzD = snapshot.getString("soruDokuzD").orEmpty()
                    soruTestOnA = snapshot.getString("soruOnA").orEmpty()
                    soruTestOnB = snapshot.getString("soruOnB").orEmpty()
                    soruTestOnC = snapshot.getString("soruOnC").orEmpty()
                    soruTestOnD = snapshot.getString("soruOnD").orEmpty()

                    binding.testBir.text = "1) "+testSoruBir
                    binding.testIki.text ="2) "+testSoruIki
                    binding.testUc.text = "3) "+testSoruUc
                    binding.testDort.text ="4) "+testSoruDort
                    binding.testBes.text ="5) "+testSoruBes
                    binding.testAlti.text ="6) "+testSoruAlti
                    binding.testYedi.text ="7) "+ testSoruYedi
                    binding.testSekiz.text ="8) "+testSoruSekiz
                    binding.testDokuz.text ="9) "+testSoruDokuz
                    binding.testOn.text ="10) "+ testSoruOn


                    binding.testBirAText.text ="A) "+soruTestBirA
                    binding.testBirBText.text="B) "+soruTestBirB
                    binding.testBirCText.text="C) "+soruTestBirC
                    binding.testBirDText.text="D) "+soruTestBirD
                    binding.testIkiAText.text ="A) "+soruTestIkiA
                    binding.testIkiBText.text="B) "+soruTestIkiB
                    binding.testIkiCText.text="C) "+soruTestIkiC
                    binding.testIkiDText.text="D) "+soruTestIkiD
                    binding.testUcAText.text ="A) "+soruTestUcA
                    binding.testUcBText.text="B) "+soruTestUcB
                    binding.testUcCText.text="C) "+soruTestUcC
                    binding.testUcDText.text="D) "+soruTestUcD
                    binding.testDortAText.text ="A) "+soruTestDortA
                    binding.testDortBText.text="B) "+soruTestDortB
                    binding.testDortCText.text="C) "+soruTestDortC
                    binding.testDortDText.text="D) "+soruTestDortD
                    binding.testBesAText.text ="A) "+soruTestBesA
                    binding.testBesBText.text="B) "+soruTestBesB
                    binding.testBesCText.text="C) "+soruTestBesC
                    binding.testBesDText.text="D) "+soruTestBesD
                    binding.testAltiAText.text ="A) "+soruTestAltiA
                    binding.testAltiBText.text="B) "+soruTestAltiB
                    binding.testAltiCText.text="C) "+soruTestAltiC
                    binding.testAltiDText.text="D) "+soruTestAltiD
                    binding.testYediAText.text ="A) "+soruTestYediA
                    binding.testYediBText.text="B) "+soruTestYediB
                    binding.testYediCText.text="C) "+soruTestYediC
                    binding.testYediDText.text="D) "+soruTestYediD
                    binding.testSekizAText.text ="A) "+soruTestSekizA
                    binding.testSekizBText.text="B) "+soruTestSekizB
                    binding.testSekizCText.text="C) "+soruTestSekizC
                    binding.testSekizDText.text="D) "+soruTestSekizD
                    binding.testDokuzAText.text ="A) "+soruTestDokuzA
                    binding.testDokuzBText.text="B) "+soruTestDokuzB
                    binding.testDokuzCText.text="C) "+soruTestDokuzC
                    binding.testDokuzDText.text="D) "+soruTestDokuzD
                    binding.testOnAText.text ="A) "+soruTestOnA
                    binding.testOnBText.text="B) "+soruTestOnB
                    binding.testOnCText.text="C) "+soruTestOnC
                    binding.testOnDText.text="D) "+soruTestOnD
                    siklariYaz()


                }


            }
        }
    }



    fun testBirCevap(view: View){

        val id = binding.testBirCevapAlani.checkedRadioButtonId

        if (id==R.id.testBirA){
            kullaniciBirCevap ="A"

        }

        if (id==R.id.testBirB){
            kullaniciBirCevap="B"

        }
        if (id==R.id.testBirC){

            kullaniciBirCevap="C"
        }
        if (id==R.id.testBirD){

            kullaniciBirCevap="D"
        }

    }

    fun testIkiCevap(view: View){

        val id = binding.testIkiCevapAlani.checkedRadioButtonId

        if (id==R.id.testIkiA){
            kullaniciIkiCevap ="A"

        }

        if (id==R.id.testIkiB){
            kullaniciIkiCevap="B"

        }
        if (id==R.id.testIkiC){

            kullaniciIkiCevap="C"
        }
        if (id==R.id.testIkiD){

            kullaniciIkiCevap="D"
        }

    }

    fun testUcCevap(view: View){

        val id = binding.testUcCevapAlani.checkedRadioButtonId

        if (id==R.id.testUcA){
            kullaniciUcCevap ="A"

        }

        if (id==R.id.testUcB){
            kullaniciUcCevap="B"

        }
        if (id==R.id.testUcC){

            kullaniciUcCevap="C"
        }
        if (id==R.id.testUcD){

            kullaniciUcCevap="D"
        }

    }

    fun testDortCevap(view: View){

        val id = binding.testDortCevapAlani.checkedRadioButtonId

        if (id==R.id.testDortA){
            kullaniciDortCevap ="A"

        }

        if (id==R.id.testDortB){
            kullaniciDortCevap="B"

        }
        if (id==R.id.testDortC){

            kullaniciDortCevap="C"
        }
        if (id==R.id.testDortD){

            kullaniciDortCevap="D"
        }

    }

    fun testBesCevap(view: View){

        val id = binding.testBesCevapAlani.checkedRadioButtonId

        if (id==R.id.testBesA){
            kullaniciBesCevap ="A"

        }

        if (id==R.id.testBesB){
            kullaniciBesCevap="B"

        }
        if (id==R.id.testBesC){

            kullaniciBesCevap="C"
        }
        if (id==R.id.testBesD){

            kullaniciBesCevap="D"
        }

    }

    fun testAltiCevap(view: View){

        val id = binding.testAltiCevapAlani.checkedRadioButtonId

        if (id==R.id.testAltiA){
            kullaniciAltiCevap ="A"

        }

        if (id==R.id.testAltiB){
            kullaniciAltiCevap="B"

        }
        if (id==R.id.testAltiC){

            kullaniciAltiCevap="C"
        }
        if (id==R.id.testAltiD){

            kullaniciAltiCevap="D"
        }

    }

    fun testYediCevap(view: View){

        val id = binding.testYediCevapAlani.checkedRadioButtonId

        if (id==R.id.testYediA){
            kullaniciYediCevap ="A"

        }

        if (id==R.id.testYediB){
            kullaniciYediCevap="B"

        }
        if (id==R.id.testYediC){

            kullaniciYediCevap="C"
        }
        if (id==R.id.testYediD){

            kullaniciYediCevap="D"
        }

    }

    fun testSekizCevap(view: View){

        val id = binding.testSekizCevapAlani.checkedRadioButtonId

        if (id==R.id.testSekizA){
            kullaniciSekizCevap ="A"

        }

        if (id==R.id.testSekizB){
            kullaniciSekizCevap="B"

        }
        if (id==R.id.testSekizC){

            kullaniciSekizCevap="C"
        }
        if (id==R.id.testSekizD){

            kullaniciSekizCevap="D"
        }

    }

    fun testDokuzCevap(view: View){

        val id = binding.testDokuzCevapAlani.checkedRadioButtonId

        if (id==R.id.testDokuzA){
            kullaniciDokuzCevap ="A"

        }

        if (id==R.id.testDokuzB){
            kullaniciDokuzCevap="B"

        }
        if (id==R.id.testDokuzC){

            kullaniciDokuzCevap="C"
        }
        if (id==R.id.testDokuzD){

            kullaniciDokuzCevap="D"
        }

    }

    fun testOnCevap(view: View){

        val id = binding.testOnCevapAlani.checkedRadioButtonId

        if (id==R.id.testOnA){
            kullaniciOnCevap ="A"

        }

        if (id==R.id.testOnB){
            kullaniciOnCevap="B"

        }
        if (id==R.id.testOnC){

            kullaniciOnCevap="C"
        }
        if (id==R.id.testOnD){

            kullaniciOnCevap="D"
        }

    }



    /** Sik metinlerini secilebilir kartlara (RadioButton) tasir. */
    private fun siklariYaz() {
        for (soru in listOf("Bir", "Iki", "Uc", "Dort", "Bes", "Alti", "Yedi", "Sekiz", "Dokuz", "On")) {
            for (harf in listOf("A", "B", "C", "D")) {
                val metin = findViewById<android.widget.TextView>(resources.getIdentifier("test$soru${harf}Text", "id", packageName))
                val sik = findViewById<android.widget.RadioButton>(resources.getIdentifier("test$soru$harf", "id", packageName))
                if (metin != null && sik != null) sik.text = metin.text
            }
        }
    }
}
