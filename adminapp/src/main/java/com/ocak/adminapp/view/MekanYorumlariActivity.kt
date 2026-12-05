package com.ocak.adminapp.view

import com.ocak.adminapp.util.TemelActivity

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.ocak.adminapp.R

import com.ocak.adminapp.adapter.MekanYorumlariAdapter

import com.ocak.adminapp.model.MekanYorumlari
import com.ocak.adminapp.databinding.ActivityMekanYorumlariBinding


class MekanYorumlariActivity : TemelActivity() {

    private lateinit var binding: ActivityMekanYorumlariBinding

    var mekanYorumlariListesi = ArrayList<MekanYorumlari>()
    private lateinit var database : FirebaseFirestore
    private  lateinit var recyclerAdapter: MekanYorumlariAdapter
    var mekanDokumanId= ""


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMekanYorumlariBinding.inflate(layoutInflater)
        setContentView(binding.root)


        database = FirebaseFirestore.getInstance()

        mekanDokumanId = intent.getStringExtra("mekanId").toString()


        verileriAl()


        val layoutManager = LinearLayoutManager(this)
        binding.recyclerViewMekanYorumlari.layoutManager = layoutManager
        recyclerAdapter = MekanYorumlariAdapter(mekanYorumlariListesi)
        binding.recyclerViewMekanYorumlari.adapter = recyclerAdapter





    }

    fun verileriAl(){
        database.collection("GeziMekanlari").document(mekanDokumanId).collection("MekanYorumlari").orderBy("tarih", Query.Direction.DESCENDING).addSnapshotListener { snapshot, exception ->

            if(exception != null ){
                Toast.makeText(this,exception.localizedMessage, Toast.LENGTH_LONG).show()
            }else{

                if(snapshot != null){

                    if(snapshot.isEmpty == false){

                        val documents = snapshot.documents

                        mekanYorumlariListesi.clear()

                        for ( document in documents){


                            val kullaniciAdi = document.getString("yorumuYapanKullanici").orEmpty()
                            val kullaniciYorum = document.getString("mekanYorumu").orEmpty()
                            val mekanPuani = document.getString("mekanPuan").orEmpty()
                            val mekanYorumId =document.id

                            val puan ="Puanım:"+" "+mekanPuani

                            val indirilen = MekanYorumlari(kullaniciAdi,kullaniciYorum,puan,mekanDokumanId,mekanYorumId)

                            mekanYorumlariListesi.add(indirilen)


                        }

                        recyclerAdapter.notifyDataSetChanged()


                    }

                }


            }


        }

    }

}