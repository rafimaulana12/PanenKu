package com.example.panenku.ui

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.panenku.R
import com.example.panenku.data.Kategori
import com.example.panenku.databinding.FragmentListBinding
import com.example.panenku.work.Format

class ListFragment : Fragment(R.layout.fragment_list) {
    private val vm: PanenViewModel by activityViewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val b = FragmentListBinding.bind(view)
        val adapter = CatatanAdapter { vm.hapus(it) }
        b.rvCatatan.adapter = adapter

        vm.daftar.observe(viewLifecycleOwner) {
            adapter.submitList(it)
            b.progress.visibility = View.GONE
            b.layoutKosong.visibility = if (it.isEmpty()) View.VISIBLE else View.GONE
        }
        vm.selisih.observe(viewLifecycleOwner) { b.tvSaldo.text = Format.rupiah(it) }
        vm.pesan.observe(viewLifecycleOwner) {
            it?.let { msg -> Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show(); vm.pesanDibaca() }
        }
        b.chipGroup.setOnCheckedStateChangeListener { _, ids ->
            vm.setFilter(
                when (ids.firstOrNull()) {
                    R.id.chipKebun -> Kategori.KEBUN
                    R.id.chipTernak -> Kategori.TERNAK
                    else -> Kategori.SEMUA
                }
            )
        }
        b.fabTambah.setOnClickListener { findNavController().navigate(R.id.action_list_to_tambah) }
    }
}
