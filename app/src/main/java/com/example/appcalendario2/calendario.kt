package com.example.appcalendario2

import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.GridLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.util.Calendar

class calendario : AppCompatActivity() {

    private lateinit var tvMonthYear: TextView
    private lateinit var gridCalendar: GridLayout
    private lateinit var containerLembretes: LinearLayout
    
    private var dataExibicao = Calendar.getInstance()
    private val mesesNomes = arrayOf("Janeiro", "Fevereiro", "Março", "Abril", "Maio", "Junho", "Julho", "Agosto", "Setembro", "Outubro", "Novembro", "Dezembro")
    private val mesesSiglas = arrayOf("Jan", "Fev", "Mar", "Abr", "Mai", "Jun", "Jul", "Ago", "Set", "Out", "Nov", "Dez")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_calendario)
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        tvMonthYear = findViewById(R.id.tvMonthYear)
        gridCalendar = findViewById(R.id.gridCalendar)
        containerLembretes = findViewById(R.id.llLembretesMes)

        // Configurar botões de navegação
        findViewById<ImageView>(R.id.btnPrevMonth).setOnClickListener {
            mudarMes(-1)
        }
        findViewById<ImageView>(R.id.btnNextMonth).setOnClickListener {
            mudarMes(1)
        }

        configurarNavegacaoSuperior()
        atualizarCalendario()
    }

    override fun onResume() {
        super.onResume()
        atualizarCalendario()
    }

    private fun mudarMes(direcao: Int) {
        dataExibicao.add(Calendar.MONTH, direcao)
        
        // Limite: Dezembro de 2027
        val dataLimite = Calendar.getInstance()
        dataLimite.set(2027, Calendar.DECEMBER, 31)
        
        if (dataExibicao.after(dataLimite)) {
            dataExibicao.set(2027, Calendar.DECEMBER, 1)
        }
        
        atualizarCalendario()
    }

    private fun atualizarCalendario() {
        val mes = dataExibicao.get(Calendar.MONTH)
        val ano = dataExibicao.get(Calendar.YEAR)
        
        tvMonthYear.text = "${mesesNomes[mes]} $ano"
        
        desenharGridDias(mes, ano)
        atualizarListaLembretes(mes, ano)
    }

    private fun desenharGridDias(mes: Int, ano: Int) {
        gridCalendar.removeAllViews()
        
        // Cabeçalhos (D, S, T, Q, Q, S, S)
        val diasSemana = arrayOf("DOM", "SEG", "TER", "QUA", "QUI", "SEX", "SAB")
        for (dia in diasSemana) {
            val tv = TextView(this).apply {
                text = dia
                textSize = 10f
                gravity = android.view.Gravity.CENTER
                setTextColor(if (dia == "DOM" || dia == "SAB") 0xFFE53935.toInt() else 0xFF666666.toInt())
                layoutParams = GridLayout.LayoutParams().apply {
                    width = 0
                    columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                    setMargins(0, 10, 0, 10)
                }
            }
            gridCalendar.addView(tv)
        }

        val cal = Calendar.getInstance()
        cal.set(ano, mes, 1)
        val primeiroDiaSemana = cal.get(Calendar.DAY_OF_WEEK) - 1 // 0 = Domingo
        val diasNoMes = cal.getActualMaximum(Calendar.DAY_OF_MONTH)

        // Espaços vazios antes do dia 1
        for (i in 0 until primeiroDiaSemana) {
            gridCalendar.addView(View(this).apply {
                layoutParams = GridLayout.LayoutParams().apply {
                    width = 0
                    columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                }
            })
        }

        // Dias do mês
        for (dia in 1..diasNoMes) {
            val tv = TextView(this).apply {
                text = dia.toString()
                textSize = 20f
                gravity = android.view.Gravity.CENTER
                setTypeface(null, Typeface.BOLD)
                
                // Cor roxa padrão, vermelha no domingo
                val diaSemana = (primeiroDiaSemana + dia - 1) % 7
                setTextColor(if (diaSemana == 0) 0xFFE53935.toInt() else 0xFF6100E0.toInt())
                
                layoutParams = GridLayout.LayoutParams().apply {
                    width = 0
                    columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                    setMargins(0, 8, 0, 8)
                }
            }
            gridCalendar.addView(tv)
        }
    }

    private fun atualizarListaLembretes(mes: Int, ano: Int) {
        containerLembretes.removeAllViews()
        val siglaMesBusca = mesesSiglas[mes]
        
        // Filtra lembretes que batem com o mês e ano exibidos
        val lembretesFiltrados = LembreteRepository.listaLembretes.filter { lembrete ->
            val partes = lembrete.data.split("/")
            // Esperamos formato DD/Mes ou DD/Mes/Ano
            val mesLembrete = partes.getOrNull(1)
            val anoLembrete = partes.getOrNull(2)
            
            val mesBate = mesLembrete == siglaMesBusca
            val anoBate = if (anoLembrete != null) anoLembrete == ano.toString() else true // Se não tiver ano, assume o atual (ou todos)
            
            mesBate && anoBate
        }

        if (lembretesFiltrados.isEmpty()) {
            val tvAviso = TextView(this).apply {
                text = "Nenhum lembrete para este mês"
                gravity = android.view.Gravity.CENTER
                setPadding(0, 50, 0, 0)
            }
            containerLembretes.addView(tvAviso)
            return
        }

        for (lembrete in lembretesFiltrados) {
            val itemLayout = LayoutInflater.from(this).inflate(R.layout.item_lembrete, containerLembretes, false)
            
            val tvDia = itemLayout.findViewById<TextView>(R.id.tvDia)
            val tvMes = itemLayout.findViewById<TextView>(R.id.tvMes)
            val tvTitulo = itemLayout.findViewById<TextView>(R.id.tvLembreteTitulo)
            
            val partes = lembrete.data.split("/")
            tvDia.text = partes.getOrNull(0) ?: ""
            tvMes.text = partes.getOrNull(1) ?: ""
            tvTitulo.text = lembrete.titulo
            
            // Layout Params para o card
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                (64 * resources.displayMetrics.density).toInt()
            ).apply {
                setMargins((20 * resources.displayMetrics.density).toInt(), (8 * resources.displayMetrics.density).toInt(), (20 * resources.displayMetrics.density).toInt(), (8 * resources.displayMetrics.density).toInt())
            }
            itemLayout.layoutParams = params

            containerLembretes.addView(itemLayout)
        }
    }

    private fun configurarNavegacaoSuperior() {
        findViewById<View>(R.id.nav_home)?.setOnClickListener {
            startActivity(Intent(this, HomeActivity::class.java))
        }
        findViewById<View>(R.id.nav_lembretes)?.setOnClickListener {
            startActivity(Intent(this, lembretes::class.java))
        }
        findViewById<View>(R.id.nav_criacao)?.setOnClickListener {
            startActivity(Intent(this, criacao::class.java))
        }
    }
}
