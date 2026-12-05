package com.ocak.firebaseordu.view

import com.ocak.firebaseordu.util.TemelActivity

import android.Manifest
import android.app.Activity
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
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.userProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import com.ocak.firebaseordu.R
import com.ocak.firebaseordu.databinding.ActivityCreateBinding

class KullaniciKaydiActivity : TemelActivity() {

    private lateinit var binding: ActivityCreateBinding

    var secilenGorsel: Uri? = null
    var secilenBitmap: Bitmap? = null

    private lateinit var storage: FirebaseStorage
    private lateinit var auth: FirebaseAuth
    private lateinit var database: FirebaseFirestore


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCreateBinding.inflate(layoutInflater)
        setContentView(binding.root)

        storage = FirebaseStorage.getInstance()
        auth = FirebaseAuth.getInstance()
        database = FirebaseFirestore.getInstance()

    }

    fun createUser(view: View) {

        val kullaniciAdi = binding.createuserNameText.text.toString()
        val kullaniciSoyad = binding.soyadText.text.toString()
        val kullaniciEmail = binding.createEmailText.text.toString()
        val kullaniciSifre = binding.createPasswordText.text.toString()
        val kullaniciSifreTwo = binding.createPasswordTwoText.text.toString()
        val kullanici = kullaniciAdi + " " + kullaniciSoyad



        if (kullaniciAdi != "" && kullaniciEmail != "" && kullaniciSifre != "" && kullaniciSifreTwo != "" && kullaniciSoyad != "" && secilenGorsel != null) {


            if (kullaniciSifreTwo.equals(kullaniciSifre) == false) {
                Toast.makeText(this, "Şifrenizi tekrar giriniz!", Toast.LENGTH_LONG).show()
                return
            }

            auth.createUserWithEmailAndPassword(kullaniciEmail, kullaniciSifre)
                .addOnCompleteListener {
                    if (it.isSuccessful) {
                        auth.currentUser?.sendEmailVerification()?.addOnCompleteListener {

                            if (it.isSuccessful) {

                                Toast.makeText(
                                    this,
                                    "Hesap doğrulama postası gönderildi!",
                                    Toast.LENGTH_LONG
                                ).show()
                                veritabaninaKullaniciyiKaydet()
                                val intent = Intent(applicationContext, UygulamaGirisActivity::class.java)
                                startActivity(intent)
                                finish()


                            }

                        }?.addOnFailureListener {
                            Toast.makeText(this, it.localizedMessage, Toast.LENGTH_LONG).show()
                        }
                    }
                }.addOnFailureListener {
                    Toast.makeText(this, it.localizedMessage, Toast.LENGTH_LONG).show()
                }


        } else {
            Toast.makeText(this, "Boş yer bırakmayınız!", Toast.LENGTH_LONG).show()
        }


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
                binding.userimageView.setPadding(0, 0, 0, 0)
                binding.userimageView.imageTintList = null
                binding.userimageView.setImageURI(uri)
            }
        }

    fun gorselEkle(view: View) {
        gorselSecici.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }

    fun veritabaninaKullaniciyiKaydet() {

        val uuid = auth.currentUser!!.uid.toString()
        val gorselIsmi = "${uuid}"
        val reference = storage.reference

        val gorselReference = reference.child("Userimages").child(gorselIsmi).child("avatar.jpg")
        if (secilenGorsel != null) {
            gorselReference.putFile(secilenGorsel!!).addOnSuccessListener {
                val yuklenenGorselReference =
                    FirebaseStorage.getInstance().reference.child("Userimages").child(gorselIsmi)
                        .child("avatar.jpg")
                yuklenenGorselReference.downloadUrl.addOnSuccessListener {
                    val downloadUrl = it
                    val guncelKullaniciAdi = binding.createuserNameText.text.toString() + " " + binding.soyadText.text.toString()

                    val guncelKullanici = auth.currentUser

                    val profilguncellemeIstegi = userProfileChangeRequest {
                        photoUri = downloadUrl
                        displayName = guncelKullaniciAdi
                    }

                    if (guncelKullanici != null){
                        guncelKullanici.updateProfile(profilguncellemeIstegi).addOnCompleteListener {
                            if(it.isSuccessful){
                                Toast.makeText(this,"Başarıyla kayıt yapıldı.", Toast.LENGTH_LONG).show()
                            }
                        }.addOnFailureListener {
                            Toast.makeText(this,it.localizedMessage, Toast.LENGTH_LONG).show()
                        }
                    }


                }.addOnFailureListener {
                    Toast.makeText(this, it.localizedMessage, Toast.LENGTH_LONG).show()
                }


            }.addOnFailureListener {
                Toast.makeText(this, it.localizedMessage, Toast.LENGTH_LONG).show()
            }

        }

    }


}
