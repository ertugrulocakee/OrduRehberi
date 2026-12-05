package com.ocak.firebaseordu.ui.seyahat

import com.ocak.firebaseordu.ui.ortak.gorselYukle

import com.ocak.firebaseordu.ui.ortak.TemelActivity
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.widget.Toast
import com.google.firebase.firestore.FirebaseFirestore
import com.squareup.picasso.Picasso
import com.ocak.firebaseordu.databinding.ActivityUlasimBinding

class UlasimActivity : TemelActivity() {

    private lateinit var binding: ActivityUlasimBinding

    val dokuman = "N06fB0gksEIAZuEPSf8d"

    private lateinit var database: FirebaseFirestore


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityUlasimBinding.inflate(layoutInflater)
        setContentView(binding.root)


        database = FirebaseFirestore.getInstance()

        verileriAl()



    }


    fun verileriAl(){


        database.collection("Ulasim").document(dokuman).addSnapshotListener { snapshot, exception ->

            if (exception != null){

                Toast.makeText(this,exception.localizedMessage, Toast.LENGTH_LONG).show()

            }else{

                if (snapshot != null){


                    val nasilGidilirYazisi = snapshot.getString("ulasimyazisi")
                    val nasilGidilirGorseli =snapshot.getString("ulasimgorseli")


                    binding.orduNasilGidilirText.text = nasilGidilirYazisi.orEmpty()
                    if (!nasilGidilirGorseli.isNullOrBlank()) {
                        binding.orduNasilGidilirResim.gorselYukle(nasilGidilirGorseli)
                    }


                }


            }
        }
    }


    fun ulasimIstasyonlarinaBak(view: View){

        val intent = Intent(this,IstasyonListesiActivity::class.java)
        this.startActivity(intent)


    }


}