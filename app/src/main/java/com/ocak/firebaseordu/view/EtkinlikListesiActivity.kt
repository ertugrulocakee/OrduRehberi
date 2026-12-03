package com.ocak.firebaseordu.view

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.google.firebase.firestore.FirebaseFirestore
import com.ocak.firebaseordu.R
import com.ocak.firebaseordu.adapter.EtkinlikListesiAdapter
import com.ocak.firebaseordu.model.Etkinlik
import com.ocak.firebaseordu.databinding.ActivityKulturelSanatListesiBinding

class EtkinlikListesiActivity : AppCompatActivity() {

    private lateinit var binding: ActivityKulturelSanatListesiBinding

    var etkinlikListesi = ArrayList<Etkinlik>()

    private lateinit var database : FirebaseFirestore
    private  lateinit var recyclerAdapter: EtkinlikListesiAdapter




    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityKulturelSanatListesiBinding.inflate(layoutInflater)
        setContentView(binding.root)

        database= FirebaseFirestore.getInstance()

        verileriAl()


        val layoutManager = LinearLayoutManager(this)
        binding.recyclerViewKulturelSanat.layoutManager = layoutManager
        recyclerAdapter = EtkinlikListesiAdapter(etkinlikListesi)
        binding.recyclerViewKulturelSanat.adapter = recyclerAdapter


        binding.swipeRefreshLayout14.setOnRefreshListener(SwipeRefreshLayout.OnRefreshListener {

            verileriAl()

            binding.swipeRefreshLayout14.isRefreshing = false

        })





    }


    fun verileriAl(){


        database.collection("KulturSanatEtkinlikleri").addSnapshotListener { snapshot, exception ->

            if(exception != null ){
                Toast.makeText(this,exception.localizedMessage, Toast.LENGTH_LONG).show()
            }else{

                if(snapshot != null){

                    if(snapshot.isEmpty == false){

                        val documents = snapshot.documents

                        etkinlikListesi.clear()

                        for ( document in documents){


                            val name = document.get("etkinlikad") as String
                            val gorsel = document.get("etkinlikgorsel") as String
                            val etkinlikId =document.id

                            val indirilen =Etkinlik(name,gorsel,etkinlikId)

                            etkinlikListesi.add(indirilen)


                        }

                        recyclerAdapter.notifyDataSetChanged()


                    }

                }


            }

        }


    }


}