package br.com.duartemoreira.discadorsimulado

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.WindowInsets
import android.widget.Button
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    private val handler = Handler(Looper.getMainLooper())
    private val numero = StringBuilder()
    private var discando = false

    private lateinit var visor: TextView

    private val fundo = Color.BLACK
    private val corTexto = Color.WHITE
    private val corTecla = Color.TRANSPARENT
    private val verde = Color.rgb(48, 190, 105)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = fundo
        window.navigationBarColor = fundo
        window.decorView.systemUiVisibility = 0

        // Android 15 aplica edge-to-edge automaticamente para apps com targetSdk 35.
        // Reservamos manualmente as barras do sistema para manter a navegação do app acima delas.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.setDecorFitsSystemWindows(false)
        }

        montarTela()
    }

    private fun montarTela() {
        val paddingEsquerdo = dp(22)
        val paddingSuperior = dp(18)
        val paddingDireito = dp(22)
        val paddingInferior = dp(8)

        val raiz = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(fundo)
            setPadding(paddingEsquerdo, paddingSuperior, paddingDireito, paddingInferior)
        }

        val titulo = TextView(this).apply {
            text = "Telefone"
            textSize = 25f
            setTextColor(corTexto)
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        }
        raiz.addView(titulo)
        raiz.addView(TextView(this).apply {
            text = "\n"
            textSize = 12f
        })

        val areaDiscagem = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
        }

        visor = TextView(this).apply {
            text = ""
            textSize = 30f
            gravity = Gravity.CENTER
            setTextColor(corTexto)
            typeface = Typeface.create("sans-serif", Typeface.NORMAL)
            minHeight = dp(64)
            setOnLongClickListener {
                if (!discando) {
                    numero.clear()
                    atualizarVisor()
                }
                true
            }
        }
        areaDiscagem.addView(visor, LinearLayout.LayoutParams(-1, dp(76)))

        val teclado = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        val linhas = listOf(
            listOf("1" to "", "2" to "ABC", "3" to "DEF"),
            listOf("4" to "GHI", "5" to "JKL", "6" to "MNO"),
            listOf("7" to "PQRS", "8" to "TUV", "9" to "WXYZ"),
            listOf("*" to "", "0" to "+", "#" to "")
        )

        linhas.forEach { linha ->
            val grade = GridLayout(this).apply {
                columnCount = 3
                useDefaultMargins = false
            }

            linha.forEach { (digito, letras) ->
                val botao = Button(this).apply {
                    text = if (letras.isEmpty()) digito else "$digito\n$letras"
                    textSize = if (letras.isEmpty()) 23f else 20f
                    setTextColor(corTexto)
                    isAllCaps = false

                    // As teclas ficam sem preenchimento, deixando o fundo preto aparente.
                    setBackgroundColor(corTecla)
                    backgroundTintList = null
                    elevation = 0f
                    stateListAnimator = null

                    setOnClickListener {
                        if (!discando) {
                            numero.append(digito)
                            atualizarVisor()
                        }
                    }
                }

                val lp = GridLayout.LayoutParams().apply {
                    width = 0
                    height = dp(66)
                    columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                    setMargins(dp(5), dp(4), dp(5), dp(4))
                }
                grade.addView(botao, lp)
            }

            teclado.addView(grade)
        }

        areaDiscagem.addView(teclado)

        val acoes = LinearLayout(this).apply {
            gravity = Gravity.CENTER
            orientation = LinearLayout.HORIZONTAL
        }

        val apagar = Button(this).apply {
            text = "⌫"
            textSize = 22f
            setTextColor(corTexto)
            setBackgroundColor(Color.TRANSPARENT)
            backgroundTintList = null
            elevation = 0f
            stateListAnimator = null
            setOnClickListener {
                if (!discando && numero.isNotEmpty()) {
                    numero.deleteCharAt(numero.length - 1)
                    atualizarVisor()
                }
            }
        }

        val chamar = Button(this).apply {
            text = "●"
            textSize = 25f
            setTextColor(Color.WHITE)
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

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            raiz.setOnApplyWindowInsetsListener { view, insets ->
                val barras = insets.getInsets(WindowInsets.Type.systemBars())
                view.setPadding(
                    paddingEsquerdo + barras.left,
                    paddingSuperior + barras.top,
                    paddingDireito + barras.right,
                    paddingInferior + barras.bottom
                )
                insets
            }
            raiz.requestApplyInsets()
        }
    }

    private fun simularDiscagem() {
        if (numero.isEmpty() || discando) return

        discando = true
        visor.text = "Discando..."

        handler.removeCallbacksAndMessages(null)
        handler.postDelayed({
            numero.clear()
            discando = false
            atualizarVisor()
        }, 4000)
    }

    private fun atualizarVisor() {
        if (!discando) {
            visor.text = numero.toString()
        }
    }

    private fun dp(valor: Int): Int =
        (valor * resources.displayMetrics.density).toInt()

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }
}
