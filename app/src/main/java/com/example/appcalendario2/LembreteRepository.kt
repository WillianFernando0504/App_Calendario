package com.example.appcalendario2

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener

data class Lembrete(
    var id: String = "",
    var titulo: String = "",
    var data: String = "",
    var descricao: String = ""
)

object LembreteRepository {

    private val auth = FirebaseAuth.getInstance()
    // Referência para o banco de dados do Firebase
    private fun getDbRef() = FirebaseDatabase.getInstance().getReference("usuarios")
        .child(auth.currentUser?.uid ?: "visitante")
        .child("lembretes")

    val listaLembretes = mutableListOf<Lembrete>()

    // Função para escutar as mudanças no Firebase em tempo real
    fun iniciarEscuta(onMudanca: () -> Unit) {
        getDbRef().addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                listaLembretes.clear()
                for (item in snapshot.children) {
                    val lembrete = item.getValue(Lembrete::class.java)
                    lembrete?.let { 
                        it.id = item.key ?: ""
                        listaLembretes.add(it) 
                    }
                }
                onMudanca() // Avisa a tela para se atualizar
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }

    fun adicionar(titulo: String, data: String, descricao: String) {
        val novoLembrete = Lembrete("", titulo, data, descricao)
        getDbRef().push().setValue(novoLembrete)
    }

    fun apagar(id: String) {
        getDbRef().child(id).removeValue()
    }

    fun atualizar(id: String, novoTitulo: String, novaData: String, novaDescricao: String) {
        val updates = mapOf(
            "titulo" to novoTitulo,
            "data" to novaData,
            "descricao" to novaDescricao
        )
        getDbRef().child(id).updateChildren(updates)
    }
}