package com.ocak.adminapp.view

import com.ocak.adminapp.util.TemelActivity

import android.media.AudioManager
import android.media.MediaPlayer
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.widget.SeekBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore
import com.ocak.adminapp.R
import java.io.IOException
import com.ocak.adminapp.databinding.ActivityMuzikDetayiBinding


class MuzikDetayiActivity : TemelActivity() {

    private lateinit var binding: ActivityMuzikDetayiBinding


    var mediaPlayer : MediaPlayer? = null
    var secilenMuzik = ""
    var muzikId = ""
    var muzikDosyasi =""


    private lateinit var database: FirebaseFirestore


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMuzikDetayiBinding.inflate(layoutInflater)
        setContentView(binding.root)




        database = FirebaseFirestore.getInstance()

        val intent = getIntent()
        secilenMuzik = intent.getStringExtra("ad").toString()
        muzikId= intent.getStringExtra("id").toString()

        verileriAl()


       sesKontrol()


    }

    fun sesKontrol(){

        binding.idBtnPlay.setOnClickListener {

            if (mediaPlayer == null){

                mediaPlayer = MediaPlayer.create(this@MuzikDetayiActivity, Uri.parse(muzikDosyasi))

                ilklendirSeekBar()

            }


            mediaPlayer?.start()

        }

        binding.idBtnPause.setOnClickListener {
            if (mediaPlayer!==null) mediaPlayer?.pause()
        }


        binding.idBtnStop.setOnClickListener {

            if (mediaPlayer!==null){
                mediaPlayer?.stop()
                mediaPlayer?.reset()
                mediaPlayer?.release()
                mediaPlayer = null
            }
        }

        binding.muzikIlerleme.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) mediaPlayer?.seekTo(progress)
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {


            }

            override fun onStopTrackingTouch(seekBar: SeekBar?) {

            }

        })


    }



    fun ilklendirSeekBar(){


        binding.muzikIlerleme.max = mediaPlayer!!.duration
        val handler = Handler()
        handler.postDelayed(object : Runnable{

            override fun run() {
            try {

                binding.muzikIlerleme.progress = mediaPlayer!!.currentPosition
                handler.postDelayed(this, 1000)

            }catch (e:Exception){

                binding.muzikIlerleme.progress = 0

            }
            }


        },0)



    }

    fun verileriAl() {



        database.collection("Muzik").whereEqualTo("muzikadi",secilenMuzik).addSnapshotListener { snapshot, exception ->

            if (exception != null){

                Toast.makeText(this,exception.localizedMessage, Toast.LENGTH_LONG).show()

            }else{

                if (snapshot != null){

                    if(snapshot.isEmpty == false){


                        val documents = snapshot.documents

                        for( document in documents){

                            val muzikAdi = document.getString("muzikadi").orEmpty()
                            muzikDosyasi = document.getString("muzikdosyasi").orEmpty()
                            val muzikTuru = document.getString("muzikturu").orEmpty()
                            val muzikSeslendiren = document.getString("muzikseslendiren").orEmpty()


                            binding.muzikDetayiAd.text = "Parçanın adı:"+" "+muzikAdi
                            binding.muzikDetayiTur.text ="Parçanın türü:"+" "+muzikTuru
                            binding.muzikDetayiSeslendiren.text ="Parçayı seslendiren sanatçı:"+" "+muzikSeslendiren


                        }


                    }
                }
            }



        }



    }


    override fun onStop() {
        super.onStop()


        if (mediaPlayer!==null){
            mediaPlayer?.stop()
            mediaPlayer?.reset()
            mediaPlayer?.release()
            mediaPlayer = null
        }

    }

    override fun onPause() {
        super.onPause()
        if (mediaPlayer!==null) mediaPlayer?.pause()
    }


}