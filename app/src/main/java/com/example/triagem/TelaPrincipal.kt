package com.example.triagem

import android.Manifest
import android.animation.ArgbEvaluator
import android.animation.ValueAnimator
import android.app.Activity
import android.app.role.RoleManager
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.ColorStateList
import android.content.res.Configuration
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.text.InputFilter
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class TelaPrincipal : Activity() {

    private var modoEscuro = false
    private var primeiraAtualizacao = true
    private var corAtualBotao = 0
    private var corAtualTextoBotao = 0
    private var corAtualPonto = 0
    private lateinit var pontoStatus: View
    private lateinit var fundoPonto: GradientDrawable
    private lateinit var textoStatus: TextView
    private lateinit var textoDetalheStatus: TextView
    private lateinit var botaoAtivar: Button
    private lateinit var fundoBotaoAtivar: GradientDrawable
    private lateinit var textoResumo: TextView
    private lateinit var campoLimite: EditText
    private lateinit var campoJanela: EditText

    private val casar: Int = ViewGroup.LayoutParams.MATCH_PARENT
    private val ajustar: Int = ViewGroup.LayoutParams.WRAP_CONTENT

    private val corFundo: Int get() = if (modoEscuro) 0xFF0F1115.toInt() else 0xFFF4F5F7.toInt()
    private val corCartao: Int get() = if (modoEscuro) 0xFF1B1E24.toInt() else Color.WHITE
    private val corTexto: Int get() = if (modoEscuro) 0xFFF2F3F5.toInt() else 0xFF14161A.toInt()
    private val corTextoSecundario: Int get() = if (modoEscuro) 0xFF9AA1AC.toInt() else 0xFF5F6673.toInt()
    private val corBorda: Int get() = if (modoEscuro) 0xFF2E333B.toInt() else 0xFFD9DCE1.toInt()
    private val corPrimaria: Int get() = if (modoEscuro) 0xFF2DD4BF.toInt() else 0xFF0F766E.toInt()
    private val corTextoPrimaria: Int get() = if (modoEscuro) 0xFF04201C.toInt() else Color.WHITE
    private val corBotaoSecundario: Int get() = if (modoEscuro) 0xFF3A404A.toInt() else 0xFFE3E6EA.toInt()
    private val corAtivo: Int = 0xFF16A34A.toInt()
    private val corInativo: Int = 0xFFDC2626.toInt()

    override fun onCreate(estadoSalvo: Bundle?) {
        super.onCreate(estadoSalvo)
        actionBar?.hide()
        modoEscuro = (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES

        val preferencias = getSharedPreferences("triagem", MODE_PRIVATE)
        campoLimite = criarCampo(preferencias.getInt("limiteChamadas", 2))
        campoJanela = criarCampo(preferencias.getInt("janelaMinutos", 10))

        val raiz = ScrollView(this).apply {
            setBackgroundColor(corFundo)
            isFillViewport = true
        }
        raiz.setOnApplyWindowInsetsListener { visao, insets ->
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                val barras = insets.getInsets(WindowInsets.Type.systemBars())
                visao.setPadding(barras.left, barras.top, barras.right, barras.bottom)
            }
            insets
        }

        val conteudo = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(24), dp(20), dp(24))
        }
        raiz.addView(conteudo, ViewGroup.LayoutParams(casar, ajustar))

        conteudo.addView(
            criarTexto("Triagem", 32f, corTexto, true).apply { setPadding(0, 0, 0, dp(24)) }
        )

        val cartaoStatus = criarCartao()
        val linhaStatus = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        fundoPonto = GradientDrawable().apply { shape = GradientDrawable.OVAL }
        pontoStatus = View(this).apply {
            background = fundoPonto
            layoutParams = LinearLayout.LayoutParams(dp(12), dp(12)).apply { marginEnd = dp(10) }
        }
        textoStatus = criarTexto("", 18f, corTexto, true)
        linhaStatus.addView(pontoStatus)
        linhaStatus.addView(textoStatus)
        textoDetalheStatus = criarTexto("", 14f, corTextoSecundario).apply { setPadding(0, dp(8), 0, 0) }
        botaoAtivar = criarBotao("Ativar bloqueio")
        fundoBotaoAtivar = GradientDrawable().apply { cornerRadius = dp(12).toFloat() }
        botaoAtivar.background = criarFundoBotao(fundoBotaoAtivar)
        botaoAtivar.setOnClickListener { aoTocarBotaoPrincipal() }
        cartaoStatus.addView(linhaStatus)
        cartaoStatus.addView(textoDetalheStatus)
        cartaoStatus.addView(botaoAtivar)
        conteudo.addView(cartaoStatus)

        val cartaoRegra = criarCartao()
        cartaoRegra.addView(criarTexto("Regra de liberação", 18f, corTexto, true))
        textoResumo = criarTexto("", 14f, corTextoSecundario).apply { setPadding(0, dp(6), 0, dp(4)) }
        cartaoRegra.addView(textoResumo)
        cartaoRegra.addView(criarLinha("Ligações do mesmo número", campoLimite, "vezes"))
        cartaoRegra.addView(criarLinha("Dentro de", campoJanela, "minutos"))
        val botaoSalvar = criarBotao("Salvar")
        botaoSalvar.setOnClickListener {
            val limite = maxOf(campoLimite.text.toString().toIntOrNull() ?: 2, 1)
            val janela = maxOf(campoJanela.text.toString().toIntOrNull() ?: 10, 1)
            preferencias.edit()
                .putInt("limiteChamadas", limite)
                .putInt("janelaMinutos", janela)
                .apply()
            campoLimite.setText(limite.toString())
            campoJanela.setText(janela.toString())
            campoLimite.clearFocus()
            campoJanela.clearFocus()
            getSystemService(InputMethodManager::class.java).hideSoftInputFromWindow(raiz.windowToken, 0)
            atualizarResumo()
            Toast.makeText(this, "Salvo", Toast.LENGTH_SHORT).show()
        }
        cartaoRegra.addView(botaoSalvar)
        conteudo.addView(cartaoRegra)

        setContentView(raiz)
        pintarBarrasDoSistema()
        atualizarResumo()
    }

    override fun onResume() {
        super.onResume()
        atualizarEstado()
    }

    override fun onRequestPermissionsResult(
        codigo: Int,
        permissoes: Array<out String>,
        resultados: IntArray
    ) {
        super.onRequestPermissionsResult(codigo, permissoes, resultados)
        atualizarEstado()
        if (temPermissaoContatos()) {
            pedirPermissoes()
        } else if (resultados.isNotEmpty() &&
            !shouldShowRequestPermissionRationale(Manifest.permission.READ_CONTACTS)
        ) {
            startActivity(
                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName"))
            )
        }
    }

    private fun pintarBarrasDoSistema() {
        window.statusBarColor = corFundo
        window.navigationBarColor = corFundo
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val iconesEscuros = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS or
                WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS
            window.insetsController?.setSystemBarsAppearance(
                if (modoEscuro) 0 else iconesEscuros,
                iconesEscuros
            )
        } else if (!modoEscuro) {
            window.decorView.systemUiVisibility =
                View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        }
    }

    private fun temPermissaoContatos(): Boolean =
        checkSelfPermission(Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED

    private fun ehAppDeTriagem(): Boolean =
        getSystemService(RoleManager::class.java).isRoleHeld(RoleManager.ROLE_CALL_SCREENING)

    private fun bloqueioLigado(): Boolean =
        getSharedPreferences("triagem", MODE_PRIVATE).getBoolean("bloqueioLigado", true)

    private fun pedirPermissoes() {
        if (!temPermissaoContatos()) {
            requestPermissions(arrayOf(Manifest.permission.READ_CONTACTS), 1)
            return
        }
        if (!ehAppDeTriagem()) {
            startActivityForResult(
                getSystemService(RoleManager::class.java)
                    .createRequestRoleIntent(RoleManager.ROLE_CALL_SCREENING),
                2
            )
        }
    }

    private fun aoTocarBotaoPrincipal() {
        val preferencias = getSharedPreferences("triagem", MODE_PRIVATE)
        if (!ehAppDeTriagem() || !temPermissaoContatos()) {
            preferencias.edit().putBoolean("bloqueioLigado", true).apply()
            pedirPermissoes()
            return
        }
        preferencias.edit().putBoolean("bloqueioLigado", !bloqueioLigado()).apply()
        atualizarEstado()
    }

    private fun atualizarEstado() {
        val triagemAtiva = ehAppDeTriagem()
        val contatosPermitidos = temPermissaoContatos()
        val cor: Int
        val titulo: String
        val detalhe: String
        val rotuloBotao: String
        val preenchido: Boolean
        if (!triagemAtiva) {
            cor = corInativo
            titulo = "Bloqueio desativado"
            detalhe = "Defina o Triagem como app de triagem de chamadas."
            rotuloBotao = "Ativar bloqueio"
            preenchido = true
        } else if (!contatosPermitidos) {
            cor = corInativo
            titulo = "Falta permitir os contatos"
            detalhe = "Sem isso, até quem está salvo na agenda é tratado como desconhecido."
            rotuloBotao = "Permitir contatos"
            preenchido = true
        } else if (bloqueioLigado()) {
            cor = corAtivo
            titulo = "Bloqueio ativo"
            detalhe = "Chamadas de números desconhecidos estão sendo filtradas."
            rotuloBotao = "Desativar bloqueio"
            preenchido = false
        } else {
            cor = corInativo
            titulo = "Bloqueio desativado"
            detalhe = "Todas as chamadas estão tocando normalmente."
            rotuloBotao = "Ativar bloqueio"
            preenchido = true
        }
        val animar = !primeiraAtualizacao
        primeiraAtualizacao = false
        textoStatus.text = titulo
        textoDetalheStatus.text = detalhe
        botaoAtivar.text = rotuloBotao
        trocarCores(cor, preenchido, animar)
    }

    private fun aplicarCores(fundoBotao: Int, textoBotao: Int, ponto: Int) {
        fundoBotaoAtivar.setColor(fundoBotao)
        botaoAtivar.setTextColor(textoBotao)
        fundoPonto.setColor(ponto)
    }

    private fun trocarCores(corPonto: Int, preenchido: Boolean, animar: Boolean) {
        val novoFundoBotao = if (preenchido) corPrimaria else corBotaoSecundario
        val novoTextoBotao = if (preenchido) corTextoPrimaria else corTexto
        val deBotao = corAtualBotao
        val deTexto = corAtualTextoBotao
        val dePonto = corAtualPonto
        corAtualBotao = novoFundoBotao
        corAtualTextoBotao = novoTextoBotao
        corAtualPonto = corPonto
        if (!animar) {
            aplicarCores(novoFundoBotao, novoTextoBotao, corPonto)
            return
        }
        val avaliador = ArgbEvaluator()
        ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 200
            interpolator = AccelerateDecelerateInterpolator()
            addUpdateListener {
                val fracao = it.animatedFraction
                aplicarCores(
                    avaliador.evaluate(fracao, deBotao, novoFundoBotao) as Int,
                    avaliador.evaluate(fracao, deTexto, novoTextoBotao) as Int,
                    avaliador.evaluate(fracao, dePonto, corPonto) as Int
                )
            }
            start()
        }
    }

    private fun atualizarResumo() {
        val preferencias = getSharedPreferences("triagem", MODE_PRIVATE)
        val limite = preferencias.getInt("limiteChamadas", 2)
        val janela = preferencias.getInt("janelaMinutos", 10)
        textoResumo.text =
            "Números fora dos seus contatos são bloqueados, a menos que liguem $limite vezes em até $janela minutos."
    }

    private fun dp(valor: Int): Int = (valor * resources.displayMetrics.density).toInt()

    private fun criarTexto(texto: String, tamanho: Float, cor: Int, negrito: Boolean = false): TextView =
        TextView(this).apply {
            text = texto
            textSize = tamanho
            setTextColor(cor)
            if (negrito) setTypeface(null, Typeface.BOLD)
        }

    private fun criarCartao(): LinearLayout =
        LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(20), dp(20), dp(20))
            background = GradientDrawable().apply {
                setColor(corCartao)
                cornerRadius = dp(16).toFloat()
                setStroke(dp(1), corBorda)
            }
            layoutParams = LinearLayout.LayoutParams(casar, ajustar).apply { bottomMargin = dp(16) }
        }

    private fun criarFundoBotao(fundo: GradientDrawable): RippleDrawable {
        val mascara = GradientDrawable().apply {
            setColor(Color.BLACK)
            cornerRadius = dp(12).toFloat()
        }
        return RippleDrawable(ColorStateList.valueOf(0x33808080), fundo, mascara)
    }

    private fun criarBotao(texto: String): Button =
        Button(this).apply {
            text = texto
            isAllCaps = false
            textSize = 16f
            setTypeface(null, Typeface.BOLD)
            stateListAnimator = null
            setTextColor(corTextoPrimaria)
            background = criarFundoBotao(
                GradientDrawable().apply {
                    setColor(corPrimaria)
                    cornerRadius = dp(12).toFloat()
                }
            )
            layoutParams = LinearLayout.LayoutParams(casar, dp(52)).apply { topMargin = dp(20) }
        }

    private fun criarCampo(valor: Int): EditText =
        EditText(this).apply {
            inputType = InputType.TYPE_CLASS_NUMBER
            filters = arrayOf(InputFilter.LengthFilter(4))
            setText(valor.toString())
            setSingleLine()
            gravity = Gravity.CENTER
            textSize = 16f
            setTextColor(corTexto)
            setPadding(dp(8), 0, dp(8), 0)
            background = GradientDrawable().apply {
                setColor(Color.TRANSPARENT)
                cornerRadius = dp(10).toFloat()
                setStroke(dp(1), corBorda)
            }
            layoutParams = LinearLayout.LayoutParams(dp(72), dp(48))
        }

    private fun criarLinha(rotulo: String, campo: EditText, unidade: String): LinearLayout =
        LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(12), 0, 0)
            addView(criarTexto(rotulo, 15f, corTexto).apply {
                layoutParams = LinearLayout.LayoutParams(0, ajustar, 1f)
            })
            addView(campo)
            addView(criarTexto(unidade, 14f, corTextoSecundario).apply {
                layoutParams = LinearLayout.LayoutParams(dp(64), ajustar).apply { marginStart = dp(8) }
            })
        }
}
