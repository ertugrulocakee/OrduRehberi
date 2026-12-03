package com.ocak.firebaseordu.view

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.widget.Toast
import com.google.firebase.firestore.FirebaseFirestore
import com.ocak.firebaseordu.R
import com.squareup.picasso.Picasso
import com.ocak.firebaseordu.databinding.ActivityMedyaDetayiBinding

class MedyaDetayiActivity : AppCompatActivity() {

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


                            val medyaGorseli = document.get("medyagorseli") as String
                            medyaTuru = document.get("medyaturu") as String
                            val medyaAdi = document.get("medyaadi") as String
                            val medyaFrekans=  document.get("medyafrekans") as String
                            val medyaAciklama = document.get("medyaaciklama") as String
                            medyaWeb= document.get("medyaweb") as String

                            if (medyaTuru == "Televizyon" || medyaTuru == "Radyo")
                            {
                                binding.medyaDetayiFrekans.visibility = View.VISIBLE
                            }


                            binding.medyaDetayiTuru.text="Medyanın türü:"+" "+medyaTuru
                            binding.medyaDetayiAd.text=medyaAdi
                            binding.medyaDetayiFrekans.text="$medyaAdi"+" "+medyaFrekans
                            binding.medyaDetayiAciklama.text=medyaAciklama

                            Picasso.get().load(medyaGorseli).into(binding.medyaDetayiResim)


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