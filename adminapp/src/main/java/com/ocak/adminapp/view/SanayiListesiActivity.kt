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

import com.ocak.adminapp.adapter.SanayiListesiAdapter

import com.ocak.adminapp.model.Sanayi
import com.ocak.adminapp.databinding.ActivitySanayiListesiBinding


class SanayiListesiActivity : TemelActivity() {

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


    override fun onCreateOptionsMenu(menu: Menu?): Boolean {

        val menuInflater = menuInflater
        menuInflater.inflate(R.menu.sanayi_ekle,menu)

        return super.onCreateOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {

        if(item.itemId == R.id.sanayiEkle){

            val intent = Intent(this, SanayiOlusturActivity::class.java)
            startActivity(intent)

        }


        return super.onOptionsItemSelected(item)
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

                        recyclerAdapter.notifyDataSetChanged()


                    }

                }


            }

        }


    }




}