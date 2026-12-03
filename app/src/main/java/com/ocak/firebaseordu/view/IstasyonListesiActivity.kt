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
import com.ocak.firebaseordu.adapter.IstasyonAdapter
import com.ocak.firebaseordu.model.IstasyonTanitim
import com.ocak.firebaseordu.databinding.ActivityUlasimListBinding

class IstasyonListesiActivity : AppCompatActivity() {

    private lateinit var binding: ActivityUlasimListBinding

    var istasyonArray = ArrayList<IstasyonTanitim>()

    private lateinit var database : FirebaseFirestore
    private  lateinit var recyclerAdapter: IstasyonAdapter


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityUlasimListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        database= FirebaseFirestore.getInstance()

        verileriAl()


        val layoutManager = LinearLayoutManager(this)
        binding.ulasimList.layoutManager = layoutManager
        recyclerAdapter = IstasyonAdapter(istasyonArray)
        binding.ulasimList.adapter = recyclerAdapter


        binding.swipeRefreshLayout2.setOnRefreshListener(SwipeRefreshLayout.OnRefreshListener {

            verileriAl()

            binding.swipeRefreshLayout2.isRefreshing = false

        })


    }

    fun verileriAl(){


        database.collection("Stations").addSnapshotListener { snapshot, exception ->

            if(exception != null ){
                Toast.makeText(this,exception.localizedMessage, Toast.LENGTH_LONG).show()
            }else{

                if(snapshot != null){

                    if(snapshot.isEmpty == false){

                        val documents = snapshot.documents

                        istasyonArray.clear()

                        for ( document in documents){


                            val name = document.get("stationad") as String
                            val gorsel = document.get("gorselstation") as String
                            val istasyonId =document.id

                            val indirilen = IstasyonTanitim(name,gorsel,istasyonId)

                            istasyonArray.add(indirilen)


                        }

                        recyclerAdapter.notifyDataSetChanged()


                    }

                }


            }

        }


    }


}