package com.ocak.firebaseordu.view

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Toast
import com.google.firebase.firestore.FirebaseFirestore
import com.ocak.firebaseordu.R
import com.squareup.picasso.Picasso
import com.ocak.firebaseordu.databinding.ActivityYetkiliDetayiBinding

class YetkiliDetayiActivity : AppCompatActivity() {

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

                            val yetkiliAdi = document.get("yetkiliadi") as String
                            val yetkiliGorseli = document.get("yetkiligorseli") as String
                            val yetkiliUniversite = document.get("yetkiliuniversite") as String
                            val yetkiliBolum = document.get("yetkilibolum") as String
                            val yetkiliAciklama = document.get("yetkiliaciklama") as String
                            val yetkiliMakam = document.get("yetkilimakam") as String
                            val yetkiliMemleket = document.get("yetkilimemleket") as String
                            val yetkiliDogumTarihi = document.get("yetkilidogumtarihi") as String
                            val yetkiliGoreveBaslangic = document.get("yetkiligorevbaslangic") as String

                            binding.yetkiliDetayiAd.text = yetkiliAdi
                            binding.yetkiliDetayiUniversite.text = yetkiliUniversite
                            binding.yetkiliDetayiBolum.text=yetkiliBolum
                            binding.yetkiliDetayiAciklama.text = yetkiliAciklama
                            binding.yetkiliDetayiMakam.text=yetkiliMakam
                            binding.yetkiliDetayiMemleket.text="Memleketi:"+" "+yetkiliMemleket
                            binding.yetkiliDetayiDogumYili.text ="Doğum tarihi:"+" "+yetkiliDogumTarihi
                            binding.yetkiliDetayiGorevBaslangic.text="Göreve başlangıç:"+" "+yetkiliGoreveBaslangic


                            Picasso.get().load(yetkiliGorseli).into(binding.yetkiliDetayiResim)


                        }


                    }
                }
            }



        }



    }


}