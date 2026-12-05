package com.ocak.firebaseordu.view

import com.ocak.firebaseordu.util.TemelActivity

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.ocak.firebaseordu.R
import com.ocak.firebaseordu.adapter.RestorantYorumlariAdapter
import com.ocak.firebaseordu.model.RestorantYorumlari
import com.ocak.firebaseordu.databinding.ActivityRestorantYorumlariBinding

class RestorantYorumlariActivity : TemelActivity() {

    private lateinit var binding: ActivityRestorantYorumlariBinding

    var restorantYorumlariListesi = ArrayList<RestorantYorumlari>()
    private lateinit var database : FirebaseFirestore
    private  lateinit var recyclerAdapter: RestorantYorumlariAdapter
    var restorantDokumanId= ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRestorantYorumlariBinding.inflate(layoutInflater)
        setContentView(binding.root)

        database= FirebaseFirestore.getInstance()

        restorantDokumanId = intent.getStringExtra("restorantId").toString()

        verileriAl()


        val layoutManager = LinearLayoutManager(this)
        binding.recyclerViewRestorantYorumlari.layoutManager = layoutManager
        recyclerAdapter = RestorantYorumlariAdapter(restorantYorumlariListesi)
        binding.recyclerViewRestorantYorumlari.adapter = recyclerAdapter



    }

    fun verileriAl(){

        database.collection("Restorantlar").document(restorantDokumanId).collection("RestorantYorumlari").orderBy("tarih", Query.Direction.DESCENDING).addSnapshotListener { snapshot, exception ->

            if(exception != null ){
                Toast.makeText(this,exception.localizedMessage, Toast.LENGTH_LONG).show()
            }else{

                if(snapshot != null){

                    if(snapshot.isEmpty == false){

                        val documents = snapshot.documents

                        restorantYorumlariListesi.clear()

                        for ( document in documents){


                            val kullaniciAdi = document.getString("yorumuYapanKullanici").orEmpty()
                            val kullaniciYorum = document.getString("restorantYorumu").orEmpty()
                            val restorantPuani = document.getString("restorantPuan").orEmpty()
                            val restorantYorumId =document.id
                            val kullanici = document.getString("kullaniciUid").orEmpty()

                            val puan ="Puanım:"+" "+restorantPuani

                            val indirilen = RestorantYorumlari(kullaniciAdi,kullaniciYorum,puan,restorantDokumanId,restorantYorumId,kullanici)

                            restorantYorumlariListesi.add(indirilen)


                        }

                        recyclerAdapter.notifyDataSetChanged()


                    }

                }


            }


        }

    }
}