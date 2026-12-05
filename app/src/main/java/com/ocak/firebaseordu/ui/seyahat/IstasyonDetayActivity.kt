package com.ocak.firebaseordu.ui.seyahat

import com.ocak.firebaseordu.ui.ortak.gorselYukle

import com.ocak.firebaseordu.R
import com.ocak.firebaseordu.data.repository.ZiyaretciYorumu
import com.ocak.firebaseordu.ui.ortak.TemelActivity
import com.ocak.firebaseordu.ui.ortak.WebActivity
import android.Manifest
import android.app.AlertDialog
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
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.squareup.picasso.Picasso
import java.util.*
import com.ocak.firebaseordu.databinding.ActivityIstasyonDetayBinding

class IstasyonDetayActivity : TemelActivity(){

    private lateinit var binding: ActivityIstasyonDetayBinding



    var secilenIstasyon = ""
    var istasyonId = ""

    var latitude =""
    var longitude =""

    var userLatitude =""
    var userLongitude =""

    var istasyonWebi =""
    var istasyonTelefonu =""


    private lateinit var database: FirebaseFirestore
    private lateinit var auth: FirebaseAuth




    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityIstasyonDetayBinding.inflate(layoutInflater)
        setContentView(binding.root)




        database = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()



        val intent = getIntent()
        secilenIstasyon = intent.getStringExtra("ad").toString()
        istasyonId = intent.getStringExtra("id").toString()

        verileriAl()


        binding.istasyonaRotaYap.setOnClickListener {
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

        binding.istasyonDetayiWebButonu.setOnClickListener {

            val intent = Intent(this,WebActivity::class.java)
            intent.putExtra("web",istasyonWebi)
            startActivity(intent)


        }


        binding.buttonIstasyonArama.setOnClickListener {

            val intent = Intent(Intent.ACTION_DIAL)
            intent.setData(Uri.parse("tel:"+istasyonTelefonu))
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
        locationRequest.priority=LocationRequest.PRIORITY_HIGH_ACCURACY

        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED) {

            return
        }

        val geocoder = Geocoder(this@IstasyonDetayActivity, Locale.getDefault())
        var  adresler : List<Address>

        LocationServices.getFusedLocationProviderClient(this@IstasyonDetayActivity)
            .requestLocationUpdates(locationRequest,object : LocationCallback(){

                override fun onLocationResult(locationResult: LocationResult) {
                    super.onLocationResult(locationResult)
                    LocationServices.getFusedLocationProviderClient(this@IstasyonDetayActivity)
                        .removeLocationUpdates(this)
                    if (locationResult !=null && locationResult.locations.size > 0){

                        var locIndex = locationResult.locations.size-1

                        userLatitude = locationResult.locations.get(locIndex).latitude.toString()
                        userLongitude = locationResult.locations.get(locIndex).longitude.toString()

                        adresler = geocoder.getFromLocation(userLatitude.toDouble(),userLongitude.toDouble(),1) ?: emptyList()

                        var adres : String = adresler.get(0).getAddressLine(0)

                        val builder = AlertDialog.Builder(this@IstasyonDetayActivity)


                        builder.setTitle("Rota onayı")


                        builder.setMessage("Konumunuz (${adres}) ile ${secilenIstasyon} için  rota oluşturmayı onaylıyor musunuz?")


                        builder.setPositiveButton(
                            "Evet") { dialog, id ->

                            Toast.makeText(this@IstasyonDetayActivity, "Rota başarıyla oluşturuldu",Toast.LENGTH_SHORT).show()
                            val intent = Intent (this@IstasyonDetayActivity,MapsActivity5::class.java)
                            intent.putExtra("latitude",latitude)
                            intent.putExtra("longitude",longitude)
                            intent.putExtra("ad",secilenIstasyon)
                            intent.putExtra("userLatitude",userLatitude)
                            intent.putExtra("userLongitude",userLongitude)
                            this@IstasyonDetayActivity.startActivity(intent)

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




        database.collection("Stations").whereEqualTo("stationad",secilenIstasyon).addSnapshotListener { snapshot, exception ->

            if (exception != null){

                Toast.makeText(this,exception.localizedMessage,Toast.LENGTH_LONG).show()

            }else{

                if (snapshot != null){

                    if(snapshot.isEmpty == false){


                        val documents = snapshot.documents

                        for( document in documents){

                            val istasyonAd = document.getString("stationad").orEmpty()
                            val istasyonKapasite = document.getString("stationkapasite").orEmpty()
                            val faaliyetTarihi = document.getString("faaliyettarihi").orEmpty()
                            val istasyonResmi = document.getString("gorselstation").orEmpty()
                            latitude = document.getString("latitude").orEmpty()
                            longitude = document.getString("longitude").orEmpty()
                            val istasyonTipi = document.getString("istasyonTipi").orEmpty()
                            istasyonTelefonu = document.getString("istasyonTelefonu").orEmpty()
                            istasyonWebi=document.getString("istasyonWeb").orEmpty()

                            binding.istasyonAd.text = istasyonAd
                            binding.istasyonKapasite.text = "İstasyonun yolcu kapasitesi:"+" "+istasyonKapasite
                            binding.istasyonFaaliyet.text = "İstasyonun faaliyete giriş tarihi:"+" "+faaliyetTarihi
                            binding.istasyonTipi.text = "İstasyonun tipi:"+" "+istasyonTipi


                            binding.imageIstasyon.gorselYukle(istasyonResmi)


                        }


                    }
                }
            }



        }



    }


    fun istasyonaYorumYap(view: View) {
        ZiyaretciYorumu.gonder(
            this, binding.istasyonYorumYapText, binding.ratingBarIstasyon, binding.istasyonaYorumYapButton,
            "Stations", istasyonId, "IstasyonYorumlari", "istasyon", "İstasyon hakkındaki yorumunuz paylaşıldı. Teşekkürler!",
        )
    }


    override fun onCreateOptionsMenu(menu: Menu?): Boolean {

        val menuInflater = menuInflater
        menuInflater.inflate(R.menu.istasyon_yorum,menu)


        return super.onCreateOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {


        if(item.itemId == R.id.istasyonYorum){
            val intent = Intent(this,IstasyonYorumlariActivity::class.java)
            intent.putExtra("istasyonId",istasyonId)
            startActivity(intent)
        }


        return super.onOptionsItemSelected(item)
    }





}