package com.ocak.firebaseordu.view

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.google.firebase.firestore.FirebaseFirestore
import com.ocak.firebaseordu.R
import com.ocak.firebaseordu.adapter.SanayiListesiAdapter
import com.ocak.firebaseordu.model.Sanayi
import com.ocak.firebaseordu.databinding.ActivitySanayiListesiBinding

class SanayiListesiActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySanayiListesiBinding

    var sanayiListesi = ArrayList<Sanayi>()

    private lateinit var database : FirebaseFirestore
    private  lateinit var recyclerAdapter: SanayiListesiAdapter




    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySanayiListesiBinding.inflate(layoutInflater)
        setContentView(binding.root)

        database= FirebaseFirestore.getInstance()

        verileriAl()


        val layoutManager = LinearLayoutManager(this)
        binding.recyclerViewSanayiListesi.layoutManager = layoutManager
        recyclerAdapter = SanayiListesiAdapter(sanayiListesi)
        binding.recyclerViewSanayiListesi.adapter = recyclerAdapter


        binding.swipeRefreshLayout13.setOnRefreshListener(SwipeRefreshLayout.OnRefreshListener {

            verileriAl()

            binding.swipeRefreshLayout13.isRefreshing = false

        })



    }


    fun verileriAl(){


        database.collection("SanayiFirmalari").addSnapshotListener { snapshot, exception ->

            if(exception != null ){
                Toast.makeText(this,exception.localizedMessage, Toast.LENGTH_LONG).show()
            }else{

                if(snapshot != null){

                    if(snapshot.isEmpty == false){

                        val documents = snapshot.documents

                        sanayiListesi.clear()

                        for ( document in documents){


                            val name = document.get("sanayiad") as String
                            val gorsel = document.get("sanayigorsel") as String
                            val sanayiId =document.id

                            val indirilen = Sanayi(name,gorsel,sanayiId)

                            sanayiListesi.add(indirilen)


                        }

                        recyclerAdapter.notifyDataSetChanged()


                    }

                }


            }

        }


    }




}