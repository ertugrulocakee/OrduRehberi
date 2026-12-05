package com.ocak.adminapp.view

import com.ocak.adminapp.util.TemelActivity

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
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.MarkerOptions
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.ocak.adminapp.R
import com.squareup.picasso.Picasso
import java.util.*
import com.ocak.adminapp.databinding.ActivityRestorantDetayiBinding

class RestorantDetayiActivity : TemelActivity(){

    private lateinit var binding: ActivityRestorantDetayiBinding


    var secilenRestorant = ""
    var restorantId = ""

    var latitude = ""
    var longitude = ""

    var userLatitude =""
    var userLongitude = ""

    var restorantTelefon =""

    private lateinit var database: FirebaseFirestore
    private lateinit var auth: FirebaseAuth



    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRestorantDetayiBinding.inflate(layoutInflater)
        setContentView(binding.root)


        database = FirebaseFirestore.getInstance()
        auth= FirebaseAuth.getInstance()

        secilenRestorant = intent.getStringExtra("ad").toString()
        restorantId = intent.getStringExtra("id").toString()


        verileriAl()



        binding.restorantaRotaYap.setOnClickListener {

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



        binding.restorantDetayiTelefonButonu.setOnClickListener {

            val intent = Intent(Intent.ACTION_DIAL)
            intent.setData(Uri.parse("tel:"+restorantTelefon))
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
                Toast.makeText(this,"İzin alınamadı!",Toast.LENGTH_SHORT).show()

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

        val geocoder = Geocoder(this@RestorantDetayiActivity, Locale.getDefault())
        var  adresler : List<Address>

        LocationServices.getFusedLocationProviderClient(this@RestorantDetayiActivity)
            .requestLocationUpdates(locationRequest,object : LocationCallback(){

                override fun onLocationResult(locationResult: LocationResult) {
                    super.onLocationResult(locationResult)
                    LocationServices.getFusedLocationProviderClient(this@RestorantDetayiActivity)
                        .removeLocationUpdates(this)
                    if (locationResult !=null && locationResult.locations.size > 0){

                        var locIndex = locationResult.locations.size-1

                        userLatitude = locationResult.locations.get(locIndex).latitude.toString()
                        userLongitude = locationResult.locations.get(locIndex).longitude.toString()

                        adresler = geocoder.getFromLocation(userLatitude.toDouble(),userLongitude.toDouble(),1) ?: emptyList()

                        var adres : String = adresler.get(0).getAddressLine(0)

                        val builder = AlertDialog.Builder(this@RestorantDetayiActivity)


                        builder.setTitle("Rota onayı")


                        builder.setMessage("Konumunuz (${adres}) ile ${secilenRestorant} için  rota oluşturmayı onaylıyor musunuz?")


                        builder.setPositiveButton(
                            "Evet") { dialog, id ->

                            Toast.makeText(this@RestorantDetayiActivity, "Rota başarıyla oluşturuldu",Toast.LENGTH_SHORT).show()
                            val intent = Intent (this@RestorantDetayiActivity,MapsActivity5::class.java)
                            intent.putExtra("latitude",latitude)
                            intent.putExtra("longitude",longitude)
                            intent.putExtra("ad",secilenRestorant)
                            intent.putExtra("userLatitude",userLatitude)
                            intent.putExtra("userLongitude",userLongitude)
                            this@RestorantDetayiActivity.startActivity(intent)

                        }


                        builder.setNegativeButton(
                            "Hayır") { dialog, id ->

                        }


                        builder.show()


                    }
                }




            }, Looper.getMainLooper())

    }


    fun verileriAl(){



        database.collection("Restorantlar").whereEqualTo("restorantAdi",secilenRestorant).addSnapshotListener { snapshot, exception ->

            if (exception != null){

                Toast.makeText(this,exception.localizedMessage, Toast.LENGTH_LONG).show()

            }else{

                if (snapshot != null){

                    if(snapshot.isEmpty == false){


                        val documents = snapshot.documents

                        for( document in documents){

                            val restorantAdi = document.getString("restorantAdi").orEmpty()
                             latitude = document.getString("latitude").orEmpty()
                             longitude = document.getString("longitude").orEmpty()
                            val restorantGorseli = document.getString("restorantGorseli").orEmpty()
                            val menuGorseli = document.getString("menuGorseli").orEmpty()
                            val restorantTipi = document.getString("restorantTipi").orEmpty()
                             restorantTelefon=document.getString("restorantTelefonu").orEmpty()
                            val ortalamaTutar = document.getString("ortalamaTutar").orEmpty()
                            val pazartesi = document.getString("pazartesi").orEmpty()
                            val sali = document.getString("sali").orEmpty()
                            val carsamba =document.getString("carsamba").orEmpty()
                            val persembe = document.getString("persembe").orEmpty()
                            val cuma = document.getString("cuma").orEmpty()
                            val cumartesi = document.getString("cumartesi").orEmpty()
                            val pazar = document.getString("pazar").orEmpty()

                            val wifiBilgisi = document.getString("wifi").orEmpty()
                            val sigaraAlaniBilgisi = document.getString("sigaraalani").orEmpty()
                            val cocukAlaniBilgisi = document.getString("cocukalani").orEmpty()
                            val yerindeServisBilgisi = document.getString("yerindeservis").orEmpty()
                            val paketServisBilgisi = document.getString("paketservis").orEmpty()
                            val disMekanBilgisi = document.getString("dismekan").orEmpty()
                            val icMekanBilgisi = document.getString("icmekan").orEmpty()
                            val gelAlBilgisi = document.getString("gelal").orEmpty()

                           binding.restorantDetayiAd.text = restorantAdi
                           binding.restorantDetayiTipi.text = "Mutfak türü:"+" "+restorantTipi
                           binding.restorantDetayiOrtalamaTutar.text ="2 kişi için ortalama tutar"+" "+ortalamaTutar+" "+"TL."
                            binding.restorantDetayiPazartesi.text="Pazartesi:"+" "+pazartesi
                            binding.restorantDetayiSali.text="Salı:"+" "+sali
                            binding.restorantDetayiCarsamba.text="Çarşamba:"+" "+carsamba
                            binding.restorantDetayiPersembe.text="Perşembe:"+" "+persembe
                            binding.restorantDetayiCuma.text="Cuma:"+" "+cuma
                            binding.restorantDetayiCumartesi.text="Cumartesi:"+" "+cumartesi
                            binding.restorantDetayiPazar.text="Pazar:"+" "+pazar

                            binding.restorantDetayiCocukAlani.text=cocukAlaniBilgisi
                            binding.restorantDetayiDisMekan.text=disMekanBilgisi
                            binding.restorantDetayiGelAl.text=gelAlBilgisi
                            binding.restorantDetayiIcMekan.text=icMekanBilgisi
                            binding.restorantDetayiPaketServis.text=paketServisBilgisi
                            binding.restorantDetayiSigaraAlani.text=sigaraAlaniBilgisi
                            binding.restorantDetayiWifi.text=wifiBilgisi
                            binding.restorantDetayiYerindeServis.text=yerindeServisBilgisi


                            Picasso.get().load(restorantGorseli).into(binding.restorantDetayiResim)
                            Picasso.get().load(menuGorseli).into(binding.restorantDetayiMenu)

                        }


                    }
                }
            }



        }

     }


    fun restorantaYorumYap(view:View){

        val restorantYorumu = binding.restorantYorumYapText.text.toString()
        val restorantPuani = binding.ratingBarRestorant.rating.toString()
        val kullaniciAdi = auth.currentUser!!.displayName
        val kullaniciUid = auth.currentUser!!.uid
        val restorantYorumTarihi = Timestamp.now()

        if (restorantYorumu.isEmpty() == false && restorantPuani.isEmpty() == false ){

            val postHashMap = hashMapOf<String,Any>()

            postHashMap.put("restorantYorumu",restorantYorumu)
            postHashMap.put("yorumuYapanKullanici", kullaniciAdi ?: "Anonim")
            postHashMap.put("tarih",restorantYorumTarihi)
            postHashMap.put("restorantPuan",restorantPuani)
            postHashMap.put("kullaniciUid",kullaniciUid)


            database.collection("Restorantlar").document(restorantId).collection("RestorantYorumlari").add(postHashMap).addOnCompleteListener {

                if (it.isSuccessful){

                    Toast.makeText(this,"Restorant hakkındaki yorumunuz başarıyla paylaşıldı.",Toast.LENGTH_SHORT).show()


                }
            }.addOnFailureListener {
                Toast.makeText(this,it.localizedMessage,Toast.LENGTH_SHORT).show()
            }


        }else{
            Toast.makeText(this,"Eksik işlem var!",Toast.LENGTH_LONG).show()
        }


    }


    override fun onCreateOptionsMenu(menu: Menu?): Boolean {

        val menuInflater = menuInflater
        menuInflater.inflate(R.menu.restorant_yorum,menu)


        return super.onCreateOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {


        if(item.itemId == R.id.restorantYorum){
            val intent = Intent(this,RestorantYorumlariActivity::class.java)
            intent.putExtra("restorantId",restorantId)
            startActivity(intent)
        }


        return super.onOptionsItemSelected(item)
    }






}