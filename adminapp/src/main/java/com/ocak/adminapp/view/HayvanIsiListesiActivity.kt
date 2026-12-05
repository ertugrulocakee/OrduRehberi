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
import com.ocak.adminapp.adapter.HayvanListesiAdapter
import com.ocak.adminapp.model.Hayvan
import java.util.*
import com.ocak.adminapp.databinding.ActivityHayvanListesiBinding

class HayvanIsiListesiActivity : TemelActivity() {

    private lateinit var binding: ActivityHayvanListesiBinding



    var hayvanListesi = ArrayList<Hayvan>()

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
        binding.recyclerViewHayvanlar.adapter = recyclerAdapter


        binding.swipeRefreshLayout8.setOnRefreshListener(SwipeRefreshLayout.OnRefreshListener {

            verileriAl()

            binding.swipeRefreshLayout8.isRefreshing = false

        })


    }



    override fun onCreateOptionsMenu(menu: Menu?): Boolean {

        val menuInflater = menuInflater
        menuInflater.inflate(R.menu.hayvan_ekle,menu)

        return super.onCreateOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {

        if(item.itemId == R.id.hayvanEkle){

            val intent = Intent(this, HayvanIsiOlusturActivity::class.java)
            startActivity(intent)

        }


        return super.onOptionsItemSelected(item)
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

                        recyclerAdapter.notifyDataSetChanged()


                    }

                }


            }

        }


    }




}