package com.coletor.produtividade

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import com.coletor.produtividade.data.ScanRecord
import com.coletor.produtividade.databinding.ItemScanBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ScanAdapter(
    private val onItemClick: ((ScanRecord) -> Unit)? = null
) : ListAdapter<ScanRecord, ScanAdapter.ScanViewHolder>(DiffCallback) {

    private val formatoHora = SimpleDateFormat("HH:mm:ss", Locale("pt", "BR"))

    class ScanViewHolder(val binding: ItemScanBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ScanViewHolder {
        val binding = ItemScanBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ScanViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ScanViewHolder, position: Int) {
        val item = getItem(position)
        val context = holder.itemView.context
        val hora = formatoHora.format(Date(item.timestamp))
        holder.binding.tvHora.text = hora
        holder.binding.tvCdb.text = context.getString(R.string.cdb_valor, item.cdb)
        holder.binding.tvOs.text = context.getString(R.string.os_valor, item.os)
        holder.binding.tvEan.text = context.getString(R.string.ean_valor, item.ean)
        holder.binding.tvQtdCaixas.text = context.getString(R.string.qtd_caixas_valor, item.quantidadeCaixas.toString())
        val descricaoCaixas = context.resources.getQuantityString(
            R.plurals.descricao_registro_caixas,
            item.quantidadeCaixas,
            item.quantidadeCaixas
        )
        holder.itemView.contentDescription = context.getString(
            R.string.descricao_registro,
            hora,
            item.cdb,
            item.os,
            item.ean
        ) + ", " + descricaoCaixas

        // Toque no card abre edição
        holder.itemView.setOnClickListener {
            onItemClick?.invoke(item)
        }
    }

    fun atualizar(novosItens: List<ScanRecord>) {
        submitList(novosItens.toList())
    }

    private object DiffCallback : DiffUtil.ItemCallback<ScanRecord>() {
        override fun areItemsTheSame(oldItem: ScanRecord, newItem: ScanRecord): Boolean = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: ScanRecord, newItem: ScanRecord): Boolean = oldItem == newItem
    }
}
