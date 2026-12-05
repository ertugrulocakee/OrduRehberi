package com.ocak.adminapp.view

import com.ocak.adminapp.util.TemelActivity

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.google.firebase.firestore.FirebaseFirestore
import com.ocak.adminapp.R

import com.ocak.adminapp.adapter.TarimUrunuListesiAdapter

import com.ocak.adminapp.model.TarimUrunu

import java.util.ArrayList
import com.ocak.adminapp.databinding.ActivityTarimListesiBinding

class TarimUrunuListesiActivity : TemelActivity() {

    private lateinit var binding: ActivityTarimListesiBinding


    var tarimUrunuListesi = ArrayList<TarimUrunu>()

    private lateinit var database : FirebaseFirestore
    private  lateinit var recyclerAdapter: TarimUrunuListesiAdapter






    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTarimListesiBinding.inflate(layoutInflater)
        setContentView(binding.root)


        database = FirebaseFirestore.getInstance()

        verileriAl()


        val layoutManager = LinearLayoutManager(this)
        binding.recyclerViewTarimUrunleri.layoutManager = layoutManager
        recyclerAdapter = TarimUrunuListesiAdapter(tarimUrunuListesi)
        binding.recyclerViewTarimUrunleri.adapter = recyclerAdapter


        binding.swipeRefreshLayout9.setOnRefreshListener(SwipeRefreshLayout.OnRefreshListener {

            verileriAl()

            binding.swipeRefreshLayout9.isRefreshing = false

        })


    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {

        val menuInflater = menuInflater
        menuInflater.inflate(R.menu.tarimurunu_ekle,menu)

        return super.onCreateOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {

        if(item.itemId == R.id.tarimUrunEkle){

            val intent = Intent(this, TarimUrunuOlusturActivity::class.java)
            startActivity(intent)

        }


        return super.onOptionsItemSelected(item)
    }


    fun verileriAl(){


        database.collection("TarimUrunleri").addSnapshotListener { snapshot, exception ->

            if(exception != null ){
                Toast.makeText(this,exception.localizedMessage, Toast.LENGTH_LONG).show()
            }else{

                if(snapshot != null){

                    if(snapshot.isEmpty == false){

                        val documents = snapshot.documents

                        tarimUrunuListesi.clear()

                        for ( document in documents){


                            val tur = document.getString("tarimurunuturu").orEmpty()
                            val gorsel = document.getString("tarimurunugorseli").orEmpty()
                            val tarimUrunuId =document.id

                            val indirilen = TarimUrunu(tur,gorsel,tarimUrunuId)

                            tarimUrunuListesi.add(indirilen)


                        }

                        recyclerAdapter.notifyDataSetChanged()


                    }

                }


            }

        }


    }






}