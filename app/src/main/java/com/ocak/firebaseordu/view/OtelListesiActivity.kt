package com.ocak.firebaseordu.view

import com.ocak.firebaseordu.util.TemelActivity

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.google.firebase.firestore.FirebaseFirestore
import com.ocak.firebaseordu.R
import com.ocak.firebaseordu.adapter.OtelAdapter
import com.ocak.firebaseordu.model.Otel
import com.ocak.firebaseordu.databinding.ActivityOtelListesiBinding
import com.ocak.firebaseordu.util.ListeAramasi
import android.view.Menu

class OtelListesiActivity : TemelActivity() {

    private lateinit var binding: ActivityOtelListesiBinding


    var otelListesi = ArrayList<Otel>()
    private lateinit var arama: ListeAramasi<Otel>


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
        arama = ListeAramasi(otelListesi, recyclerAdapter) { it.otelAdi }
        binding.recyclerViewOtelListesi.adapter = recyclerAdapter


        binding.swipeRefreshLayout5.setOnRefreshListener(SwipeRefreshLayout.OnRefreshListener {

            verileriAl()

            binding.swipeRefreshLayout5.isRefreshing = false

        })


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

                        arama.veriGuncellendi()


                    }

                }


            }

        }


    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        arama.menuyeEkle(menu, menuInflater, "Otel ara…")
        return true
    }
}
