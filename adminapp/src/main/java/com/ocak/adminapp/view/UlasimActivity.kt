package com.ocak.adminapp.view

import com.ocak.adminapp.util.TemelActivity

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import com.google.firebase.firestore.FirebaseFirestore
import com.ocak.adminapp.R
import com.squareup.picasso.Picasso
import com.ocak.adminapp.databinding.ActivityUlasimBinding

class UlasimActivity : TemelActivity() {

    private lateinit var binding: ActivityUlasimBinding

    private val dokuman = "N06fB0gksEIAZuEPSf8d"

    private lateinit var database: FirebaseFirestore


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityUlasimBinding.inflate(layoutInflater)
        setContentView(binding.root)


        database = FirebaseFirestore.getInstance()

        verileriAl()



    }


    override fun onCreateOptionsMenu(menu: Menu?): Boolean {

        val menuInflater = menuInflater
        menuInflater.inflate(R.menu.ulasim_guncelle,menu)

        return super.onCreateOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {

        if(item.itemId == R.id.ulasimGuncelle){

            val intent = Intent(this, UlasimOlusturGuncelleActivity::class.java)
            startActivity(intent)

        }


        return super.onOptionsItemSelected(item)
    }


    fun verileriAl(){


        database.collection("Ulasim").document(dokuman).addSnapshotListener { snapshot, exception ->

            if (exception != null){

                Toast.makeText(this,exception.localizedMessage, Toast.LENGTH_LONG).show()

            }else{

                if (snapshot != null){


                     val nasilGidilirYazisi = snapshot.getString("ulasimyazisi")
                     val nasilGidilirGorseli =snapshot.getString("ulasimgorseli")


                    binding.orduNasilGidilirText.text = nasilGidilirYazisi
                    Picasso.get().load(nasilGidilirGorseli).into(binding.orduNasilGidilirResim)


                }


                    }
                }
            }


    fun ulasimIstasyonlarinaBak(view: View){

        val intent = Intent(this,IstasyonListesiActivity::class.java)
        this.startActivity(intent)


    }


}