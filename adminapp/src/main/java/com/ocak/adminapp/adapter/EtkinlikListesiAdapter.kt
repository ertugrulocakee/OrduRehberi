package com.ocak.adminapp.adapter

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore
import com.ocak.adminapp.R
import com.ocak.adminapp.model.Etkinlik

import com.ocak.adminapp.view.EtkinlikDetayiActivity

import com.squareup.picasso.Picasso
import android.widget.Button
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
        Picasso.get().load(etkinlikList.get(position).etkinlikGorseli).into(holder.itemView.findViewById<AppCompatImageView>(R.id.recycler_row_etkinlik_resim))

        holder.itemView.setOnClickListener {
            val intent = Intent(holder.itemView.context, EtkinlikDetayiActivity::class.java)
            intent.putExtra("ad",etkinlikList.get(position).etkinlikAdi)
            intent.putExtra("id",etkinlikList.get(position).etkinlikId)
            holder.itemView.context.startActivity(intent)

        }


        holder.itemView.findViewById<Button>(R.id.silEtkinlikButonu).setOnClickListener {

            val string = etkinlikList.get(position).etkinlikId

            database.collection("KulturSanatEtkinlikleri").document(string).delete().addOnCompleteListener {
                if (it.isSuccessful) {
                    Toast.makeText(holder.itemView.context, "Seçilen etkinlik başarıyla silindi", Toast.LENGTH_LONG).show()
                }
            }.addOnFailureListener {
                Toast.makeText(holder.itemView.context, it.localizedMessage, Toast.LENGTH_LONG).show()
            }



        }


    }


    override fun getItemCount(): Int {
        return etkinlikList.size
    }


}
