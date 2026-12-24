package com.example.panenku.ui

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.panenku.R
import com.example.panenku.data.Jenis
import com.example.panenku.data.Kategori
import com.example.panenku.databinding.FragmentTambahBinding
import com.example.panenku.work.Format
import com.google.android.material.datepicker.MaterialDatePicker

class TambahFragment : Fragment(R.layout.fragment_tambah) {
    private val vm: PanenViewModel by activityViewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val b = FragmentTambahBinding.bind(view)

        vm.tanggal.observe(viewLifecycleOwner) { b.btnTanggal.text = Format.tanggal(it) }

        b.btnTanggal.setOnClickListener {
            val picker = MaterialDatePicker.Builder.datePicker().setSelection(vm.tanggal.value).build()
            picker.addOnPositiveButtonClickListener { vm.setTanggal(it) }
            picker.show(childFragmentManager, "tanggal")
        }

        b.btnSimpan.setOnClickListener {
            val jenis = when (b.cgJenis.checkedChipId) {
                R.id.chipPanen -> Jenis.PANEN
                R.id.chipJual -> Jenis.PENJUALAN
                else -> Jenis.BIAYA
            }
            val kategori = if (b.cgKategori.checkedChipId == R.id.chipTernakForm) Kategori.TERNAK else Kategori.KEBUN
            vm.simpan(
                jenis, kategori,
                b.etNama.text.toString(),
                b.etJumlah.text.toString(),
                b.etSatuan.text.toString(),
                b.etNominal.text.toString()
            )
        }

        vm.pesan.observe(viewLifecycleOwner) {
            it?.let { msg -> Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show(); vm.pesanDibaca() }
        }
        vm.tersimpan.observe(viewLifecycleOwner) {
            if (it) {
                vm.tersimpanDibaca()
                Toast.makeText(requireContext(), "Tersimpan", Toast.LENGTH_SHORT).show()
                findNavController().popBackStack()
            }
        }
    }
}
