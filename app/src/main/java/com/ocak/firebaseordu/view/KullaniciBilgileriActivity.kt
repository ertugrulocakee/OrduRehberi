package com.ocak.firebaseordu.view

import android.graphics.Bitmap
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import com.google.firebase.auth.FirebaseAuth
import com.ocak.firebaseordu.R
import com.squareup.picasso.Picasso
import com.ocak.firebaseordu.databinding.ActivityChangePictureBinding

class KullaniciBilgileriActivity : AppCompatActivity() {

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


                binding.kullaniciadigoster.text = name
                binding.kullaniciemailgoster.text = "E-mail: ${email}"

                Picasso.get().load(photoUrl).into(binding.profilresmigoster)





            }


        }

    }






}