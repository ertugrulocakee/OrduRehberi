package com.ocak.firebaseordu

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.ocak.firebaseordu.adapter.OrduDeneyimleriRecyclerAdapter
import com.ocak.firebaseordu.model.Post
import com.ocak.firebaseordu.view.OrduDeneyimPaylasActivity
import com.ocak.firebaseordu.databinding.FragmentGezikitabiFragmentBinding


class gezikitabi_fragment : Fragment() {

    private var _binding: FragmentGezikitabiFragmentBinding? = null
    private val binding get() = _binding!!


    private  lateinit var  auth : FirebaseAuth
    private  lateinit var database : FirebaseFirestore
    private  lateinit var recyclerAdapter: OrduDeneyimleriRecyclerAdapter

    var postListesi = ArrayList<Post>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)


    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentGezikitabiFragmentBinding.inflate(inflater, container, false)
        return binding.root
    }



    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {

        auth= FirebaseAuth.getInstance()
        database= FirebaseFirestore.getInstance()


        verileriAl()


        activity?.let {
            val layoutManager = LinearLayoutManager(it)
            binding.recyclerView.layoutManager = layoutManager
            recyclerAdapter = OrduDeneyimleriRecyclerAdapter(it,postListesi)
            binding.recyclerView.adapter = recyclerAdapter
        }



        binding.swipeRefreshLayout.setOnRefreshListener(SwipeRefreshLayout.OnRefreshListener {

            verileriAl()

            binding.swipeRefreshLayout.isRefreshing = false

        })


        binding.buttonAdd.setOnClickListener{
            activity?.let {

                val intent= Intent(it, OrduDeneyimPaylasActivity::class.java)
                startActivity(intent)
            }
        }

        super.onViewCreated(view, savedInstanceState)
    }


    companion object {
        fun newInstance(): gezikitabi_fragment {

            val fragment = gezikitabi_fragment()

            return fragment
        }
    }


    fun verileriAl(){

        activity?.let {

            database.collection("Post").whereEqualTo("deneyimTuru","Gezi Kitabı").orderBy("tarih", Query.Direction.DESCENDING).addSnapshotListener { snapshot, exception ->
                if(exception !=null){
                    Toast.makeText(it,exception.localizedMessage, Toast.LENGTH_LONG).show()
                }else{
                    if(snapshot != null){
                        if(snapshot.isEmpty == false){

                            val documents = snapshot.documents

                            postListesi.clear()

                            for (document in documents){

                                val yorum = document.getString("yorum").orEmpty()
                                val puan = document.getString("puan").orEmpty()
                                val gorselUrl = document.getString("gorselurl").orEmpty()
                                val kullaniciAdi  = document.getString("kullaniciadi").orEmpty()
                                val kullaniciGorseli = document.getString("kullaniciresmi").orEmpty()
                                val kullaniciOnay = document.getString("onaykutusu").orEmpty()
                                val kullaniciPuan = "Deneyim puanım:"+" "+puan
                                val kullaniciUid = document.getString("uid").orEmpty()
                                val postId = document.id

                                val indirilenPost = Post(kullaniciOnay, kullaniciAdi, gorselUrl, kullaniciGorseli, yorum,kullaniciPuan,kullaniciUid,postId)
                                postListesi.add(indirilenPost)


                            }

                            recyclerAdapter.notifyDataSetChanged()

                        }


                    }
                }


            }

        }


    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
