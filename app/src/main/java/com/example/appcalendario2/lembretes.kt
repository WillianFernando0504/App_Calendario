package com.example.appcalendario2

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class lembretes : AppCompatActivity() {

    private lateinit var adapter: LembreteAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_lembretes)
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // ==================== CONFIGURAÇÃO DO RECYCLERVIEW ====================
        val rvLembretes = findViewById<RecyclerView>(R.id.rvLembretes)
        
        // Inicializa o adapter com a lista atual (vazia inicialmente) e a ação de clique
        adapter = LembreteAdapter(LembreteRepository.listaLembretes) { lembrete ->
            val intent = Intent(this, descricao::class.java).apply {
                putExtra("LEMBRETE_ID", lembrete.id)
            }
            startActivity(intent)
        }

        rvLembretes.layoutManager = LinearLayoutManager(this)
        rvLembretes.adapter = adapter

        // ==================== CÓDIGO DO CRUD: ESCUTAR O FIREBASE ====================
        
        // Chamamos a função que fica vigiando o banco de dados. 
        // Toda vez que algo mudar lá, o Firebase avisa e o adapter atualiza a tela!
        LembreteRepository.iniciarEscuta {
            adapter.atualizarDados(LembreteRepository.listaLembretes)
        }

        // ==================== NAVEGAÇÃO SUPERIOR ====================
        configurarNavegacao()
    }

    private fun configurarNavegacao() {
        findViewById<View>(R.id.nav_calendario)?.setOnClickListener {
            startActivity(Intent(this, calendario::class.java))
        }
        findViewById<View>(R.id.nav_home)?.setOnClickListener {
            startActivity(Intent(this, HomeActivity::class.java))
        }
        findViewById<View>(R.id.nav_criacao)?.setOnClickListener {
            startActivity(Intent(this, criacao::class.java))
        }
    }
}