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

import com.ocak.adminapp.adapter.YetkiliListesiAdapter

import com.ocak.adminapp.model.Yetkili
import com.ocak.adminapp.databinding.ActivityYetkiliListesiBinding


class YetkiliListesiActivity : TemelActivity() {

    private lateinit var binding: ActivityYetkiliListesiBinding

    var yetkiliListesi = ArrayList<Yetkili>()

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
        binding.recyclerViewYetkili.adapter = recyclerAdapter


        binding.swipeRefreshLayout12.setOnRefreshListener(SwipeRefreshLayout.OnRefreshListener {

            verileriAl()

            binding.swipeRefreshLayout12.isRefreshing = false

        })


    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {

        val menuInflater = menuInflater
        menuInflater.inflate(R.menu.yetkili_ekle,menu)

        return super.onCreateOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {

        if(item.itemId == R.id.yetkiliEkle){

            val intent = Intent(this, YetkiliOlusturActivity::class.java)
            startActivity(intent)

        }


        return super.onOptionsItemSelected(item)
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

                        recyclerAdapter.notifyDataSetChanged()


                    }

                }


            }

        }


    }


}