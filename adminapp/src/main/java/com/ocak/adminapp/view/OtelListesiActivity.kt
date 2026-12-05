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
import com.ocak.adminapp.adapter.OtelAdapter
import com.ocak.adminapp.model.Otel
import com.ocak.adminapp.databinding.ActivityOtelListesiBinding

class OtelListesiActivity : TemelActivity() {

    private lateinit var binding: ActivityOtelListesiBinding


    var otelListesi = ArrayList<Otel>()


    private lateinit var database : FirebaseFirestore
    private  lateinit var recyclerAdapter: OtelAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOtelListesiBinding.inflate(layoutInflater)
        setContentView(binding.root)


        database= FirebaseFirestore.getInstance()

        verileriAl()

        val layoutManager = LinearLayoutManager(this)
        binding.recyclerViewOtelListesi.layoutManager = layoutManager
        recyclerAdapter = OtelAdapter(otelListesi)
        binding.recyclerViewOtelListesi.adapter = recyclerAdapter


        binding.swipeRefreshLayout5.setOnRefreshListener(SwipeRefreshLayout.OnRefreshListener {

            verileriAl()

            binding.swipeRefreshLayout5.isRefreshing = false

        })


    }



    override fun onCreateOptionsMenu(menu: Menu?): Boolean {

        val menuInflater = menuInflater
        menuInflater.inflate(R.menu.menu_otel_olustur,menu)

        return super.onCreateOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {

        if(item.itemId == R.id.otelEkle){

            val intent = Intent(this, OtelOlusturActivity::class.java)
            startActivity(intent)

        }


        return super.onOptionsItemSelected(item)
    }


    fun verileriAl(){


        database.collection("Oteller").addSnapshotListener { snapshot, exception ->

            if(exception != null ){
                Toast.makeText(this,exception.localizedMessage, Toast.LENGTH_LONG).show()
            }else{

                if(snapshot != null){

                    if(snapshot.isEmpty == false){

                        val documents = snapshot.documents

                        otelListesi.clear()

                        for ( document in documents){


                            val name = document.getString("otelAdi").orEmpty()
                            val gorsel = document.getString("otelGorseli").orEmpty()
                            val otelId =document.id

                            val indirilen = Otel(name,gorsel,otelId)

                            otelListesi.add(indirilen)


                        }

                        recyclerAdapter.notifyDataSetChanged()


                    }

                }


            }

        }


    }






}

