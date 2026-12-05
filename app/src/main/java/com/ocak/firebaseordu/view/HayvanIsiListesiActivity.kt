package com.ocak.firebaseordu.view

import com.ocak.firebaseordu.util.TemelActivity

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
import com.ocak.firebaseordu.adapter.HayvanListesiAdapter
import com.ocak.firebaseordu.model.Hayvan
import java.util.ArrayList
import com.ocak.firebaseordu.databinding.ActivityHayvanListesiBinding
import com.ocak.firebaseordu.util.ListeAramasi

class HayvanIsiListesiActivity : TemelActivity() {

    private lateinit var binding: ActivityHayvanListesiBinding



    var hayvanListesi = ArrayList<Hayvan>()
    private lateinit var arama: ListeAramasi<Hayvan>

    private lateinit var database : FirebaseFirestore
    private  lateinit var recyclerAdapter: HayvanListesiAdapter


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHayvanListesiBinding.inflate(layoutInflater)
        setContentView(binding.root)


        database = FirebaseFirestore.getInstance()

        verileriAl()


        val layoutManager = LinearLayoutManager(this)
        binding.recyclerViewHayvanlar.layoutManager = layoutManager
        recyclerAdapter = HayvanListesiAdapter(hayvanListesi)
        arama = ListeAramasi(hayvanListesi, recyclerAdapter) { it.hayvanTuru }
        arama.puanlariBagla(this, "Hayvanlar") { it.hayvanId }
        binding.recyclerViewHayvanlar.adapter = recyclerAdapter


        binding.swipeRefreshLayout8.setOnRefreshListener(SwipeRefreshLayout.OnRefreshListener {

            verileriAl()

            binding.swipeRefreshLayout8.isRefreshing = false

        })


    }


    fun verileriAl(){


        database.collection("Hayvanlar").addSnapshotListener { snapshot, exception ->

            if(exception != null ){
                Toast.makeText(this,exception.localizedMessage, Toast.LENGTH_LONG).show()
            }else{

                if(snapshot != null){

                    if(snapshot.isEmpty == false){

                        val documents = snapshot.documents

                        hayvanListesi.clear()

                        for ( document in documents){


                            val tur = document.getString("hayvanturu").orEmpty()
                            val gorsel = document.getString("hayvangorseli").orEmpty()
                            val hayvanId =document.id

                            val indirilen = Hayvan(tur,gorsel,hayvanId)

                            hayvanListesi.add(indirilen)


                        }

                        arama.veriGuncellendi()


                    }

                }


            }

        }


    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        arama.menuyeEkle(menu, menuInflater, "Hayvan türü ara…")
        return true
    }
}
