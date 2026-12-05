package com.ocak.firebaseordu.view

import com.ocak.firebaseordu.util.TemelActivity

import android.graphics.Bitmap
import com.ocak.firebaseordu.util.gorselYukle
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import com.google.firebase.auth.FirebaseAuth
import com.ocak.firebaseordu.R
import com.squareup.picasso.Picasso
import com.ocak.firebaseordu.databinding.ActivityChangePictureBinding

class KullaniciBilgileriActivity : TemelActivity() {

    private lateinit var binding: ActivityChangePictureBinding


    var secilenBitmap : Bitmap? =null


    private lateinit var auth : FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChangePictureBinding.inflate(layoutInflater)
        setContentView(binding.root)


        auth = FirebaseAuth.getInstance()



        val guncelKullanici = auth.currentUser
        guncelKullanici?.let {
            for (profile in it.providerData) {

                val name = profile.displayName
                val email = profile.email
                val photoUrl = profile.photoUrl


                if (!name.isNullOrBlank()) binding.kullaniciadigoster.text = name
                if (!email.isNullOrBlank()) binding.kullaniciemailgoster.text = email

                if (photoUrl != null) {
                    binding.profilresmigoster.setPadding(0, 0, 0, 0)
                    binding.profilresmigoster.imageTintList = null
                    binding.profilresmigoster.gorselYukle(photoUrl.toString())
                }





            }


        }

    }






}