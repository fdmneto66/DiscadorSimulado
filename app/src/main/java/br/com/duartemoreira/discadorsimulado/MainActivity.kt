package br.com.duartemoreira.discadorsimulado

import android.app.Activity
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    private val handler = Handler(Looper.getMainLooper())
    private var numero = StringBuilder()
    private lateinit var visor: TextView
    private lateinit var teclado: LinearLayout
    private lateinit var areaDiscagem: LinearLayout
    private val fundo = Color.rgb(0, 0, 0)
    private val tecla = Color.rgb(38, 40, 42)
    private val escuro = Color.WHITE
    private val verde = Color.rgb(48, 190, 105)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.systemUiVisibility = 0
        window.statusBarColor = fundo
        window.navigationBarColor = fundo
        montarTela()
    }

    private fun montarTela() {
        val raiz = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(fundo)
            setPadding(dp(22), dp(18), dp(22), dp(8))
        }
        val titulo = TextView(this).apply {
            text = "Telefone"
            textSize = 25f
            setTextColor(escuro)
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        }
        raiz.addView(titulo)
        raiz.addView(TextView(this).apply { text = "\n"; textSize = 12f })

        areaDiscagem = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(-1, 0, 1f)
        }
        visor = TextView(this).apply {
            text = ""
            textSize = 34f
            gravity = Gravity.CENTER
            setTextColor(escuro)
            typeface = Typeface.create("sans-serif", Typeface.NORMAL)
            minHeight = dp(64)
            setOnLongClickListener { numero.clear(); atualizarVisor(); true }
        }
        areaDiscagem.addView(visor, LinearLayout.LayoutParams(-1, dp(76)))
        teclado = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val linhas = listOf(
            listOf("1" to "", "2" to "ABC", "3" to "DEF"),
            listOf("4" to "GHI", "5" to "JKL", "6" to "MNO"),
            listOf("7" to "PQRS", "8" to "TUV", "9" to "WXYZ"),
            listOf("*" to "", "0" to "+", "#" to "")
        )
        linhas.forEach { linha ->
            val grade = GridLayout(this).apply { columnCount = 3; useDefaultMargins = false }
            linha.forEach { (digito, letras) ->
                val b = Button(this).apply {
                    text = if (letras.isEmpty()) digito else "$digito\n$letras"
                    textSize = if (letras.isEmpty()) 23f else 20f
                    setTextColor(escuro)
                    isAllCaps = false
                    setBackgroundTintList(android.content.res.ColorStateList.valueOf(tecla))
                    setOnClickListener { numero.append(digito); atualizarVisor() }
                }
                val lp = GridLayout.LayoutParams().apply {
                    width = 0; height = dp(66); columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                    setMargins(dp(5), dp(4), dp(5), dp(4))
                }
                grade.addView(b, lp)
            }
            teclado.addView(grade)
        }
        areaDiscagem.addView(teclado)

        val acoes = LinearLayout(this).apply { gravity = Gravity.CENTER; orientation = LinearLayout.HORIZONTAL }
        val apagar = Button(this).apply {
            text = "⌫"; textSize = 22f; setTextColor(escuro)
            setBackgroundTintList(android.content.res.ColorStateList.valueOf(fundo))
            setOnClickListener { if (numero.isNotEmpty()) { numero.deleteCharAt(numero.length - 1); atualizarVisor() } }
        }
        val chamar = Button(this).apply {
            text = "●"; textSize = 25f; setTextColor(Color.WHITE)
            setBackgroundTintList(android.content.res.ColorStateList.valueOf(verde))
            setOnClickListener { simularDiscagem() }
        }
        acoes.addView(apagar, LinearLayout.LayoutParams(dp(70), dp(60)))
        acoes.addView(chamar, LinearLayout.LayoutParams(dp(76), dp(60)))
        areaDiscagem.addView(acoes)
        raiz.addView(areaDiscagem, LinearLayout.LayoutParams(-1, 0, 1f))

        val navegacao = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(0, dp(8), 0, dp(4))
        }
        listOf("⌨\nTeclado", "◷\nRecentes", "♙\nContatos").forEachIndexed { indice, rotulo ->
            val item = TextView(this).apply {
                text = rotulo
                textSize = 12f
                gravity = Gravity.CENTER
                setLineSpacing(dp(3).toFloat(), 1f)
                setTextColor(if (indice == 0) verde else Color.LTGRAY)
                layoutParams = LinearLayout.LayoutParams(0, dp(52), 1f)
            }
            navegacao.addView(item)
        }
        raiz.addView(navegacao)
        setContentView(raiz)
    }

    private fun simularDiscagem() {
        if (numero.isEmpty()) return
        val digitado = numero.toString()
        areaDiscagem.removeAllViews()
        val mensagem = TextView(this).apply {
            text = "Discando: $digitado"
            textSize = 25f
            gravity = Gravity.CENTER
            setTextColor(escuro)
            setBackgroundColor(fundo)
        }
        areaDiscagem.addView(mensagem, LinearLayout.LayoutParams(-1, -1))
        handler.removeCallbacksAndMessages(null)
        handler.postDelayed({
            numero.clear()
            montarTela()
        }, 4000)
    }

    private fun atualizarVisor() { visor.text = numero.toString() }
    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()
}
