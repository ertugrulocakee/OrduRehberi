package com.ocak.firebaseordu.view

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.net.Uri
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.os.Looper
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.ocak.firebaseordu.R
import com.squareup.picasso.Picasso
import java.util.*
import com.ocak.firebaseordu.databinding.ActivityOtelDetayiBinding


class OtelDetayiActivity : AppCompatActivity()  {

    private lateinit var binding: ActivityOtelDetayiBinding

    var secilenOtel=""
    var otelId = ""


    private lateinit var database: FirebaseFirestore
    private lateinit var auth: FirebaseAuth

    var latitude =""
    var longitude =""

    var userLatitude =""
    var userLongitude =""

    var otelTelefon =""
    var otelWeb = ""


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOtelDetayiBinding.inflate(layoutInflater)
        setContentView(binding.root)


        database = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()




        val intent = getIntent()
        secilenOtel = intent.getStringExtra("ad").toString()
        otelId = intent.getStringExtra("id").toString()

        verileriAl()


        binding.oteleRotaYap.setOnClickListener {

            if (ContextCompat.checkSelfPermission(
                    applicationContext,
                    Manifest.permission.ACCESS_FINE_LOCATION
                ) != PackageManager.PERMISSION_GRANTED
            ) {

                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                    1
                )
            } else {

                lokasyonAl()

            }

        }


        binding.otelDetayiTelefonButonu.setOnClickListener {

            val intent = Intent(Intent.ACTION_DIAL)
            intent.setData(Uri.parse("tel:"+otelTelefon))
            startActivity(intent)


        }


        binding.otelDetayiWebButonu.setOnClickListener {

            val intent = Intent(this,WebActivity::class.java)
            intent.putExtra("web",otelWeb)
            startActivity(intent)


        }



    }


    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 1  &&  grantResults.size > 0){

            if (grantResults[0] == PackageManager.PERMISSION_GRANTED){

                lokasyonAl()

            }else{
                Toast.makeText(this,"İzin alınamadı!", Toast.LENGTH_SHORT).show()

            }
        }


    }


    fun lokasyonAl(){

        var locationRequest = LocationRequest()

        locationRequest.interval= 10000
        locationRequest.fastestInterval = 5000
        locationRequest.priority= LocationRequest.PRIORITY_HIGH_ACCURACY

        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED) {

            return
        }

        val geocoder = Geocoder(this@OtelDetayiActivity, Locale.getDefault())
        var  adresler : List<Address>

        LocationServices.getFusedLocationProviderClient(this@OtelDetayiActivity)
            .requestLocationUpdates(locationRequest,object : LocationCallback(){

                override fun onLocationResult(locationResult: LocationResult) {
                    super.onLocationResult(locationResult)
                    LocationServices.getFusedLocationProviderClient(this@OtelDetayiActivity)
                        .removeLocationUpdates(this)
                    if (locationResult !=null && locationResult.locations.size > 0){

                        var locIndex = locationResult.locations.size-1

                        userLatitude = locationResult.locations.get(locIndex).latitude.toString()
                        userLongitude = locationResult.locations.get(locIndex).longitude.toString()

                        adresler = geocoder.getFromLocation(userLatitude.toDouble(),userLongitude.toDouble(),1) ?: emptyList()

                        var adres : String = adresler.get(0).getAddressLine(0)

                        val builder = AlertDialog.Builder(this@OtelDetayiActivity)


                        builder.setTitle("Rota onayı")


                        builder.setMessage("Konumunuz (${adres}) ile ${secilenOtel} için  rota oluşturmayı onaylıyor musunuz?")


                        builder.setPositiveButton(
                            "Evet") { dialog, id ->

                            Toast.makeText(this@OtelDetayiActivity, "Rota başarıyla oluşturuldu", Toast.LENGTH_SHORT).show()
                            val intent = Intent (this@OtelDetayiActivity,MapsActivity5::class.java)
                            intent.putExtra("latitude",latitude)
                            intent.putExtra("longitude",longitude)
                            intent.putExtra("ad",secilenOtel)
                            intent.putExtra("userLatitude",userLatitude)
                            intent.putExtra("userLongitude",userLongitude)
                            this@OtelDetayiActivity.startActivity(intent)

                        }


                        builder.setNegativeButton(
                            "Hayır") { dialog, id ->

                        }


                        builder.show()


                    }
                }




            }, Looper.getMainLooper())

    }


    fun verileriAl() {

        database.collection("Oteller").whereEqualTo("otelAdi",secilenOtel).addSnapshotListener { snapshot, exception ->

            if (exception != null){

                Toast.makeText(this,exception.localizedMessage, Toast.LENGTH_LONG).show()

            }else{

                if (snapshot != null){

                    if(snapshot.isEmpty == false){


                        val documents = snapshot.documents

                        for( document in documents){

                            val otelAdi = document.getString("otelAdi").orEmpty()
                            latitude = document.getString("latitude").orEmpty()
                            longitude = document.getString("longitude").orEmpty()
                            val otelGorseli = document.getString("otelGorseli").orEmpty()
                            otelTelefon=document.getString("otelTelefon").orEmpty()
                            val otelAciklama = document.getString("otelAciklama").orEmpty()
                            otelWeb = document.getString("otelWeb").orEmpty()
                            val otelYildizSayisi =document.getString("otelYildizSayisi").orEmpty()
                            val otelHavuzBilgisi=document.getString("otelhavuz").orEmpty()
                            val otelAcikBufeKahvaltiBilgisi= document.getString("otelacikbufekahvalti").orEmpty()
                            val otelCamasirhaneBilgisi = document.getString("otelcamasirhane").orEmpty()
                            val otelBarBilgisi = document.getString("otelbar").orEmpty()
                            val otelParkBilgisi = document.getString("otelpark").orEmpty()
                            val otelCocukBilgisi = document.getString("otelcocuk").orEmpty()
                            val otelEngelliBilgisi = document.getString("otelcocuk").orEmpty()
                            val otelEvcilHayvanBilgisi = document.getString("otelevcilhayvan").orEmpty()
                            val otelRestorantBilgisi = document.getString("otelrestorant").orEmpty()
                            val otelSaunaBilgisi = document.getString("otelsauna").orEmpty()
                            val otelSpaMasajBilgisi = document.getString("otelspamasaj").orEmpty()
                            val otelSporSalonuBilgisi = document.getString("otelsporsalonu").orEmpty()
                            val otelToplantiOdasiBilgisi = document.getString("oteltoplantiodasi").orEmpty()
                            val otelWifiBilgisi = document.getString("otelwifi").orEmpty()


                            binding.otelDetayiAd.text=otelAdi
                            binding.otelDetayiAciklama.text=otelAciklama
                            binding.otelDetayiYildiz.text="Otel"+" "+otelYildizSayisi+" "+"yıldızlı bir oteldir."
                            binding.otelDetayiHavuz.text=otelHavuzBilgisi
                            binding.otelDetayiAcikBufeKahvalti.text=otelAcikBufeKahvaltiBilgisi
                            binding.otelDetayiBar.text=otelBarBilgisi
                            binding.otelDetayiCamasirhane.text=otelCamasirhaneBilgisi
                            binding.otelDetayiCocukBilgisi.text=otelCocukBilgisi
                            binding.otelDetayiEngelliUygunluk.text=otelEngelliBilgisi
                            binding.otelDetayiEvcilHayvanUygunluk.text=otelEvcilHayvanBilgisi
                            binding.otelDetayiParkAlani.text=otelParkBilgisi
                            binding.otelDetayiRestorant.text=otelRestorantBilgisi
                            binding.otelDetayiSauna.text=otelSaunaBilgisi
                            binding.otelDetayiSpaMasaj.text=otelSpaMasajBilgisi
                            binding.otelDetayiSporSalonu.text=otelSporSalonuBilgisi
                            binding.otelDetayiToplantiOdasi.text=otelToplantiOdasiBilgisi
                            binding.otelDetayiWifi.text=otelWifiBilgisi

                            Picasso.get().load(otelGorseli).into(binding.otelDetayiGorseli)

                        }


                    }
                }
            }



        }

    }


    fun oteleYorumYap(view: View){

        val otelYorumu = binding.oteleYorumYapText.text.toString()
        val otelPuani = binding.ratingBarOtel.rating.toString()
        val kullaniciAdi = auth.currentUser!!.displayName
        val otelYorumTarihi = Timestamp.now()
        val kullaniciUid = auth.currentUser!!.uid

        if (otelYorumu.isEmpty() == false && otelPuani.isEmpty() == false ){

            val postHashMap = hashMapOf<String,Any>()

            postHashMap.put("otelYorumu",otelYorumu)
            postHashMap.put("yorumuYapanKullanici", kullaniciAdi ?: "Anonim")
            postHashMap.put("tarih",otelYorumTarihi)
            postHashMap.put("otelPuan",otelPuani)
            postHashMap.put("kullaniciUid",kullaniciUid)

            database.collection("Oteller").document(otelId).collection("OtelYorumlari").add(postHashMap).addOnCompleteListener {

                if (it.isSuccessful){

                    Toast.makeText(this,"Otel hakkındaki yorumunuz başarıyla paylaşıldı.", Toast.LENGTH_SHORT).show()


                }
            }.addOnFailureListener {
                Toast.makeText(this,it.localizedMessage, Toast.LENGTH_SHORT).show()
            }


        }else{
            Toast.makeText(this,"Eksik işlem var!", Toast.LENGTH_LONG).show()
        }



    }


    override fun onCreateOptionsMenu(menu: Menu?): Boolean {

        val menuInflater = menuInflater
        menuInflater.inflate(R.menu.otel_yorum,menu)


        return super.onCreateOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {


        if(item.itemId == R.id.otelYorum){
            val intent = Intent(this,OtelYorumlariActivity::class.java)
            intent.putExtra("otelId",otelId)
            startActivity(intent)
        }


        return super.onOptionsItemSelected(item)
    }



}




