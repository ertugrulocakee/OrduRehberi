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
import com.ocak.firebaseordu.adapter.RestorantAdapter
import com.ocak.firebaseordu.model.Restorant
import com.ocak.firebaseordu.databinding.ActivityRestorantListesiBinding


class RestorantListesiActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRestorantListesiBinding

    var restorantListesi = ArrayList<Restorant>()

    private lateinit var database : FirebaseFirestore
    private  lateinit var recyclerAdapter: RestorantAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRestorantListesiBinding.inflate(layoutInflater)
        setContentView(binding.root)

        database= FirebaseFirestore.getInstance()

        verileriAl()


        val layoutManager = LinearLayoutManager(this)
        binding.recyclerViewRestorant.layoutManager = layoutManager
        recyclerAdapter = RestorantAdapter(restorantListesi)
        binding.recyclerViewRestorant.adapter = recyclerAdapter


        binding.swipeRefreshLayout4.setOnRefreshListener(SwipeRefreshLayout.OnRefreshListener {

            verileriAl()

            binding.swipeRefreshLayout4.isRefreshing = false

        })


    }

    fun verileriAl(){


        database.collection("Restorantlar").addSnapshotListener { snapshot, exception ->

            if(exception != null ){
                Toast.makeText(this,exception.localizedMessage, Toast.LENGTH_LONG).show()
            }else{

                if(snapshot != null){

                    if(snapshot.isEmpty == false){

                        val documents = snapshot.documents

                        restorantListesi.clear()

                        for ( document in documents){


                            val name = document.get("restorantAdi") as String
                            val gorsel = document.get("restorantGorseli") as String
                            val restorantId =document.id


                            val indirilen = Restorant(name,gorsel,restorantId)

                            restorantListesi.add(indirilen)


                        }

                        recyclerAdapter.notifyDataSetChanged()


                    }

                }


            }

        }


    }



}