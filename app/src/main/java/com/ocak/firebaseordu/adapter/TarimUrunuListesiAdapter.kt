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
import com.ocak.firebaseordu.model.TarimUrunu
import com.ocak.firebaseordu.view.TarimUrunuDetayiActivity
import com.squareup.picasso.Picasso
import android.widget.TextView
import androidx.appcompat.widget.AppCompatImageView

class TarimUrunuListesiAdapter (var tarimUrunuList : ArrayList<TarimUrunu>) : RecyclerView.Adapter<TarimUrunuListesiAdapter.TarimUrunuListesiViewHolder>(){

    var database = FirebaseFirestore.getInstance()

    class TarimUrunuListesiViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView){


    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TarimUrunuListesiViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val view= inflater.inflate(R.layout.recycler_row_tarimurunu,parent,false)
        return TarimUrunuListesiAdapter.TarimUrunuListesiViewHolder(view)

    }

    override fun onBindViewHolder(holder: TarimUrunuListesiViewHolder, position: Int) {

        holder.itemView.findViewById<TextView>(R.id.recycler_row_tarimurunu_ad).text = tarimUrunuList.get(position).tarimTuru
        PuanRozeti.goster(holder.itemView, "TarimUrunleri", tarimUrunuList.get(position).tarimUrunuId)
        holder.itemView.findViewById<AppCompatImageView>(R.id.recycler_row_tarimurunu_resim).gorselYukle(tarimUrunuList.get(position).tarimUrunuGorseli)

        holder.itemView.setOnClickListener {
            val intent = Intent(holder.itemView.context, TarimUrunuDetayiActivity::class.java)
            intent.putExtra("ad",tarimUrunuList.get(position).tarimTuru)
            intent.putExtra("id",tarimUrunuList.get(position).tarimUrunuId)
            holder.itemView.context.startActivity(intent)

        }


    }


    override fun getItemCount(): Int {
        return tarimUrunuList.size
    }


}

