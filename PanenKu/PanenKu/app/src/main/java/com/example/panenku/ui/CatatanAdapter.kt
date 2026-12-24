package com.example.panenku.ui

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.panenku.R
import com.example.panenku.data.Catatan
import com.example.panenku.data.Jenis
import com.example.panenku.data.Kategori
import com.example.panenku.databinding.ItemCatatanBinding
import com.example.panenku.work.Format

class CatatanAdapter(private val onHapus: (Catatan) -> Unit) :
    ListAdapter<Catatan, CatatanAdapter.VH>(Diff) {

    class VH(val b: ItemCatatanBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemCatatanBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) {
        val c = getItem(position)
        val ctx = holder.itemView.context
        fun warna(id: Int) = ContextCompat.getColor(ctx, id)

        val qty = if (c.jumlah > 0) {
            val j = if (c.jumlah % 1.0 == 0.0) c.jumlah.toLong().toString() else c.jumlah.toString()
            "$j ${c.satuan}".trim()
        } else ""

        with(holder.b) {
            tvNama.text = c.nama
            tvInfo.text = listOf(Format.tanggal(c.tanggal), qty).filter { it.isNotEmpty() }.joinToString(" • ")

            val ternak = c.kategori == Kategori.TERNAK
            tvIcon.text = if (ternak) "🐔" else "🌱"
            tvIcon.backgroundTintList =
                ColorStateList.valueOf(warna(if (ternak) R.color.pk_ternak_bg else R.color.pk_kebun_bg))

            val (label, resWarna) = when (c.jenis) {
                Jenis.BIAYA -> "Biaya" to R.color.pk_biaya
                Jenis.PENJUALAN -> "Penjualan" to R.color.pk_jual
                else -> "Panen" to R.color.pk_panen
            }
            tvBadge.text = label
            tvBadge.backgroundTintList = ColorStateList.valueOf(warna(resWarna))

            tvNilai.text = when (c.jenis) {
                Jenis.BIAYA -> "- ${Format.rupiah(c.nominal)}"
                Jenis.PENJUALAN -> "+ ${Format.rupiah(c.nominal)}"
                else -> qty.ifEmpty { "-" }
            }
            tvNilai.setTextColor(warna(resWarna))
            btnHapus.setOnClickListener { onHapus(c) }
        }
    }

    object Diff : DiffUtil.ItemCallback<Catatan>() {
        override fun areItemsTheSame(a: Catatan, b: Catatan) = a.id == b.id
        override fun areContentsTheSame(a: Catatan, b: Catatan) = a == b
    }
}
