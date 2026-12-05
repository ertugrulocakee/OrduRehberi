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
import com.ocak.firebaseordu.adapter.SporListesiAdapter
import com.ocak.firebaseordu.model.Spor
import com.ocak.firebaseordu.databinding.ActivitySporListesiBinding
import com.ocak.firebaseordu.util.ListeAramasi

class SporListesiActivity : TemelActivity() {

    private lateinit var binding: ActivitySporListesiBinding

    var sporListesi = ArrayList<Spor>()
    private lateinit var arama: ListeAramasi<Spor>

    private lateinit var database : FirebaseFirestore
    private  lateinit var recyclerAdapter: SporListesiAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySporListesiBinding.inflate(layoutInflater)
        setContentView(binding.root)

        database= FirebaseFirestore.getInstance()

        verileriAl()


        val layoutManager = LinearLayoutManager(this)
        binding.recyclerViewSporListesi.layoutManager = layoutManager
        recyclerAdapter = SporListesiAdapter(sporListesi)
        arama = ListeAramasi(sporListesi, recyclerAdapter) { it.sporAdi }
        arama.puanlariBagla(this, "Spor") { it.sporId }
        binding.recyclerViewSporListesi.adapter = recyclerAdapter


        binding.swipeRefreshLayout11.setOnRefreshListener(SwipeRefreshLayout.OnRefreshListener {

            verileriAl()

            binding.swipeRefreshLayout11.isRefreshing = false

        })


    }


    fun verileriAl(){


        database.collection("Spor").addSnapshotListener { snapshot, exception ->

            if(exception != null ){
                Toast.makeText(this,exception.localizedMessage, Toast.LENGTH_LONG).show()
            }else{

                if(snapshot != null){

                    if(snapshot.isEmpty == false){

                        val documents = snapshot.documents

                        sporListesi.clear()

                        for ( document in documents){


                            val name = document.getString("sporadi").orEmpty()
                            val gorsel = document.getString("sporgorseli").orEmpty()
                            val sporId =document.id

                            val indirilen = Spor(name,gorsel,sporId)

                            sporListesi.add(indirilen)


                        }

                        arama.veriGuncellendi()


                    }

                }


            }

        }


    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        arama.menuyeEkle(menu, menuInflater, "Spor ara…")
        return true
    }
}
