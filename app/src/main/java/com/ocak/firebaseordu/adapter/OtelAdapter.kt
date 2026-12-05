package com.ocak.firebaseordu.adapter

import android.content.Intent
import com.ocak.firebaseordu.util.gorselYukle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore
import com.ocak.firebaseordu.R
import com.ocak.firebaseordu.model.Otel
import com.ocak.firebaseordu.view.OtelDetayiActivity
import com.squareup.picasso.Picasso
import android.widget.TextView
import androidx.appcompat.widget.AppCompatImageView


class OtelAdapter(var otelListesi : ArrayList<Otel>) : RecyclerView.Adapter<OtelAdapter.OtelViewHolder>(){

    var database = FirebaseFirestore.getInstance()

    class OtelViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView){


    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OtelViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val view= inflater.inflate(R.layout.recycler_row_otel,parent,false)
        return OtelAdapter.OtelViewHolder(view)

    }

    override fun onBindViewHolder(holder: OtelViewHolder, position: Int) {

        holder.itemView.findViewById<TextView>(R.id.recycler_row_otelad).text = otelListesi.get(position).otelAdi
        holder.itemView.findViewById<AppCompatImageView>(R.id.recycler_row_otelresim).gorselYukle(otelListesi.get(position).otelGorseli)

        holder.itemView.setOnClickListener {
            val intent = Intent(holder.itemView.context, OtelDetayiActivity::class.java)
            intent.putExtra("ad",otelListesi.get(position).otelAdi)
            intent.putExtra("id",otelListesi.get(position).otelId)
            holder.itemView.context.startActivity(intent)

        }


    }


    override fun getItemCount(): Int {
        return otelListesi.size
    }


}