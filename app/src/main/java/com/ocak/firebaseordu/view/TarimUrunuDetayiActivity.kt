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
import com.ocak.firebaseordu.databinding.ActivityTarimUrunuDetayiBinding

class TarimUrunuDetayiActivity : TemelActivity() {

    private lateinit var binding: ActivityTarimUrunuDetayiBinding


    var secilenTarimUrunu = ""
    var tarimUrunuId = ""

    private lateinit var database: FirebaseFirestore



    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTarimUrunuDetayiBinding.inflate(layoutInflater)
        setContentView(binding.root)

        database = FirebaseFirestore.getInstance()

        val intent = getIntent()
        secilenTarimUrunu = intent.getStringExtra("ad").toString()
        tarimUrunuId= intent.getStringExtra("id").toString()
        YorumBolumuFragment.ekle(this, savedInstanceState, "TarimUrunleri", "tarimurunuturu", secilenTarimUrunu, tarimUrunuId.takeUnless { it.isBlank() || it == "null" })


        verileriAl()



    }


    fun verileriAl() {



        database.collection("TarimUrunleri").whereEqualTo("tarimurunuturu",secilenTarimUrunu).addSnapshotListener { snapshot, exception ->

            if (exception != null){

                Toast.makeText(this,exception.localizedMessage, Toast.LENGTH_LONG).show()

            }else{

                if (snapshot != null){

                    if(snapshot.isEmpty == false){


                        val documents = snapshot.documents

                        for( document in documents){


                            val tarimUrunuGorseli = document.getString("tarimurunugorseli").orEmpty()
                            val tarimUrunuTuru = document.getString("tarimurunuturu").orEmpty()
                            val tarimUrunuBakimi = document.getString("tarimurunubakimi").orEmpty()


                            binding.tarimDetayiTuru.text="Tarım ürününün türü:"+" "+tarimUrunuTuru
                            binding.tarimDetayiBakim.text=tarimUrunuBakimi
                            binding.tarimDetayiResim.gorselYukle(tarimUrunuGorseli)


                        }


                    }
                }
            }



        }



    }


}