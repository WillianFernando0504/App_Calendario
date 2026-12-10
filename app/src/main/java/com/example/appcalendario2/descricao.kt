package com.example.appcalendario2

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class descricao : AppCompatActivity() {

    private var lembreteId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_descricao)
        
        val viewPrincipal = findViewById<View>(android.R.id.content)
        ViewCompat.setOnApplyWindowInsetsListener(viewPrincipal) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // 1. Pegar o ID do lembrete que a tela anterior nos enviou
        lembreteId = intent.getStringExtra("LEMBRETE_ID")

        // 2. Carregar os dados na tela
        carregarDados()

        // 3. Configurar o botão Voltar
        findViewById<View>(R.id.btnVoltar)?.setOnClickListener {
            finish()
        }

        // 4. Configurar o botão Apagar (Delete)
        findViewById<View>(R.id.btnApagar)?.setOnClickListener {
            lembreteId?.let { id ->
                if (id != "ENFEITE_ANIVERSARIO") {
                    LembreteRepository.apagar(id)
                    Toast.makeText(this, "Lembrete apagado", Toast.LENGTH_SHORT).show()
                    finish() // Volta para a tela de lembretes
                } else {
                    Toast.makeText(this, "Não é possível apagar o lembrete de enfeite", Toast.LENGTH_SHORT).show()
                }
            }
        }

        // 5. Configurar o botão Editar (Update)
        findViewById<View>(R.id.btnEditar)?.setOnClickListener {
            lembreteId?.let { id ->
                if (id != "ENFEITE_ANIVERSARIO") {
                    // Busca o lembrete atual para passar os dados completos
                    val lembrete = LembreteRepository.listaLembretes.find { it.id == id }
                    
                    // Abre a tela de criação em "modo edição" passando todos os dados
                    val intent = Intent(this, criacao::class.java).apply {
                        putExtra("LEMBRETE_ID", id)
                        putExtra("LEMBRETE_TITULO", lembrete?.titulo)
                        putExtra("LEMBRETE_DATA", lembrete?.data)
                        putExtra("LEMBRETE_DESCRICAO", lembrete?.descricao)
                    }
                    startActivity(intent)
                    finish() // Fecha esta tela de detalhes
                } else {
                    Toast.makeText(this, "Não é possível editar o lembrete de enfeite", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun carregarDados() {
        val id = lembreteId ?: return

        // Se for o enfeite, usamos dados fixos
        if (id == "ENFEITE_ANIVERSARIO") {
            findViewById<TextView>(R.id.tvDescDataDia)?.text = "27"
            findViewById<TextView>(R.id.tvDescDataMes)?.text = "Out"
            findViewById<TextView>(R.id.tvDescTitulo)?.text = "aniversário"
            findViewById<TextView>(R.id.tvDescricaoTexto)?.text = "No dia 27 de outubro você tem o aniversário do seu amigo para ir, o aniversário é ao meio-dia"
            return
        }

        // Caso contrário, buscamos no nosso "Banco de Dados"
        val lembrete = LembreteRepository.listaLembretes.find { it.id == id }
        lembrete?.let {
            val partesData = it.data.split("/")
            if (partesData.size >= 2) {
                findViewById<TextView>(R.id.tvDescDataDia)?.text = partesData[0]
                findViewById<TextView>(R.id.tvDescDataMes)?.text = partesData[1]
            } else {
                findViewById<TextView>(R.id.tvDescDataDia)?.text = it.data
                findViewById<TextView>(R.id.tvDescDataMes)?.text = ""
            }
            findViewById<TextView>(R.id.tvDescTitulo)?.text = it.titulo
            findViewById<TextView>(R.id.tvDescricaoTexto)?.text = it.descricao
        }
    }
}