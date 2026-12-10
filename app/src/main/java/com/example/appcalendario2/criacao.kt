package com.example.appcalendario2

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.util.Calendar
import java.util.Locale

class criacao : AppCompatActivity() {

    private var lembreteIdEdicao: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_criacao)
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // ==================== CÓDIGO DO CRUD: LETRA C (CREATE) e U (UPDATE) ====================

        val campoTitulo = findViewById<EditText>(R.id.etTitulo)
        val campoData = findViewById<EditText>(R.id.etData)
        val campoDescricao = findViewById<EditText>(R.id.etDescricao)
        val botaoSalvar = findViewById<View>(R.id.btnSalvar)

        campoData.isFocusable = false
        campoData.isClickable = true
        
        campoData.setOnClickListener {
            val calendarioAtual = Calendar.getInstance()
            val ano = calendarioAtual.get(Calendar.YEAR)
            val mes = calendarioAtual.get(Calendar.MONTH)
            val dia = calendarioAtual.get(Calendar.DAY_OF_MONTH)

            val datePickerDialog = DatePickerDialog(this, { _, anoSelecionado, mesSelecionado, diaSelecionado ->
                val mesesSiglas = arrayOf("Jan", "Fev", "Mar", "Abr", "Mai", "Jun", "Jul", "Ago", "Set", "Out", "Nov", "Dez")
                val siglaMes = mesesSiglas[mesSelecionado]
                
                // Formato: DD/Sigla/ANO (Ex: 12/Set/2026)
                val dataFormatada = String.format(Locale.getDefault(), "%02d/%s/%d", diaSelecionado, siglaMes, anoSelecionado)
                campoData.setText(dataFormatada)
            }, ano, mes, dia)

            datePickerDialog.show()
        }

        lembreteIdEdicao = intent.getStringExtra("LEMBRETE_ID")
        if (lembreteIdEdicao != null) {
            campoTitulo.setText(intent.getStringExtra("LEMBRETE_TITULO"))
            campoData.setText(intent.getStringExtra("LEMBRETE_DATA"))
            campoDescricao.setText(intent.getStringExtra("LEMBRETE_DESCRICAO"))
            
            if (botaoSalvar is Button) {
                botaoSalvar.text = "Atualizar"
            } else if (botaoSalvar is TextView) {
                botaoSalvar.text = "Atualizar"
            }
        }

        botaoSalvar?.setOnClickListener {
            val tituloDigitado = campoTitulo.text.toString().trim()
            val dataDigitada = campoData.text.toString().trim()
            val descricaoDigitada = campoDescricao.text.toString().trim()

            if (tituloDigitado.isEmpty() || dataDigitada.isEmpty()) {
                Toast.makeText(this, "Por favor, preencha o Título e a Data!", Toast.LENGTH_SHORT).show()
            } else {
                val idEdicao = lembreteIdEdicao
                if (idEdicao != null) {
                    LembreteRepository.atualizar(idEdicao, tituloDigitado, dataDigitada, descricaoDigitada)
                    Toast.makeText(this, "Lembrete atualizado com sucesso!", Toast.LENGTH_SHORT).show()
                } else {
                    LembreteRepository.adicionar(tituloDigitado, dataDigitada, descricaoDigitada)
                    Toast.makeText(this, "Lembrete salvo com sucesso!", Toast.LENGTH_SHORT).show()
                }

                val intent = Intent(this, lembretes::class.java)
                startActivity(intent)
                finish()
            }
        }

        val navCalendario = findViewById<View>(R.id.nav_calendario)
        val navHome = findViewById<View>(R.id.nav_home)
        val navLembretes = findViewById<View>(R.id.nav_lembretes)

        navCalendario?.setOnClickListener {
            val intent = Intent(this, calendario::class.java)
            startActivity(intent)
        }

        navHome?.setOnClickListener {
            val intent = Intent(this, HomeActivity::class.java)
            startActivity(intent)
        }

        navLembretes?.setOnClickListener {
            val intent = Intent(this, lembretes::class.java)
            startActivity(intent)
        }
    }
}