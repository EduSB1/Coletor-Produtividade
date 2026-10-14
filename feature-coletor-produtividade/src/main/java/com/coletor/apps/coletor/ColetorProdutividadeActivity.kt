package com.coletor.apps.coletor

import android.content.Context
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.coletor.apps.coletor.data.AppDatabase
import com.coletor.apps.coletor.data.ScanRecord
import com.coletor.apps.coletor.databinding.ActivityMainBinding
import com.coletor.apps.coletor.databinding.DialogEditScanBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

class ColetorProdutividadeActivity : AppCompatActivity() {

    companion object {
        private const val STATE_CDB = "state_cdb"
        private const val STATE_OS = "state_os"
        private const val STATE_EAN = "state_ean"
        private const val STATE_CONTADOR = "state_contador"
    }

    private lateinit var binding: ActivityMainBinding
    private val db by lazy { AppDatabase.getInstance(applicationContext) }
    private val adapter = ScanAdapter { registro -> mostrarDialogEditar(registro) }
    private val vibrator by lazy {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (getSystemService(VIBRATOR_MANAGER_SERVICE) as VibratorManager).defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            getSystemService(VIBRATOR_SERVICE) as Vibrator
        }
    }

    // Endereço (CDB) atualmente selecionado; permanece o mesmo enquanto
    // vários EANs forem bipados para o mesmo endereço.
    private var cdbAtual: String? = null
    // Número da O.S. atualmente selecionado; permanece o mesmo enquanto
    // vários EANs forem bipados para a mesma O.S.
    private var osAtual: String? = null
    // EAN atualmente selecionado; só tem valor enquanto espera a digitação da quantidade de caixas.
    private var eanAtual: String? = null
    private var contadorEnderecoAtual = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Impede captura de tela/miniatura no app recentes: a tela mostra
        // endereço, O.S. e quantidade bipados.
        window.setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE)
        // Na coletora (tela 480x800px), usa um layout dedicado, mais compacto,
        // pra caber tudo na tela pequena sem esconder a lista de bipagens
        // recentes nem o botão de relatório. Em qualquer outro aparelho, o
        // layout padrão continua exatamente como era.
        val layoutRes = if (isColetora(this)) R.layout.activity_main_coletora else R.layout.activity_main
        binding = ActivityMainBinding.bind(layoutInflater.inflate(layoutRes, null))
        setContentView(binding.root)

        binding.rvRecentes.layoutManager = LinearLayoutManager(this)
        binding.rvRecentes.adapter = adapter
        binding.toolbar.setNavigationOnClickListener { finish() }

        cdbAtual = savedInstanceState?.getString(STATE_CDB)
        osAtual = savedInstanceState?.getString(STATE_OS)
        eanAtual = savedInstanceState?.getString(STATE_EAN)
        contadorEnderecoAtual = savedInstanceState?.getInt(STATE_CONTADOR) ?: 0

        configurarCampoCdb()
        configurarCampoOs()
        configurarCampoEan()
        configurarCampoQtdCaixas()

        // A entrada normal é o leitor de código de barras (que "digita" via evento de
        // tecla); o teclado na tela só deve aparecer se o usuário tocar o campo de propósito
        // para fazer um ajuste manual.
        binding.etCdb.permitirTecladoManual()
        binding.etOs.permitirTecladoManual()
        binding.etEan.permitirTecladoManual()
        binding.etQtdCaixas.permitirTecladoManual()

        binding.btnTrocarEndereco.setOnClickListener { trocarEndereco() }
        binding.btnRelatorio.setOnClickListener {
            startActivity(android.content.Intent(this, ReportActivity::class.java))
        }
        binding.btnLimparHistorico.setOnClickListener { confirmarLimparHistorico() }

        restaurarEstadoDaTela()
        carregarRecentes()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putString(STATE_CDB, cdbAtual)
        outState.putString(STATE_OS, osAtual)
        outState.putString(STATE_EAN, eanAtual)
        outState.putInt(STATE_CONTADOR, contadorEnderecoAtual)
        super.onSaveInstanceState(outState)
    }

    override fun onResume() {
        super.onResume()
        // Sempre volta o foco pro campo certo quando o usuário retorna à tela
        // (ex: depois de ver o relatório), pra já poder continuar bipando.
        if (cdbAtual == null) {
            binding.etCdb.focarSemTeclado()
        } else if (osAtual == null) {
            binding.etOs.focarSemTeclado()
        } else if (eanAtual == null) {
            binding.etEan.focarSemTeclado()
        } else {
            binding.etQtdCaixas.focarSemTeclado()
        }
    }

    /** Trata o Enter/terminador que o leitor de código de barras envia após o CDB. */
    private fun configurarCampoCdb() {
        binding.etCdb.setOnEnterListener { texto ->
            if (texto.isBlank()) return@setOnEnterListener
            val valor = texto.trim()
            if (!ValidacaoCampos.cdbValido(valor)) {
                Toast.makeText(
                    this,
                    getString(R.string.erro_cdb_invalido, ValidacaoCampos.CDB_MIN, ValidacaoCampos.CDB_MAX),
                    Toast.LENGTH_SHORT
                ).show()
                vibrarErro()
                return@setOnEnterListener
            }

            cdbAtual = valor
            contadorEnderecoAtual = 0
            atualizarCabecalhoEndereco()

            binding.etCdb.isEnabled = false
            binding.etOs.isEnabled = true
            atualizarEtapaVisivel()
            binding.etOs.focarSemTeclado()
        }
    }

    /** Trata o Enter/terminador que o leitor envia após o número da O.S. */
    private fun configurarCampoOs() {
        binding.etOs.setOnEnterListener { texto ->
            if (texto.isBlank()) return@setOnEnterListener
            val valor = texto.trim()
            if (!ValidacaoCampos.osValido(valor)) {
                Toast.makeText(
                    this,
                    getString(R.string.erro_os_invalido, ValidacaoCampos.OS_MIN, ValidacaoCampos.OS_MAX),
                    Toast.LENGTH_SHORT
                ).show()
                vibrarErro()
                return@setOnEnterListener
            }

            osAtual = valor
            atualizarCabecalhoEndereco()

            binding.etOs.isEnabled = false
            binding.etEan.isEnabled = true
            atualizarEtapaVisivel()
            binding.etEan.focarSemTeclado()
        }
    }

    /** Trata o Enter/terminador que o leitor envia após o EAN e habilita o campo de quantidade. */
    private fun configurarCampoEan() {
        binding.etEan.setOnEnterListener { texto ->
            val cdb = cdbAtual
            val os = osAtual
            if (cdb == null) {
                Toast.makeText(this, "Bipe o CDB do endereço primeiro", Toast.LENGTH_SHORT).show()
                vibrarErro()
                return@setOnEnterListener
            }
            if (os == null) {
                Toast.makeText(this, "Bipe o número da O.S. primeiro", Toast.LENGTH_SHORT).show()
                vibrarErro()
                return@setOnEnterListener
            }
            if (texto.isBlank()) return@setOnEnterListener
            val valor = texto.trim()
            if (!ValidacaoCampos.eanValido(valor)) {
                Toast.makeText(
                    this,
                    getString(R.string.erro_ean_invalido, ValidacaoCampos.EAN_MIN, ValidacaoCampos.EAN_MAX),
                    Toast.LENGTH_SHORT
                ).show()
                vibrarErro()
                return@setOnEnterListener
            }

            eanAtual = valor
            binding.etEan.isEnabled = false
            binding.etQtdCaixas.isEnabled = true
            atualizarEtapaVisivel()
            binding.etQtdCaixas.focarSemTeclado()
            binding.etQtdCaixas.selectAll()
        }
    }

    /** Trata o Enter no campo de quantidade e salva o registro. */
    private fun configurarCampoQtdCaixas() {
        binding.etQtdCaixas.setOnEnterListener { texto ->
            val cdb = cdbAtual
            val os = osAtual
            val ean = eanAtual
            if (cdb == null || os == null || ean == null) return@setOnEnterListener
            
            val qtd = texto.toIntOrNull() ?: 1
            if (qtd <= 0 || qtd > ValidacaoCampos.QTD_CAIXAS_MAX) {
                Toast.makeText(
                    this,
                    getString(R.string.erro_qtd_caixas_invalida, ValidacaoCampos.QTD_CAIXAS_MAX),
                    Toast.LENGTH_SHORT
                ).show()
                vibrarErro()
                return@setOnEnterListener
            }

            salvarRegistro(cdb, os, ean, qtd)
            
            // Prepara para o próximo EAN
            binding.etEan.text?.clear()
            binding.etQtdCaixas.setText("1")
            eanAtual = null
            binding.etQtdCaixas.isEnabled = false
            binding.etEan.isEnabled = true
            atualizarEtapaVisivel()
            binding.etEan.focarSemTeclado()
        }
    }

    private fun salvarRegistro(cdb: String, os: String, ean: String, qtd: Int) {
        val registro = ScanRecord(cdb = cdb, os = os, ean = ean, quantidadeCaixas = qtd, timestamp = System.currentTimeMillis())
        lifecycleScope.launch {
            runCatching { db.scanDao().insert(registro) }
                .onSuccess {
                    contadorEnderecoAtual += qtd
                    atualizarCabecalhoEndereco()
                    carregarRecentes()
                    binding.tvStatus.text = getString(R.string.registro_salvo)
                    binding.tvStatus.setTextColor(ContextCompat.getColor(this@ColetorProdutividadeActivity, R.color.success))
                    vibrarSucesso()
                }
                .onFailure {
                    binding.tvStatus.text = getString(R.string.erro_salvar_registro)
                    binding.tvStatus.setTextColor(ContextCompat.getColor(this@ColetorProdutividadeActivity, R.color.error))
                    Toast.makeText(this@ColetorProdutividadeActivity, R.string.erro_salvar_registro, Toast.LENGTH_LONG).show()
                    vibrarErro()
                }
        }
    }

    /** Vibração curta e única: confirma o sucesso da bipagem sem exigir atenção visual. */
    private fun vibrarSucesso() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(35, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(35)
        }
    }

    /** Vibração dupla: sinaliza erro/validação sem exigir atenção visual. */
    private fun vibrarErro() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 40, 60, 40), -1))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(longArrayOf(0, 40, 60, 40), -1)
        }
    }

    private fun restaurarEstadoDaTela() {
        binding.etCdb.isEnabled = cdbAtual == null
        binding.etOs.isEnabled = cdbAtual != null && osAtual == null
        binding.etEan.isEnabled = osAtual != null && eanAtual == null
        binding.etQtdCaixas.isEnabled = eanAtual != null
        cdbAtual?.let { binding.etCdb.setText(it) }
        osAtual?.let { binding.etOs.setText(it) }
        eanAtual?.let { binding.etEan.setText(it) }
        atualizarCabecalhoEndereco()
        atualizarEtapaVisivel()
    }

    private fun trocarEndereco() {
        cdbAtual = null
        osAtual = null
        eanAtual = null
        contadorEnderecoAtual = 0
        binding.etCdb.text?.clear()
        binding.etOs.text?.clear()
        binding.etEan.text?.clear()
        binding.etQtdCaixas.setText("1")
        binding.etCdb.isEnabled = true
        binding.etOs.isEnabled = false
        binding.etEan.isEnabled = false
        binding.etQtdCaixas.isEnabled = false
        atualizarEtapaVisivel()
        binding.tvEnderecoAtual.setText(R.string.nenhum_endereco)
        binding.tvEnderecoDetalhe.setText(R.string.nenhum_endereco_descricao)
        binding.tvStatus.text = ""
        binding.etCdb.focarSemTeclado()
    }

    private fun atualizarCabecalhoEndereco() {
        if (cdbAtual == null) {
            binding.tvEnderecoAtual.setText(R.string.nenhum_endereco)
            binding.tvEnderecoDetalhe.setText(R.string.nenhum_endereco_descricao)
            return
        }
        binding.tvEnderecoAtual.text = getString(R.string.endereco_atual, cdbAtual)
        val detalhes = mutableListOf<String>()
        osAtual?.let { detalhes.add(getString(R.string.os_atual, it)) }
        detalhes.add(
            resources.getQuantityString(
                R.plurals.itens_bipados,
                contadorEnderecoAtual,
                contadorEnderecoAtual
            )
        )
        binding.tvEnderecoDetalhe.text = detalhes.joinToString("  •  ")
    }

    /** Exibe somente a etapa ativa; os valores concluídos continuam no cartão de contexto. */
    private fun atualizarEtapaVisivel() {
        binding.layoutCdb.visibility = if (cdbAtual == null) View.VISIBLE else View.GONE
        binding.layoutOs.visibility = if (cdbAtual != null && osAtual == null) View.VISIBLE else View.GONE
        binding.layoutEan.visibility = if (osAtual != null && eanAtual == null) View.VISIBLE else View.GONE
        binding.layoutQtdCaixas.visibility = if (eanAtual != null) View.VISIBLE else View.GONE
        binding.btnTrocarEndereco.visibility = if (cdbAtual != null) View.VISIBLE else View.INVISIBLE
    }

    private fun carregarRecentes() {
        lifecycleScope.launch {
            val recentes = db.scanDao().getUltimosRegistros(15)
            adapter.atualizar(recentes)
            val semRegistros = recentes.isEmpty()
            binding.tvRecentesVazio.visibility = if (semRegistros) View.VISIBLE else View.GONE
            binding.rvRecentes.visibility = if (semRegistros) View.GONE else View.VISIBLE
            binding.btnLimparHistorico.visibility = if (semRegistros) View.GONE else View.VISIBLE
        }
    }

    // ── Edição de registro ──────────────────────────────────────────────

    private fun mostrarDialogEditar(registro: ScanRecord) {
        // Na coletora, o layout do diálogo embute o próprio título e os próprios
        // botões (veja o comentário em dialog_edit_scan_coletora.xml); em qualquer
        // outro aparelho, o layout padrão e os botões do AlertDialog continuam
        // exatamente como eram.
        val coletora = isColetora(this)
        val dialogLayoutRes = if (coletora) R.layout.dialog_edit_scan_coletora else R.layout.dialog_edit_scan
        val dialogBinding = DialogEditScanBinding.bind(layoutInflater.inflate(dialogLayoutRes, null))

        // Preencher campos com valores atuais
        dialogBinding.etEditCdb.setText(registro.cdb)
        dialogBinding.etEditOs.setText(registro.os)
        dialogBinding.etEditEan.setText(registro.ean)
        dialogBinding.etEditQtdCaixas.setText(registro.quantidadeCaixas.toString())

        fun salvar(dialog: AlertDialog) {
            val novoCdb = dialogBinding.etEditCdb.text.toString().trim()
            val novoOs = dialogBinding.etEditOs.text.toString().trim()
            val novoEan = dialogBinding.etEditEan.text.toString().trim()
            val novaQtdTexto = dialogBinding.etEditQtdCaixas.text.toString().trim()

            if (novoCdb.isBlank() || novoEan.isBlank()) {
                Toast.makeText(this, "CDB e EAN são obrigatórios", Toast.LENGTH_SHORT).show()
                return
            }
            if (!ValidacaoCampos.cdbValido(novoCdb)) {
                Toast.makeText(
                    this,
                    getString(R.string.erro_cdb_invalido, ValidacaoCampos.CDB_MIN, ValidacaoCampos.CDB_MAX),
                    Toast.LENGTH_SHORT
                ).show()
                return
            }
            if (novoOs.isNotBlank() && !ValidacaoCampos.osValido(novoOs)) {
                Toast.makeText(
                    this,
                    getString(R.string.erro_os_invalido, ValidacaoCampos.OS_MIN, ValidacaoCampos.OS_MAX),
                    Toast.LENGTH_SHORT
                ).show()
                return
            }
            if (!ValidacaoCampos.eanValido(novoEan)) {
                Toast.makeText(
                    this,
                    getString(R.string.erro_ean_invalido, ValidacaoCampos.EAN_MIN, ValidacaoCampos.EAN_MAX),
                    Toast.LENGTH_SHORT
                ).show()
                return
            }

            val novaQtd = novaQtdTexto.toIntOrNull() ?: 1
            if (novaQtd <= 0 || novaQtd > ValidacaoCampos.QTD_CAIXAS_MAX) {
                Toast.makeText(
                    this,
                    getString(R.string.erro_qtd_caixas_invalida, ValidacaoCampos.QTD_CAIXAS_MAX),
                    Toast.LENGTH_SHORT
                ).show()
                return
            }

            val registroAtualizado = registro.copy(cdb = novoCdb, os = novoOs, ean = novoEan, quantidadeCaixas = novaQtd)
            lifecycleScope.launch {
                runCatching { db.scanDao().update(registroAtualizado) }
                    .onSuccess {
                        Toast.makeText(this@ColetorProdutividadeActivity, R.string.registro_atualizado, Toast.LENGTH_SHORT).show()
                        carregarRecentes()
                    }
                    .onFailure {
                        Toast.makeText(this@ColetorProdutividadeActivity, R.string.erro_atualizar_registro, Toast.LENGTH_SHORT).show()
                    }
            }
            dialog.dismiss()
        }

        if (coletora) {
            // Sem setTitle()/setPositiveButton() aqui: o AlertDialog reserva pra
            // eles um orçamento de altura fixo e pequeno (topPanel/buttonPanel),
            // que empilha os 3 botões verticalmente numa tela estreita e exige
            // rolar até "Excluir". Título e botões já vêm dentro do próprio
            // layout, como um único customPanel — os botões (fora do
            // NestedScrollView, que usa layout_weight para dividir o espaço
            // restante com os campos) ficam sempre visíveis, sem precisar rolar.
            val dialog = MaterialAlertDialogBuilder(this)
                .setView(dialogBinding.root)
                .create()

            dialog.setOnShowListener {
                // A altura da janela precisa ser um valor exato em pixels (não
                // WRAP_CONTENT) para o layout_weight do ScrollView funcionar: é
                // isso que garante que os campos ocupem só o espaço que sobra
                // depois do título e dos botões, sem nunca invadir a área deles.
                val alturaTela = resources.displayMetrics.heightPixels
                dialog.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, (alturaTela * 0.92f).toInt())
            }

            dialogBinding.root.findViewById<Button>(R.id.btnSalvarColetora).setOnClickListener {
                salvar(dialog)
            }
            dialogBinding.root.findViewById<Button>(R.id.btnCancelarColetora).setOnClickListener {
                dialog.dismiss()
            }
            dialogBinding.root.findViewById<Button>(R.id.btnExcluirColetora).setOnClickListener {
                confirmarExcluirRegistro(registro)
                dialog.dismiss()
            }

            dialog.show()
        } else {
            val dialog = MaterialAlertDialogBuilder(this)
                .setTitle(R.string.editar_registro)
                .setView(dialogBinding.root)
                .setPositiveButton(R.string.salvar, null) // setado depois para não fechar auto
                .setNegativeButton(R.string.cancelar, null)
                .setNeutralButton(R.string.excluir, null) // setado depois para confirmação
                .create()

            dialog.setOnShowListener {
                dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener { salvar(dialog) }

                val btnExcluir = dialog.getButton(AlertDialog.BUTTON_NEUTRAL)
                btnExcluir.setTextColor(ContextCompat.getColor(this, R.color.error))
                btnExcluir.setOnClickListener {
                    confirmarExcluirRegistro(registro)
                    dialog.dismiss()
                }
            }

            dialog.show()
        }
    }

    private fun confirmarExcluirRegistro(registro: ScanRecord) {
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.confirmar_excluir_titulo)
            .setMessage(R.string.confirmar_excluir_mensagem)
            .setPositiveButton(R.string.excluir) { _, _ ->
                lifecycleScope.launch {
                    runCatching { db.scanDao().delete(registro) }
                        .onSuccess {
                            Toast.makeText(this@ColetorProdutividadeActivity, R.string.registro_excluido, Toast.LENGTH_SHORT).show()
                            carregarRecentes()
                        }
                }
            }
            .setNegativeButton(R.string.cancelar, null)
            .show()
    }

    // ── Limpar histórico ────────────────────────────────────────────────

    private fun confirmarLimparHistorico() {
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.confirmar_limpar_titulo)
            .setMessage(R.string.confirmar_limpar_mensagem)
            .setPositiveButton(R.string.excluir) { _, _ ->
                lifecycleScope.launch {
                    runCatching { db.scanDao().deleteAll() }
                        .onSuccess {
                            Toast.makeText(this@ColetorProdutividadeActivity, R.string.historico_limpo, Toast.LENGTH_SHORT).show()
                            carregarRecentes()
                        }
                }
            }
            .setNegativeButton(R.string.cancelar, null)
            .show()
    }
}

/**
 * Leitores de código de barras (coletores) normalmente se comportam como um teclado:
 * digitam o texto lido e, no final, enviam um "Enter". Este listener escuta tanto
 * a ação do teclado (IME) quanto a tecla Enter em si, cobrindo os diferentes modelos.
 */
private fun EditText.setOnEnterListener(onEnter: (String) -> Unit) {
    setOnEditorActionListener { v, actionId, event ->
        val enterDetectado =
            actionId == EditorInfo.IME_ACTION_DONE ||
            actionId == EditorInfo.IME_ACTION_NEXT ||
            actionId == EditorInfo.IME_ACTION_GO ||
            actionId == EditorInfo.IME_ACTION_SEND ||
            actionId == EditorInfo.IME_ACTION_UNSPECIFIED ||
            (event != null && event.keyCode == KeyEvent.KEYCODE_ENTER && event.action == KeyEvent.ACTION_DOWN)

        if (enterDetectado) {
            onEnter(v.text.toString())
            true
        } else {
            false
        }
    }
}

/**
 * Move o foco para o campo sem deixar o teclado virtual abrir. Usado após cada
 * bipagem: o foco muda de campo por código, e quem "digita" ali é o leitor de
 * código de barras — o teclado na tela só ocuparia espaço na tela pequena da coletora.
 */
private fun EditText.focarSemTeclado() {
    requestFocus()
    post {
        val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
        imm?.hideSoftInputFromWindow(windowToken, 0)
    }
}

/** Permite abrir o teclado manualmente ao tocar no campo, para ajustes manuais. */
@Suppress("DEPRECATION")
private fun EditText.permitirTecladoManual() {
    setOnClickListener {
        val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
        imm?.showSoftInput(this, InputMethodManager.SHOW_FORCED)
    }
}
