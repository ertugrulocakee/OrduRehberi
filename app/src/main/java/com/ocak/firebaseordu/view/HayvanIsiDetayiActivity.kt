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
import com.ocak.firebaseordu.databinding.ActivityHayvanDetayiBinding

class HayvanIsiDetayiActivity : TemelActivity() {

    private lateinit var binding: ActivityHayvanDetayiBinding

    var secilenHayvan = ""
    var hayvanId = ""

    private lateinit var database: FirebaseFirestore


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHayvanDetayiBinding.inflate(layoutInflater)
        setContentView(binding.root)

        database = FirebaseFirestore.getInstance()

        val intent = getIntent()
        secilenHayvan = intent.getStringExtra("ad").toString()
        hayvanId= intent.getStringExtra("id").toString()
        YorumBolumuFragment.ekle(this, savedInstanceState, "Hayvanlar", "hayvanturu", secilenHayvan, hayvanId.takeUnless { it.isBlank() || it == "null" })


        verileriAl()


    }

    fun verileriAl() {



        database.collection("Hayvanlar").whereEqualTo("hayvanturu",secilenHayvan).addSnapshotListener { snapshot, exception ->

            if (exception != null){

                Toast.makeText(this,exception.localizedMessage, Toast.LENGTH_LONG).show()

            }else{

                if (snapshot != null){

                    if(snapshot.isEmpty == false){


                        val documents = snapshot.documents

                        for( document in documents){


                            val hayvanGorseli = document.getString("hayvangorseli").orEmpty()
                            val hayvanTuru = document.getString("hayvanturu").orEmpty()
                            val hayvanBakimi = document.getString("hayvanbakimi").orEmpty()


                            binding.hayvanDetayiTuru.text="Hayvanın türü:"+" "+hayvanTuru
                            binding.hayvanDetayiBakim.text=hayvanBakimi
                            binding.hayvanDetayiResim.gorselYukle(hayvanGorseli)


                        }


                    }
                }
            }



        }



    }







}