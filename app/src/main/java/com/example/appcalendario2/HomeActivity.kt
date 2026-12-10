package com.example.appcalendario2

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class HomeActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_home)
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // ==================== CÓDIGO DE NAVEGAÇÃO ====================

        // 1. Procurar as opções da barra pelo ID que demos no XML
        val navCalendario = findViewById<View>(R.id.nav_calendario)
        val navLembretes = findViewById<View>(R.id.nav_lembretes)
        val navCriacao = findViewById<View>(R.id.nav_criacao)

        // 2. Programar o clique para ir para a tela de Calendário
        navCalendario?.setOnClickListener {
            val intent = Intent(this, calendario::class.java)
            startActivity(intent)
        }

        // 3. Programar o clique para ir para a tela de Lembretes
        navLembretes?.setOnClickListener {
            val intent = Intent(this, lembretes::class.java)
            startActivity(intent)
        }

        // 4. Programar o clique para ir para a tela de Criação de Lembrete
        navCriacao?.setOnClickListener {
            val intent = Intent(this, criacao::class.java)
            startActivity(intent)
        }
    }
}