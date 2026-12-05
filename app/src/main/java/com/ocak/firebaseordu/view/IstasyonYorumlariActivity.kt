package com.ocak.firebaseordu.view

import com.ocak.firebaseordu.util.TemelActivity

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.ocak.firebaseordu.R
import com.ocak.firebaseordu.adapter.IstasyonYorumlariAdapter
import com.ocak.firebaseordu.model.IstasyonYorumlari
import com.ocak.firebaseordu.databinding.ActivityIstasyonYorumlariBinding

class IstasyonYorumlariActivity : TemelActivity() {

    private lateinit var binding: ActivityIstasyonYorumlariBinding

    var istasyonYorumlariListesi = ArrayList<IstasyonYorumlari>()
    private lateinit var database : FirebaseFirestore
    private  lateinit var recyclerAdapter: IstasyonYorumlariAdapter
    var istasyonDokumanId= ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityIstasyonYorumlariBinding.inflate(layoutInflater)
        setContentView(binding.root)

        database= FirebaseFirestore.getInstance()

        istasyonDokumanId = intent.getStringExtra("istasyonId").toString()

        verileriAl()


        val layoutManager = LinearLayoutManager(this)
        binding.recyclerViewIstasyonYorumlari.layoutManager = layoutManager
        recyclerAdapter = IstasyonYorumlariAdapter(istasyonYorumlariListesi)
        binding.recyclerViewIstasyonYorumlari.adapter = recyclerAdapter


    }

    fun verileriAl(){

        database.collection("Stations").document(istasyonDokumanId).collection("IstasyonYorumlari").orderBy("tarih", Query.Direction.DESCENDING).addSnapshotListener { snapshot, exception ->

            if(exception != null ){
                Toast.makeText(this,exception.localizedMessage, Toast.LENGTH_LONG).show()
            }else{

                if(snapshot != null){

                    if(snapshot.isEmpty == false){

                        val documents = snapshot.documents

                        istasyonYorumlariListesi.clear()

                        for ( document in documents){


                            val kullaniciAdi = document.getString("yorumuYapanKullanici").orEmpty()
                            val kullaniciYorum = document.getString("istasyonYorumu").orEmpty()
                            val istasyonPuani = document.getString("istasyonPuan").orEmpty()
                            val istasyonYorumId =document.id
                            val kullanici = document.getString("kullaniciUid").orEmpty()

                            val puan ="Puanım:"+" "+istasyonPuani

                            val indirilen = IstasyonYorumlari(kullaniciAdi,kullaniciYorum,puan,istasyonDokumanId,istasyonYorumId,kullanici)

                            istasyonYorumlariListesi.add(indirilen)


                        }

                        recyclerAdapter.notifyDataSetChanged()


                    }

                }


            }


        }

    }
}