package com.ocak.firebaseordu.ui.hesap

import com.ocak.firebaseordu.R
import com.ocak.firebaseordu.ui.ortak.TemelActivity
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View

class UygulamaAyarlariActivity : TemelActivity() {


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_user_settings)


    }

    fun changeUserName(view: View){
        val intent = Intent( this , HesapSilmeActivity::class.java)
        startActivity(intent)
    }


    fun changeEmail(view: View){

        val intent = Intent( this , EmailDegisimiActivity::class.java)
        startActivity(intent)

    }

    fun changePicture(view: View){

        val intent = Intent( this , KullaniciBilgileriActivity::class.java)
        startActivity(intent)


    }

    fun changePassword(view: View){

        val intent = Intent(this, SifreDegistirmeActivity::class.java)
        startActivity(intent)

    }


}