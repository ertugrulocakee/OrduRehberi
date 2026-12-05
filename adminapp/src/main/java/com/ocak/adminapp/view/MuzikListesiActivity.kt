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
import com.ocak.adminapp.adapter.MuzikListesiAdapter

import com.ocak.adminapp.model.Muzik
import com.ocak.adminapp.databinding.ActivityMuzikListesiBinding



class MuzikListesiActivity : TemelActivity() {

    private lateinit var binding: ActivityMuzikListesiBinding


    var muzikListesi = ArrayList<Muzik>()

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
        binding.recyclerViewMuzik.adapter = recyclerAdapter


        binding.swipeRefreshLayout7.setOnRefreshListener(SwipeRefreshLayout.OnRefreshListener {

            verileriAl()

            binding.swipeRefreshLayout7.isRefreshing = false

        })


    }


    override fun onCreateOptionsMenu(menu: Menu?): Boolean {

        val menuInflater = menuInflater
        menuInflater.inflate(R.menu.muzik_ekle,menu)

        return super.onCreateOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {

        if(item.itemId == R.id.muzikEkle){

            val intent = Intent(this, MuzikEkleActivity ::class.java)
            startActivity(intent)

        }


        return super.onOptionsItemSelected(item)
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

                        recyclerAdapter.notifyDataSetChanged()


                    }

                }


            }

        }


    }


}
