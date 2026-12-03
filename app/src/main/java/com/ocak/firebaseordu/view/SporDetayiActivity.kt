package com.ocak.firebaseordu.view

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Toast
import com.google.firebase.firestore.FirebaseFirestore
import com.ocak.firebaseordu.R
import com.squareup.picasso.Picasso
import com.ocak.firebaseordu.databinding.ActivitySporDetayiBinding

class SporDetayiActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySporDetayiBinding


    var secilenSpor = ""
    var sporId = ""

    private lateinit var database: FirebaseFirestore




    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySporDetayiBinding.inflate(layoutInflater)
        setContentView(binding.root)

        database = FirebaseFirestore.getInstance()

        val intent = getIntent()
        secilenSpor = intent.getStringExtra("ad").toString()
        sporId= intent.getStringExtra("id").toString()


        verileriAl()


    }

    fun verileriAl() {



        database.collection("Spor").whereEqualTo("sporadi",secilenSpor).addSnapshotListener { snapshot, exception ->

            if (exception != null){

                Toast.makeText(this,exception.localizedMessage, Toast.LENGTH_LONG).show()

            }else{

                if (snapshot != null){

                    if(snapshot.isEmpty == false){


                        val documents = snapshot.documents

                        for( document in documents){

                            val sporAdi = document.get("sporadi") as String
                            val sporGorseli = document.get("sporgorseli") as String
                            val sporTuru = document.get("sporturu") as String
                            val sporAlani = document.get("sporAlani") as String
                            val sporAciklama = document.get("sporAciklama") as String

                            binding.sporDetayiAd.text = sporAdi
                            binding.sporDetayiTuru.text = sporTuru
                            binding.sporDetayiAlan.text = "İlgilenilen spor dalı:"+" "+sporAlani
                            binding.sporDetayiAciklama.text = sporAciklama


                            Picasso.get().load(sporGorseli).into(binding.sporDetayiResim)


                        }


                    }
                }
            }



        }



    }





}