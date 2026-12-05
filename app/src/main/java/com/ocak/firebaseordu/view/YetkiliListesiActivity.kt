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
import com.ocak.firebaseordu.adapter.YetkiliListesiAdapter
import com.ocak.firebaseordu.model.Yetkili
import com.ocak.firebaseordu.databinding.ActivityYetkiliListesiBinding
import com.ocak.firebaseordu.util.ListeAramasi

class YetkiliListesiActivity : TemelActivity() {

    private lateinit var binding: ActivityYetkiliListesiBinding

    var yetkiliListesi = ArrayList<Yetkili>()
    private lateinit var arama: ListeAramasi<Yetkili>

    private lateinit var database : FirebaseFirestore
    private  lateinit var recyclerAdapter: YetkiliListesiAdapter



    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityYetkiliListesiBinding.inflate(layoutInflater)
        setContentView(binding.root)

        database= FirebaseFirestore.getInstance()

        verileriAl()


        val layoutManager = LinearLayoutManager(this)
        binding.recyclerViewYetkili.layoutManager = layoutManager
        recyclerAdapter = YetkiliListesiAdapter(yetkiliListesi)
        arama = ListeAramasi(yetkiliListesi, recyclerAdapter) { it.yetkiliAdi }
        arama.puanlariBagla(this, "Yetkililer") { it.yetkiliId }
        binding.recyclerViewYetkili.adapter = recyclerAdapter


        binding.swipeRefreshLayout12.setOnRefreshListener(SwipeRefreshLayout.OnRefreshListener {

            verileriAl()

            binding.swipeRefreshLayout12.isRefreshing = false

        })


    }

    fun verileriAl(){


        database.collection("Yetkililer").addSnapshotListener { snapshot, exception ->

            if(exception != null ){
                Toast.makeText(this,exception.localizedMessage, Toast.LENGTH_LONG).show()
            }else{

                if(snapshot != null){

                    if(snapshot.isEmpty == false){

                        val documents = snapshot.documents

                        yetkiliListesi.clear()

                        for ( document in documents){


                            val name = document.getString("yetkiliadi").orEmpty()
                            val gorsel = document.getString("yetkiligorseli").orEmpty()
                            val yetkiliId =document.id

                            val indirilen = Yetkili(name,gorsel,yetkiliId)

                            yetkiliListesi.add(indirilen)


                        }

                        arama.veriGuncellendi()


                    }

                }


            }

        }


    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        arama.menuyeEkle(menu, menuInflater, "Yetkili ara…")
        return true
    }
}
