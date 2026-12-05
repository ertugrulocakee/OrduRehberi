package com.ocak.firebaseordu.view

import com.ocak.firebaseordu.util.TemelActivity

import com.ocak.firebaseordu.sosyal.YorumBolumuFragment

import androidx.appcompat.app.AppCompatActivity
import com.ocak.firebaseordu.util.gorselYukle
import android.os.Bundle
import android.widget.Toast
import com.google.firebase.firestore.FirebaseFirestore
import com.ocak.firebaseordu.R
import com.squareup.picasso.Picasso
import com.ocak.firebaseordu.databinding.ActivityYetkiliDetayiBinding

class YetkiliDetayiActivity : TemelActivity() {

    private lateinit var binding: ActivityYetkiliDetayiBinding

    var secilenYetkili = ""
    var yetkiliId = ""

    private lateinit var database: FirebaseFirestore


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityYetkiliDetayiBinding.inflate(layoutInflater)
        setContentView(binding.root)


        database = FirebaseFirestore.getInstance()

        val intent = getIntent()
        secilenYetkili = intent.getStringExtra("ad").toString()
        yetkiliId= intent.getStringExtra("id").toString()
        YorumBolumuFragment.ekle(this, savedInstanceState, "Yetkililer", "yetkiliadi", secilenYetkili, yetkiliId.takeUnless { it.isBlank() || it == "null" })


        verileriAl()


    }


    fun verileriAl() {

        database.collection("Yetkililer").whereEqualTo("yetkiliadi",secilenYetkili).addSnapshotListener { snapshot, exception ->

            if (exception != null){

                Toast.makeText(this,exception.localizedMessage, Toast.LENGTH_LONG).show()

            }else{

                if (snapshot != null){

                    if(snapshot.isEmpty == false){


                        val documents = snapshot.documents

                        for( document in documents){

                            val yetkiliAdi = document.getString("yetkiliadi").orEmpty()
                            val yetkiliGorseli = document.getString("yetkiligorseli").orEmpty()
                            val yetkiliUniversite = document.getString("yetkiliuniversite").orEmpty()
                            val yetkiliBolum = document.getString("yetkilibolum").orEmpty()
                            val yetkiliAciklama = document.getString("yetkiliaciklama").orEmpty()
                            val yetkiliMakam = document.getString("yetkilimakam").orEmpty()
                            val yetkiliMemleket = document.getString("yetkilimemleket").orEmpty()
                            val yetkiliDogumTarihi = document.getString("yetkilidogumtarihi").orEmpty()
                            val yetkiliGoreveBaslangic = document.getString("yetkiligorevbaslangic").orEmpty()

                            binding.yetkiliDetayiAd.text = yetkiliAdi
                            binding.yetkiliDetayiUniversite.text = yetkiliUniversite
                            binding.yetkiliDetayiBolum.text=yetkiliBolum
                            binding.yetkiliDetayiAciklama.text = yetkiliAciklama
                            binding.yetkiliDetayiMakam.text=yetkiliMakam
                            binding.yetkiliDetayiMemleket.text="Memleketi:"+" "+yetkiliMemleket
                            binding.yetkiliDetayiDogumYili.text ="Doğum tarihi:"+" "+yetkiliDogumTarihi
                            binding.yetkiliDetayiGorevBaslangic.text="Göreve başlangıç:"+" "+yetkiliGoreveBaslangic


                            binding.yetkiliDetayiResim.gorselYukle(yetkiliGorseli)


                        }


                    }
                }
            }



        }



    }


}