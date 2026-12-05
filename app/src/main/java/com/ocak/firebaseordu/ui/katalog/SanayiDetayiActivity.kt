package com.ocak.firebaseordu.ui.katalog

import com.ocak.firebaseordu.ui.ortak.gorselYukle

import com.ocak.firebaseordu.ui.degerlendirme.YorumBolumuFragment
import com.ocak.firebaseordu.ui.ortak.TemelActivity
import com.ocak.firebaseordu.ui.ortak.WebActivity
import com.ocak.firebaseordu.ui.seyahat.MapsActivity5
import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.net.Uri
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.os.Looper
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.squareup.picasso.Picasso
import java.util.*
import com.ocak.firebaseordu.databinding.ActivitySanayiDetayiBinding


class SanayiDetayiActivity : TemelActivity() {

    private lateinit var binding: ActivitySanayiDetayiBinding


    var secilenFirma = ""
    var firmaId = ""

    var latitude =""
    var longitude =""

    var userLatitude =""
    var userLongitude =""

    var firmaWebi =""
    var firmaTelefonu =""


    private lateinit var database: FirebaseFirestore
    private lateinit var auth: FirebaseAuth





    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySanayiDetayiBinding.inflate(layoutInflater)
        setContentView(binding.root)


        database = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()



        val intent = getIntent()
        secilenFirma = intent.getStringExtra("ad").toString()
        firmaId = intent.getStringExtra("id").toString()
        YorumBolumuFragment.ekle(this, savedInstanceState, "SanayiFirmalari", "sanayiad", secilenFirma, firmaId.takeUnless { it.isBlank() || it == "null" })

        verileriAl()


        binding.sanayiyeRotaYap.setOnClickListener {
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

        binding.sanayidetayiWeb.setOnClickListener {

            val intent = Intent(this,WebActivity::class.java)
            intent.putExtra("web",firmaWebi)
            startActivity(intent)


        }


        binding.sanayidetayiTelefon.setOnClickListener {

            val intent = Intent(Intent.ACTION_DIAL)
            intent.setData(Uri.parse("tel:"+firmaTelefonu))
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

        val geocoder = Geocoder(this@SanayiDetayiActivity, Locale.getDefault())
        var  adresler : List<Address>

        LocationServices.getFusedLocationProviderClient(this@SanayiDetayiActivity)
            .requestLocationUpdates(locationRequest,object : LocationCallback(){

                override fun onLocationResult(locationResult: LocationResult) {
                    super.onLocationResult(locationResult)
                    LocationServices.getFusedLocationProviderClient(this@SanayiDetayiActivity)
                        .removeLocationUpdates(this)
                    if (locationResult !=null && locationResult.locations.size > 0){

                        var locIndex = locationResult.locations.size-1

                        userLatitude = locationResult.locations.get(locIndex).latitude.toString()
                        userLongitude = locationResult.locations.get(locIndex).longitude.toString()

                        adresler = geocoder.getFromLocation(userLatitude.toDouble(),userLongitude.toDouble(),1) ?: emptyList()

                        var adres : String = adresler.get(0).getAddressLine(0)

                        val builder = AlertDialog.Builder(this@SanayiDetayiActivity)


                        builder.setTitle("Rota onayı")


                        builder.setMessage("Konumunuz (${adres}) ile ${secilenFirma} için  rota oluşturmayı onaylıyor musunuz?")


                        builder.setPositiveButton(
                            "Evet") { dialog, id ->

                            Toast.makeText(this@SanayiDetayiActivity, "Rota başarıyla oluşturuldu",
                                Toast.LENGTH_SHORT).show()
                            val intent = Intent (this@SanayiDetayiActivity,MapsActivity5::class.java)
                            intent.putExtra("latitude",latitude)
                            intent.putExtra("longitude",longitude)
                            intent.putExtra("ad",secilenFirma)
                            intent.putExtra("userLatitude",userLatitude)
                            intent.putExtra("userLongitude",userLongitude)
                            this@SanayiDetayiActivity.startActivity(intent)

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




        database.collection("SanayiFirmalari").whereEqualTo("sanayiad",secilenFirma).addSnapshotListener { snapshot, exception ->

            if (exception != null){

                Toast.makeText(this,exception.localizedMessage, Toast.LENGTH_LONG).show()

            }else{

                if (snapshot != null){

                    if(snapshot.isEmpty == false){


                        val documents = snapshot.documents

                        for( document in documents){

                            val firmaAd = document.getString("sanayiad").orEmpty()
                            val firmaAlani = document.getString("sanayialani").orEmpty()
                            val firmaAciklama = document.getString("sanayiaciklama").orEmpty()
                            val firmaGorseli = document.getString("sanayigorsel").orEmpty()
                            latitude = document.getString("latitude").orEmpty()
                            longitude = document.getString("longitude").orEmpty()
                            firmaTelefonu = document.getString("sanayitelefon").orEmpty()
                            firmaWebi=document.getString("sanayiWeb").orEmpty()

                            binding.sanayidetayiAd.text = firmaAd
                            binding.sanayidetayiAlani.text = "Firmanın icraat alanı:"+" "+firmaAlani
                            binding.sanayidetayiAciklama.text=firmaAciklama

                            binding.sanayiDetayiResim.gorselYukle(firmaGorseli)


                        }


                    }
                }
            }



        }



    }







}