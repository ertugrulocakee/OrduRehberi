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
import com.ocak.adminapp.adapter.EtkinlikListesiAdapter
import com.ocak.adminapp.model.Etkinlik
import com.ocak.adminapp.databinding.ActivityKulturelSanatListesiBinding

class EtkinlikListesiActivity : TemelActivity() {

    private lateinit var binding: ActivityKulturelSanatListesiBinding

    var etkinlikListesi = ArrayList<Etkinlik>()

    private lateinit var database : FirebaseFirestore
    private  lateinit var recyclerAdapter: EtkinlikListesiAdapter




    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityKulturelSanatListesiBinding.inflate(layoutInflater)
        setContentView(binding.root)

        database= FirebaseFirestore.getInstance()

        verileriAl()


        val layoutManager = LinearLayoutManager(this)
        binding.recyclerViewKulturelSanat.layoutManager = layoutManager
        recyclerAdapter = EtkinlikListesiAdapter(etkinlikListesi)
        binding.recyclerViewKulturelSanat.adapter = recyclerAdapter


        binding.swipeRefreshLayout14.setOnRefreshListener(SwipeRefreshLayout.OnRefreshListener {

            verileriAl()

            binding.swipeRefreshLayout14.isRefreshing = false

        })





    }


    override fun onCreateOptionsMenu(menu: Menu?): Boolean {

        val menuInflater = menuInflater
        menuInflater.inflate(R.menu.sanat_ekle,menu)

        return super.onCreateOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {

        if(item.itemId == R.id.sanatEkle){

            val intent = Intent(this, EtkinlikOlusturActivity::class.java)
            startActivity(intent)

        }


        return super.onOptionsItemSelected(item)
    }


    fun verileriAl(){


        database.collection("KulturSanatEtkinlikleri").addSnapshotListener { snapshot, exception ->

            if(exception != null ){
                Toast.makeText(this,exception.localizedMessage, Toast.LENGTH_LONG).show()
            }else{

                if(snapshot != null){

                    if(snapshot.isEmpty == false){

                        val documents = snapshot.documents

                        etkinlikListesi.clear()

                        for ( document in documents){


                            val name = document.getString("etkinlikad").orEmpty()
                            val gorsel = document.getString("etkinlikgorsel").orEmpty()
                            val etkinlikId =document.id

                            val indirilen =Etkinlik(name,gorsel,etkinlikId)

                            etkinlikListesi.add(indirilen)


                        }

                        recyclerAdapter.notifyDataSetChanged()


                    }

                }


            }

        }


    }


}