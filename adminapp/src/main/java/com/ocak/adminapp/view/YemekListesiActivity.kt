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

import com.ocak.adminapp.adapter.YemekListesiAdapter

import com.ocak.adminapp.model.Yemek
import com.ocak.adminapp.databinding.ActivityYemekListesiBinding


class YemekListesiActivity : TemelActivity() {

    private lateinit var binding: ActivityYemekListesiBinding

    var yemekListesi = ArrayList<Yemek>()

    private lateinit var database : FirebaseFirestore
    private  lateinit var recyclerAdapter: YemekListesiAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityYemekListesiBinding.inflate(layoutInflater)
        setContentView(binding.root)

        database= FirebaseFirestore.getInstance()

        verileriAl()


        val layoutManager = LinearLayoutManager(this)
        binding.recyclerViewYemekler.layoutManager = layoutManager
        recyclerAdapter = YemekListesiAdapter(yemekListesi)
        binding.recyclerViewYemekler.adapter = recyclerAdapter


        binding.swipeRefreshLayout6.setOnRefreshListener(SwipeRefreshLayout.OnRefreshListener {

            verileriAl()

            binding.swipeRefreshLayout6.isRefreshing = false

        })

    }



    override fun onCreateOptionsMenu(menu: Menu?): Boolean {

        val menuInflater = menuInflater
        menuInflater.inflate(R.menu.yemek_ekle,menu)

        return super.onCreateOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {

        if(item.itemId == R.id.yemekEkle){

            val intent = Intent(this, YemekOlusturActivity::class.java)
            startActivity(intent)

        }


        return super.onOptionsItemSelected(item)
    }

    fun verileriAl(){


        database.collection("Yemekler").addSnapshotListener { snapshot, exception ->

            if(exception != null ){
                Toast.makeText(this,exception.localizedMessage, Toast.LENGTH_LONG).show()
            }else{

                if(snapshot != null){

                    if(snapshot.isEmpty == false){

                        val documents = snapshot.documents

                        yemekListesi.clear()

                        for ( document in documents){


                            val name = document.getString("yemekadi").orEmpty()
                            val gorsel = document.getString("yemekgorseli").orEmpty()
                            val yemekId =document.id

                            val indirilen = Yemek(name,gorsel,yemekId)

                            yemekListesi.add(indirilen)


                        }

                        recyclerAdapter.notifyDataSetChanged()


                    }

                }


            }

        }


    }

}