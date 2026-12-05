package com.ocak.firebaseordu.ui.katalog

import com.ocak.firebaseordu.ui.ortak.gorselYukle

import com.ocak.firebaseordu.R
import com.ocak.firebaseordu.domain.model.Spor
import com.ocak.firebaseordu.ui.degerlendirme.PuanRozeti
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore
import com.squareup.picasso.Picasso
import android.widget.TextView
import androidx.appcompat.widget.AppCompatImageView

class SporListesiAdapter (var sporList : ArrayList<Spor>) : RecyclerView.Adapter<SporListesiAdapter.SporListesiViewHolder>(){

    var database = FirebaseFirestore.getInstance()

    class SporListesiViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView){


    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SporListesiViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val view= inflater.inflate(R.layout.recycler_row_spor,parent,false)
        return SporListesiAdapter.SporListesiViewHolder(view)

    }

    override fun onBindViewHolder(holder: SporListesiViewHolder, position: Int) {

        holder.itemView.findViewById<TextView>(R.id.recycler_row_spor_ad).text = sporList.get(position).sporAdi
        PuanRozeti.goster(holder.itemView, "Spor", sporList.get(position).sporId)
        holder.itemView.findViewById<AppCompatImageView>(R.id.recycler_row_spor_resim).gorselYukle(sporList.get(position).sporGorseli)

        holder.itemView.setOnClickListener {
            val intent = Intent(holder.itemView.context, SporDetayiActivity::class.java)
            intent.putExtra("ad",sporList.get(position).sporAdi)
            intent.putExtra("id",sporList.get(position).sporId)
            holder.itemView.context.startActivity(intent)

        }


    }


    override fun getItemCount(): Int {
        return sporList.size
    }


}
