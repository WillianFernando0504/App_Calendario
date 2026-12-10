package com.example.appcalendario2

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class LembreteAdapter(
    private var lista: List<Lembrete>,
    private val aoClicar: (Lembrete) -> Unit
) : RecyclerView.Adapter<LembreteAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvDia: TextView = view.findViewById(R.id.tvDia)
        val tvMes: TextView = view.findViewById(R.id.tvMes)
        val tvTitulo: TextView = view.findViewById(R.id.tvLembreteTitulo)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_lembrete, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val lembrete = lista[position]
        
        val partes = lembrete.data.split("/")
        holder.tvDia.text = partes.getOrNull(0) ?: lembrete.data
        holder.tvMes.text = partes.getOrNull(1) ?: ""
        
        holder.tvTitulo.text = lembrete.titulo
        
        holder.itemView.setOnClickListener { aoClicar(lembrete) }
    }

    override fun getItemCount() = lista.size

    fun atualizarDados(novaLista: List<Lembrete>) {
        this.lista = novaLista
        notifyDataSetChanged()
    }
}