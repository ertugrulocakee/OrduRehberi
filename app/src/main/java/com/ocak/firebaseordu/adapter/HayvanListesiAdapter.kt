package com.ocak.firebaseordu.adapter

import com.ocak.firebaseordu.sosyal.PuanRozeti

import android.content.Intent
import com.ocak.firebaseordu.util.gorselYukle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore
import com.ocak.firebaseordu.R
import com.ocak.firebaseordu.model.Hayvan
import com.ocak.firebaseordu.view.HayvanIsiDetayiActivity
import com.squareup.picasso.Picasso
import android.widget.TextView
import androidx.appcompat.widget.AppCompatImageView


class HayvanListesiAdapter (var hayvanList : ArrayList<Hayvan>) : RecyclerView.Adapter<HayvanListesiAdapter.HayvanListesiViewHolder>(){

    var database = FirebaseFirestore.getInstance()

    class HayvanListesiViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView){


    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HayvanListesiViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val view= inflater.inflate(R.layout.recycler_view_hayvan,parent,false)
        return HayvanListesiAdapter.HayvanListesiViewHolder(view)

    }

    override fun onBindViewHolder(holder: HayvanListesiViewHolder, position: Int) {

        holder.itemView.findViewById<TextView>(R.id.recycler_row_hayvan_ad).text = hayvanList.get(position).hayvanTuru
        PuanRozeti.goster(holder.itemView, "Hayvanlar", hayvanList.get(position).hayvanId)
        holder.itemView.findViewById<AppCompatImageView>(R.id.recycler_row_hayvan_resim).gorselYukle(hayvanList.get(position).hayvanGorseli)

        holder.itemView.setOnClickListener {
            val intent = Intent(holder.itemView.context, HayvanIsiDetayiActivity::class.java)
            intent.putExtra("ad",hayvanList.get(position).hayvanTuru)
            intent.putExtra("id",hayvanList.get(position).hayvanId)
            holder.itemView.context.startActivity(intent)

        }

    }


    override fun getItemCount(): Int {
        return hayvanList.size
    }


}

