package com.ocak.adminapp.ui.deneyim

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.ocak.adminapp.databinding.FragmentDeneyimlerBinding
import com.ocak.adminapp.domain.model.Deneyim
import com.ocak.adminapp.domain.model.DeneyimSekmesi
import com.ocak.adminapp.ui.ortak.EkranOlayi
import com.ocak.adminapp.ui.ortak.kisaMesaj
import com.ocak.adminapp.ui.ortak.toplaGorunum
import dagger.hilt.android.AndroidEntryPoint

/** Ana ekrandaki her sekme: o turdeki deneyimler, silme ve "paylas" dugmesi. */
@AndroidEntryPoint
class DeneyimlerFragment : Fragment() {

    private var _b: FragmentDeneyimlerBinding? = null
    private val b get() = _b!!
    private val vm: DeneyimlerViewModel by viewModels()
    private val adapter = DeneyimAdapter(::silmeyiOnayla)
    private var sonHata: String? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _b = FragmentDeneyimlerBinding.inflate(inflater, container, false)
        return b.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        b.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        b.recyclerView.adapter = adapter
        // Liste canli dinlenir; cekip birakmak yalnizca gostergeyi kapatir.
        b.swipeRefreshLayout.setOnRefreshListener { b.swipeRefreshLayout.isRefreshing = false }
        b.buttonAdd.setOnClickListener { startActivity(Intent(requireContext(), OrduDeneyimPaylasmaActivity::class.java)) }

        toplaGorunum(vm.durum) { d ->
            b.swipeRefreshLayout.isRefreshing = d.yukleniyor
            adapter.submitList(d.deneyimler)
            b.bosMesaj.visibility = if (d.bos) View.VISIBLE else View.GONE
            if (d.hata != null && d.hata != sonHata) kisaMesaj(d.hata)
            sonHata = d.hata
        }
        toplaGorunum(vm.olaylar) { o ->
            when (o) {
                is EkranOlayi.Mesaj -> Toast.makeText(requireContext(), o.metin, Toast.LENGTH_SHORT).show()
                EkranOlayi.Kapat -> Unit
            }
        }
    }

    private fun silmeyiOnayla(d: Deneyim) {
        AlertDialog.Builder(requireContext())
            .setTitle("Deneyim silinsin mi?")
            .setMessage("${d.kullaniciAdi.ifBlank { "Bu kullanıcı" }} tarafından paylaşılan deneyim kalıcı olarak silinecek.")
            .setNegativeButton("Vazgeç", null)
            .setPositiveButton("Sil") { _, _ -> vm.sil(d) }
            .show()
    }

    override fun onDestroyView() {
        b.recyclerView.adapter = null
        _b = null
        super.onDestroyView()
    }

    companion object {
        fun yeni(sekme: DeneyimSekmesi) = DeneyimlerFragment().apply {
            arguments = bundleOf(DeneyimlerViewModel.EK_SEKME to sekme.name)
        }
    }
}
