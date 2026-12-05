package com.ocak.adminapp.view

import com.ocak.adminapp.util.TemelActivity

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Toast
import com.google.firebase.firestore.FirebaseFirestore
import com.ocak.adminapp.R
import com.squareup.picasso.Picasso
import com.ocak.adminapp.databinding.ActivitySporDetayiBinding


class SporDetayiActivity : TemelActivity() {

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

                            val sporAdi = document.getString("sporadi").orEmpty()
                            val sporGorseli = document.getString("sporgorseli").orEmpty()
                            val sporTuru = document.getString("sporturu").orEmpty()
                            val sporAlani = document.getString("sporAlani").orEmpty()
                            val sporAciklama = document.getString("sporAciklama").orEmpty()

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