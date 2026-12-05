package com.ocak.firebaseordu.adapter

import com.ocak.firebaseordu.sosyal.PuanRozeti

import android.content.Intent
import com.ocak.firebaseordu.util.gorselYukle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore
import com.ocak.firebaseordu.R
import com.ocak.firebaseordu.model.Etkinlik
import com.ocak.firebaseordu.view.EtkinlikDetayiActivity
import com.squareup.picasso.Picasso
import android.widget.TextView
import androidx.appcompat.widget.AppCompatImageView


class EtkinlikListesiAdapter (var etkinlikList : ArrayList<Etkinlik>) : RecyclerView.Adapter<EtkinlikListesiAdapter.EtkinlikListesiViewHolder>(){

    var database = FirebaseFirestore.getInstance()

    class EtkinlikListesiViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView){


    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EtkinlikListesiViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val view= inflater.inflate(R.layout.recycler_row_etkinlik,parent,false)
        return EtkinlikListesiAdapter.EtkinlikListesiViewHolder(view)

    }

    override fun onBindViewHolder(holder: EtkinlikListesiViewHolder, position: Int) {

        holder.itemView.findViewById<TextView>(R.id.recycler_row_etkinlik_ad).text = etkinlikList.get(position).etkinlikAdi
        PuanRozeti.goster(holder.itemView, "KulturSanatEtkinlikleri", etkinlikList.get(position).etkinlikId)
        holder.itemView.findViewById<AppCompatImageView>(R.id.recycler_row_etkinlik_resim).gorselYukle(etkinlikList.get(position).etkinlikGorseli)

        holder.itemView.setOnClickListener {
            val intent = Intent(holder.itemView.context, EtkinlikDetayiActivity::class.java)
            intent.putExtra("ad",etkinlikList.get(position).etkinlikAdi)
            intent.putExtra("id",etkinlikList.get(position).etkinlikId)
            holder.itemView.context.startActivity(intent)

        }

    }


    override fun getItemCount(): Int {
        return etkinlikList.size
    }


}
