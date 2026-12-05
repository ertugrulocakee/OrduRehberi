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
import com.ocak.firebaseordu.databinding.ActivityYemekDetayiBinding


class YemekDetayiActivity : TemelActivity() {

    private lateinit var binding: ActivityYemekDetayiBinding

    var secilenYemek = ""
    var yemekId = ""

    private lateinit var database: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityYemekDetayiBinding.inflate(layoutInflater)
        setContentView(binding.root)

        database = FirebaseFirestore.getInstance()

        val intent = getIntent()
        secilenYemek = intent.getStringExtra("ad").toString()
        yemekId= intent.getStringExtra("id").toString()
        YorumBolumuFragment.ekle(this, savedInstanceState, "Yemekler", "yemekadi", secilenYemek, yemekId.takeUnless { it.isBlank() || it == "null" })


        verileriAl()

    }


    fun verileriAl() {



        database.collection("Yemekler").whereEqualTo("yemekadi",secilenYemek).addSnapshotListener { snapshot, exception ->

            if (exception != null){

                Toast.makeText(this,exception.localizedMessage, Toast.LENGTH_LONG).show()

            }else{

                if (snapshot != null){

                    if(snapshot.isEmpty == false){


                        val documents = snapshot.documents

                        for( document in documents){

                            val yemekAdi = document.getString("yemekadi").orEmpty()
                            val yemekGorseli = document.getString("yemekgorseli").orEmpty()
                            val yemekTuru = document.getString("yemekturu").orEmpty()
                            val yemekTarifi = document.getString("yemektarifi").orEmpty()
                            val yemekMalzemesi = document.getString("yemekmalzemesi").orEmpty()

                            binding.yemekDetayiAd.text = yemekAdi
                            binding.yemekDetayiTuru.text="Yemeğin çeşidi:"+" "+yemekTuru
                            binding.yemekDetayiMalzeme.text = yemekMalzemesi
                            binding.yemekDetayiTarif.text = yemekTarifi


                            binding.yemekDetayiResim.gorselYukle(yemekGorseli)


                        }


                    }
                }
            }



        }



    }







}