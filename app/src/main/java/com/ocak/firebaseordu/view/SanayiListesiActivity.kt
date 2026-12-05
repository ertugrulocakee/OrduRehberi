package com.ocak.firebaseordu.view

import com.ocak.firebaseordu.util.TemelActivity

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
import com.ocak.firebaseordu.util.ListeAramasi
import android.view.Menu

class SanayiListesiActivity : TemelActivity() {

    private lateinit var binding: ActivitySanayiListesiBinding

    var sanayiListesi = ArrayList<Sanayi>()
    private lateinit var arama: ListeAramasi<Sanayi>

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
        arama = ListeAramasi(sanayiListesi, recyclerAdapter) { it.sanayiAdi }
        arama.puanlariBagla(this, "SanayiFirmalari") { it.sanayiId }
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


                            val name = document.getString("sanayiad").orEmpty()
                            val gorsel = document.getString("sanayigorsel").orEmpty()
                            val sanayiId =document.id

                            val indirilen = Sanayi(name,gorsel,sanayiId)

                            sanayiListesi.add(indirilen)


                        }

                        arama.veriGuncellendi()


                    }

                }


            }

        }


    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        arama.menuyeEkle(menu, menuInflater, "Sanayi ara…")
        return true
    }
}
