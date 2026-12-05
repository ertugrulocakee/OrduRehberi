package com.ocak.adminapp.view

import com.ocak.adminapp.util.TemelActivity

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.google.firebase.firestore.FirebaseFirestore
import com.ocak.adminapp.adapter.GeziKitabiAdapter
import com.ocak.adminapp.R
import com.ocak.adminapp.model.GeziKitabi
import com.ocak.adminapp.databinding.ActivityGeziKitabiBinding

class GeziKitabiActivity : TemelActivity() {

    private lateinit var binding: ActivityGeziKitabiBinding

    var geziKitabiDizisi = ArrayList<GeziKitabi>()

    private lateinit var database : FirebaseFirestore
    private  lateinit var recyclerAdapter: GeziKitabiAdapter


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityGeziKitabiBinding.inflate(layoutInflater)
        setContentView(binding.root)

        database= FirebaseFirestore.getInstance()

        verileriAl()


        val layoutManager = LinearLayoutManager(this)
        binding.recyclerViewGezi.layoutManager = layoutManager
        recyclerAdapter = GeziKitabiAdapter(geziKitabiDizisi)
        binding.recyclerViewGezi.adapter = recyclerAdapter


        binding.swipeRefreshLayout3.setOnRefreshListener(SwipeRefreshLayout.OnRefreshListener {


            verileriAl()

            binding.swipeRefreshLayout3.isRefreshing = false

        })


    }


    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        val menuInflater = MenuInflater(this)
        menuInflater.inflate(R.menu.gezi_mekani_ekle,menu)


        return super.onCreateOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {

        if (item.itemId == R.id.gezi_Mekani_Ekle){

            val intent = Intent(this, GeziMekaniOlusturActivity::class.java)
            this.startActivity(intent)

        }



        return super.onOptionsItemSelected(item)
    }

    fun verileriAl(){


        database.collection("GeziMekanlari").addSnapshotListener { snapshot, exception ->

            if(exception != null ){
                Toast.makeText(this,exception.localizedMessage, Toast.LENGTH_LONG).show()
            }else{

                if(snapshot != null){

                    if(snapshot.isEmpty == false){

                        val documents = snapshot.documents

                        geziKitabiDizisi.clear()

                        for ( document in documents){


                            val name = document.getString("mekanAd").orEmpty()
                            val gorsel = document.getString("mekanGorseli").orEmpty()
                            val mekanId = document.id


                            val indirilen = GeziKitabi(name,gorsel,mekanId)

                            geziKitabiDizisi.add(indirilen)


                        }

                        recyclerAdapter.notifyDataSetChanged()


                    }

                }


            }

        }


    }


}