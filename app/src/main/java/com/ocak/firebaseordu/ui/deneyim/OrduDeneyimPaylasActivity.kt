package com.ocak.firebaseordu.ui.deneyim

import com.ocak.firebaseordu.R
import com.ocak.firebaseordu.ui.ortak.TemelActivity
import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import android.provider.MediaStore
import android.view.View
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import java.util.*
import com.ocak.firebaseordu.databinding.ActivitySharePostBinding

class OrduDeneyimPaylasActivity : TemelActivity() {

    private lateinit var binding: ActivitySharePostBinding

    var secilenGorsel : Uri? = null
    var secilenBitmap : Bitmap? = null
    var deneyimTuru=""



    private  lateinit var  storage: FirebaseStorage
    private lateinit var  auth: FirebaseAuth
    private lateinit var  database : FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySharePostBinding.inflate(layoutInflater)
        setContentView(binding.root)

        storage = FirebaseStorage.getInstance()
        auth = FirebaseAuth.getInstance()
        database= FirebaseFirestore.getInstance()


    }

    // Android 13+ ile uyumlu sistem fotograf secici: depolama izni gerektirmez.
    private val gorselSecici =
        registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            if (uri != null) {
                secilenGorsel = uri
                secilenBitmap = runCatching {
                    if (Build.VERSION.SDK_INT >= 28) {
                        ImageDecoder.decodeBitmap(ImageDecoder.createSource(contentResolver, uri))
                    } else {
                        @Suppress("DEPRECATION")
                        MediaStore.Images.Media.getBitmap(contentResolver, uri)
                    }
                }.getOrNull()
                binding.imageViewLokasyon.setImageURI(uri)
            }
        }

    fun resimSec(view: View) {
        gorselSecici.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }


    fun paylas(view: View){


        val kullaniciYorumu = binding.yorumText.text.toString()
        val kullaniciPuani = binding.ratingBar.rating.toString()


        if (kullaniciPuani.isEmpty() == false && kullaniciYorumu.isEmpty() == false && secilenGorsel != null && deneyimTuru!="") {


            val uuid = UUID.randomUUID()
            val gorselIsmi = " ${uuid}.jpg"

            val reference = storage.reference
            val gorselReference = reference.child("images").child(gorselIsmi)


            gorselReference.putFile(secilenGorsel!!).addOnSuccessListener {
                val yuklenenGorselinReference =
                    FirebaseStorage.getInstance().reference.child("images").child(gorselIsmi)
                yuklenenGorselinReference.downloadUrl.addOnSuccessListener {

                    val downloadUri = it.toString()
                    val tarih = Timestamp.now()
                    val kullaniciadi = auth.currentUser!!.displayName
                    val kullaniciGorseli = auth.currentUser?.photoUrl.toString()
                    val kullaniciUid = auth.currentUser?.uid.toString()

                    var check = ""

                    if (binding.checkbox.isChecked) {

                        check = "Bu deneyimi tekrar yaşamak isterim."
                    } else {
                        check = "Bu deneyimi tekrar yaşamak istemem."
                    }


                    val postHashMap = hashMapOf<String, Any>()
                    postHashMap.put("gorselurl", downloadUri)
                    postHashMap.put("tarih", tarih)
                    postHashMap.put("puan", kullaniciPuani)
                    postHashMap.put("yorum", kullaniciYorumu)
                    postHashMap.put("kullaniciadi", kullaniciadi!!)
                    postHashMap.put("kullaniciresmi", kullaniciGorseli)
                    postHashMap.put("onaykutusu", check)
                    postHashMap.put("uid", kullaniciUid)
                    postHashMap.put("deneyimTuru",deneyimTuru)
                    postHashMap.put("mekanAdi", binding.mekanAdiText.text.toString().trim())
                    postHashMap.put("begenenler", emptyList<String>())
                    postHashMap.put("yorumSayisi", 0L)




                    database.collection("Post").add(postHashMap).addOnCompleteListener {
                        if (it.isSuccessful) {
                            Toast.makeText(
                                applicationContext,
                                "Paylaşım başarılı",
                                Toast.LENGTH_LONG
                            ).show()
                            finish()
                        }
                    }.addOnFailureListener {
                        Toast.makeText(
                            applicationContext,
                            it.localizedMessage,
                            Toast.LENGTH_LONG
                        ).show()
                    }




                }.addOnFailureListener {
                    Toast.makeText(this, it.localizedMessage, Toast.LENGTH_LONG).show()
                }


            }.addOnFailureListener {
                Toast.makeText(applicationContext, it.localizedMessage, Toast.LENGTH_LONG)
                    .show()
            }


        } else {
            Toast.makeText(applicationContext, "Eksik işleminiz var!", Toast.LENGTH_LONG).show()
        }



    }

    fun sec(view: View){

        val radioId = binding.deneyimAlani.checkedRadioButtonId

        if (radioId == R.id.geziKitabiButonu){

            deneyimTuru="Gezi Kitabı"

        }

        if (radioId== R.id.restorantButonu){

            deneyimTuru="Restorant"

        }

        if (radioId == R.id.otelButonu){

            deneyimTuru="Otel"

        }


        if (radioId==R.id.istasyonButonu){

            deneyimTuru="İstasyon"
        }



    }



}