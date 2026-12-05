package com.ocak.firebaseordu.ui.seyahat

import com.ocak.firebaseordu.R
import com.ocak.firebaseordu.domain.model.RestorantYorumlari
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import android.widget.Button
import android.widget.TextView


class RestorantYorumlariAdapter (var restorantYorumlari : ArrayList<RestorantYorumlari>) : RecyclerView.Adapter<RestorantYorumlariAdapter.RestorantYorumlariViewHolder>(){

    var database = FirebaseFirestore.getInstance()
    var auth = FirebaseAuth.getInstance()

    class RestorantYorumlariViewHolder(itemView : View) : RecyclerView.ViewHolder(itemView){


    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RestorantYorumlariViewHolder {

        val inflater = LayoutInflater.from(parent.context)
        val view= inflater.inflate(R.layout.recycler_restorant_yorumlari,parent,false)
        return RestorantYorumlariAdapter.RestorantYorumlariViewHolder(view)


    }

    override fun onBindViewHolder(holder: RestorantYorumlariViewHolder, position: Int) {

        holder.itemView.findViewById<TextView>(R.id.reycler_row_restorant_yorumlari_kullanici).text=restorantYorumlari.get(position).kullaniciAdi
        holder.itemView.findViewById<TextView>(R.id.reycler_row_restorant_yorumlari_yorum).text=restorantYorumlari.get(position).restorantYorumu
        holder.itemView.findViewById<TextView>(R.id.reycler_row_restorant_yorumlari_puan).text=restorantYorumlari.get(position).restorantPuan


        val guncelKullanici = auth.currentUser?.uid.toString()
        if (guncelKullanici.equals(restorantYorumlari.get(position).kullaniciUid)) {

            holder.itemView.findViewById<Button>(R.id.restorantYorumuSil).visibility = View.VISIBLE

            holder.itemView.findViewById<Button>(R.id.restorantYorumuSil).setOnClickListener {

                val restorantYorumKimligi = restorantYorumlari.get(position).restorantYorumId
                val restorantKimligi = restorantYorumlari.get(position).restorantId


                database.collection("Restorantlar").document(restorantKimligi)
                    .collection("RestorantYorumlari").document(restorantYorumKimligi).delete()
                    .addOnCompleteListener {

                        if (it.isSuccessful) {
                            Toast.makeText(
                                holder.itemView.context,
                                "Yorum başarıyla silindi.",
                                Toast.LENGTH_SHORT
                            ).show()

                        }

                    }.addOnFailureListener {
                    Toast.makeText(holder.itemView.context, it.localizedMessage, Toast.LENGTH_SHORT)
                        .show()
                }


            }
        }else{
            holder.itemView.findViewById<Button>(R.id.restorantYorumuSil).visibility = View.GONE
        }


    }

    override fun getItemCount(): Int {
        return  restorantYorumlari.size
    }


}
