package com.example.panenku.ui

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.example.panenku.R
import com.example.panenku.databinding.FragmentRekapBinding
import com.example.panenku.work.Format
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class RekapFragment : Fragment(R.layout.fragment_rekap) {
    private val vm: PanenViewModel by activityViewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val b = FragmentRekapBinding.bind(view)
        vm.totalBiaya.observe(viewLifecycleOwner) { b.tvBiaya.text = Format.rupiah(it) }
        vm.totalPenjualan.observe(viewLifecycleOwner) { b.tvPenjualan.text = Format.rupiah(it) }
        vm.selisih.observe(viewLifecycleOwner) {
            val untung = it >= 0
            b.tvSelisih.text = Format.rupiah(it)
            b.tvStatus.text = if (untung) "Untung 🎉" else "Rugi"
            b.cardSelisih.setCardBackgroundColor(
                ContextCompat.getColor(requireContext(), if (untung) R.color.pk_primary else R.color.pk_biaya)
            )
        }
        vm.pesan.observe(viewLifecycleOwner) {
            it?.let { msg -> Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show(); vm.pesanDibaca() }
        }
        b.btnHapusSemua.setOnClickListener {
            MaterialAlertDialogBuilder(requireContext())
                .setTitle("Hapus semua catatan?")
                .setMessage("Semua catatan akan dihapus dan tidak bisa dikembalikan.")
                .setNegativeButton("Batal", null)
                .setPositiveButton("Hapus") { _, _ -> vm.hapusSemua() }
                .show()
        }
        b.btnTes.setOnClickListener {
            vm.tesPengingat()
            Toast.makeText(requireContext(), "Pekerjaan dijalankan, tunggu notifikasi", Toast.LENGTH_SHORT).show()
        }
    }
}
