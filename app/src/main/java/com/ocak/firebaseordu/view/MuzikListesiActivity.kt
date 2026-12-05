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
import com.ocak.firebaseordu.adapter.MuzikListesiAdapter
import com.ocak.firebaseordu.model.Muzik
import com.ocak.firebaseordu.databinding.ActivityMuzikListesiBinding
import com.ocak.firebaseordu.util.ListeAramasi

class MuzikListesiActivity : TemelActivity() {

    private lateinit var binding: ActivityMuzikListesiBinding


    var muzikListesi = ArrayList<Muzik>()
    private lateinit var arama: ListeAramasi<Muzik>

    private lateinit var database : FirebaseFirestore
    private  lateinit var recyclerAdapter: MuzikListesiAdapter


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMuzikListesiBinding.inflate(layoutInflater)
        setContentView(binding.root)


        database= FirebaseFirestore.getInstance()

        verileriAl()


        val layoutManager = LinearLayoutManager(this)
        binding.recyclerViewMuzik.layoutManager = layoutManager
        recyclerAdapter = MuzikListesiAdapter(muzikListesi)
        arama = ListeAramasi(muzikListesi, recyclerAdapter) { it.muzikAdi }
        arama.puanlariBagla(this, "Muzik") { it.muzikId }
        binding.recyclerViewMuzik.adapter = recyclerAdapter


        binding.swipeRefreshLayout7.setOnRefreshListener(SwipeRefreshLayout.OnRefreshListener {

            verileriAl()

            binding.swipeRefreshLayout7.isRefreshing = false

        })


    }


    fun verileriAl(){


        database.collection("Muzik").addSnapshotListener { snapshot, exception ->

            if(exception != null ){
                Toast.makeText(this,exception.localizedMessage, Toast.LENGTH_LONG).show()
            }else{

                if(snapshot != null){

                    if(snapshot.isEmpty == false){

                        val documents = snapshot.documents

                        muzikListesi.clear()

                        for ( document in documents){


                            val name = document.getString("muzikadi").orEmpty()
                            val muzikId =document.id

                            val indirilen = Muzik(name,muzikId)

                            muzikListesi.add(indirilen)


                        }

                        arama.veriGuncellendi()


                    }

                }


            }

        }


    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        arama.menuyeEkle(menu, menuInflater, "Türkü / müzik ara…")
        return true
    }
}
