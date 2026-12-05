package com.ocak.firebaseordu.ui.katalog

import com.ocak.firebaseordu.ui.ortak.gorselYukle

import com.ocak.firebaseordu.ui.degerlendirme.YorumBolumuFragment
import com.ocak.firebaseordu.ui.ortak.TemelActivity
import com.ocak.firebaseordu.ui.ortak.WebActivity
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.widget.Toast
import com.google.firebase.firestore.FirebaseFirestore
import com.squareup.picasso.Picasso
import com.ocak.firebaseordu.databinding.ActivityMedyaDetayiBinding

class MedyaDetayiActivity : TemelActivity() {

    private lateinit var binding: ActivityMedyaDetayiBinding

    var secilenMedya = ""
    var medyaId = ""
    var medyaWeb=""
    var medyaTuru=""

    private lateinit var database: FirebaseFirestore



    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMedyaDetayiBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.medyaDetayiFrekans.visibility = View.GONE

        database = FirebaseFirestore.getInstance()

        val intent = getIntent()

        secilenMedya = intent.getStringExtra("ad").toString()
        medyaId= intent.getStringExtra("id").toString()
        YorumBolumuFragment.ekle(this, savedInstanceState, "Medyalar", "medyaadi", secilenMedya, medyaId.takeUnless { it.isBlank() || it == "null" })


        verileriAl()




    }

    fun verileriAl() {



        database.collection("Medyalar").whereEqualTo("medyaadi",secilenMedya).addSnapshotListener { snapshot, exception ->

            if (exception != null){

                Toast.makeText(this,exception.localizedMessage, Toast.LENGTH_LONG).show()

            }else{

                if (snapshot != null){

                    if(snapshot.isEmpty == false){


                        val documents = snapshot.documents

                        for( document in documents){


                            val medyaGorseli = document.getString("medyagorseli").orEmpty()
                            medyaTuru = document.getString("medyaturu").orEmpty()
                            val medyaAdi = document.getString("medyaadi").orEmpty()
                            val medyaFrekans=  document.getString("medyafrekans").orEmpty()
                            val medyaAciklama = document.getString("medyaaciklama").orEmpty()
                            medyaWeb= document.getString("medyaweb").orEmpty()

                            if (medyaTuru == "Televizyon" || medyaTuru == "Radyo")
                            {
                                binding.medyaDetayiFrekans.visibility = View.VISIBLE
                            }


                            binding.medyaDetayiTuru.text="Medyanın türü:"+" "+medyaTuru
                            binding.medyaDetayiAd.text=medyaAdi
                            binding.medyaDetayiFrekans.text="$medyaAdi"+" "+medyaFrekans
                            binding.medyaDetayiAciklama.text=medyaAciklama

                            binding.medyaDetayiResim.gorselYukle(medyaGorseli)


                        }


                    }
                }
            }



        }

    }


    fun medyaWebeGit(view: View){

        val intent = Intent(this,WebActivity::class.java)
        intent.putExtra("web",medyaWeb)
        startActivity(intent)


    }





}