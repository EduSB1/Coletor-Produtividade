package com.coletor.produtividade

import android.os.Bundle
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.coletor.produtividade.data.AppDatabase
import com.coletor.produtividade.data.ScanRecord
import com.coletor.produtividade.databinding.ActivityMainBinding
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    companion object {
        private const val STATE_CDB = "state_cdb"
        private const val STATE_OS = "state_os"
        private const val STATE_CONTADOR = "state_contador"
    }

    private lateinit var binding: ActivityMainBinding
    private val db by lazy { AppDatabase.getInstance(applicationContext) }
    private val adapter = ScanAdapter()

    // Endereço (CDB) atualmente selecionado; permanece o mesmo enquanto
    // vários EANs forem bipados para o mesmo endereço.
    private var cdbAtual: String? = null
    // Número da O.S. atualmente selecionado; permanece o mesmo enquanto
    // vários EANs forem bipados para a mesma O.S.
    private var osAtual: String? = null
    private var contadorEnderecoAtual = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.rvRecentes.layoutManager = LinearLayoutManager(this)
        binding.rvRecentes.adapter = adapter

        cdbAtual = savedInstanceState?.getString(STATE_CDB)
        osAtual = savedInstanceState?.getString(STATE_OS)
        contadorEnderecoAtual = savedInstanceState?.getInt(STATE_CONTADOR) ?: 0

        configurarCampoCdb()
        configurarCampoOs()
        configurarCampoEan()

        binding.btnTrocarEndereco.setOnClickListener { trocarEndereco() }
        binding.btnRelatorio.setOnClickListener {
            startActivity(android.content.Intent(this, ReportActivity::class.java))
        }

        restaurarEstadoDaTela()
        carregarRecentes()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putString(STATE_CDB, cdbAtual)
        outState.putString(STATE_OS, osAtual)
        outState.putInt(STATE_CONTADOR, contadorEnderecoAtual)
        super.onSaveInstanceState(outState)
    }

    override fun onResume() {
        super.onResume()
        // Sempre volta o foco pro campo certo quando o usuário retorna à tela
        // (ex: depois de ver o relatório), pra já poder continuar bipando.
        if (cdbAtual == null) {
            binding.etCdb.requestFocus()
        } else if (osAtual == null) {
            binding.etOs.requestFocus()
        } else {
            binding.etEan.requestFocus()
        }
    }

    /** Trata o Enter/terminador que o leitor de código de barras envia após o CDB. */
    private fun configurarCampoCdb() {
        binding.etCdb.setOnEnterListener { texto ->
            if (texto.isBlank()) return@setOnEnterListener

            cdbAtual = texto.trim()
            contadorEnderecoAtual = 0
            atualizarCabecalhoEndereco()

            binding.etCdb.isEnabled = false
            binding.etOs.isEnabled = true
            atualizarEtapaVisivel()
            binding.etOs.requestFocus()
        }
    }

    /** Trata o Enter/terminador que o leitor envia após o número da O.S. */
    private fun configurarCampoOs() {
        binding.etOs.setOnEnterListener { texto ->
            if (texto.isBlank()) return@setOnEnterListener

            osAtual = texto.trim()
            atualizarCabecalhoEndereco()

            binding.etOs.isEnabled = false
            binding.etEan.isEnabled = true
            atualizarEtapaVisivel()
            binding.etEan.requestFocus()
        }
    }

    /** Trata o Enter/terminador que o leitor envia após o EAN e já salva o registro. */
    private fun configurarCampoEan() {
        binding.etEan.setOnEnterListener { texto ->
            val cdb = cdbAtual
            val os = osAtual
            if (cdb == null) {
                Toast.makeText(this, "Bipe o CDB do endereço primeiro", Toast.LENGTH_SHORT).show()
                return@setOnEnterListener
            }
            if (os == null) {
                Toast.makeText(this, "Bipe o número da O.S. primeiro", Toast.LENGTH_SHORT).show()
                return@setOnEnterListener
            }
            if (texto.isBlank()) return@setOnEnterListener

            salvarRegistro(cdb, os, texto.trim())
            binding.etEan.text?.clear()
        }
    }

    private fun salvarRegistro(cdb: String, os: String, ean: String) {
        val registro = ScanRecord(cdb = cdb, os = os, ean = ean, timestamp = System.currentTimeMillis())
        lifecycleScope.launch {
            runCatching { db.scanDao().insert(registro) }
                .onSuccess {
                    contadorEnderecoAtual++
                    atualizarCabecalhoEndereco()
                    carregarRecentes()
                    binding.tvStatus.text = getString(R.string.registro_salvo)
                    binding.tvStatus.setTextColor(ContextCompat.getColor(this@MainActivity, R.color.success))
                }
                .onFailure {
                    binding.tvStatus.text = getString(R.string.erro_salvar_registro)
                    binding.tvStatus.setTextColor(ContextCompat.getColor(this@MainActivity, R.color.error))
                    Toast.makeText(this@MainActivity, R.string.erro_salvar_registro, Toast.LENGTH_LONG).show()
                }
        }
    }

    private fun restaurarEstadoDaTela() {
        binding.etCdb.isEnabled = cdbAtual == null
        binding.etOs.isEnabled = cdbAtual != null && osAtual == null
        binding.etEan.isEnabled = osAtual != null
        cdbAtual?.let { binding.etCdb.setText(it) }
        osAtual?.let { binding.etOs.setText(it) }
        atualizarCabecalhoEndereco()
        atualizarEtapaVisivel()
    }

    private fun trocarEndereco() {
        cdbAtual = null
        osAtual = null
        contadorEnderecoAtual = 0
        binding.etCdb.text?.clear()
        binding.etOs.text?.clear()
        binding.etEan.text?.clear()
        binding.etCdb.isEnabled = true
        binding.etOs.isEnabled = false
        binding.etEan.isEnabled = false
        atualizarEtapaVisivel()
        binding.tvEnderecoAtual.setText(R.string.nenhum_endereco)
        binding.tvEnderecoDetalhe.setText(R.string.nenhum_endereco_descricao)
        binding.tvStatus.text = ""
        binding.etCdb.requestFocus()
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
        binding.layoutEan.visibility = if (osAtual != null) View.VISIBLE else View.GONE
        binding.btnTrocarEndereco.visibility = if (cdbAtual != null) View.VISIBLE else View.INVISIBLE
    }

    private fun carregarRecentes() {
        lifecycleScope.launch {
            val recentes = db.scanDao().getUltimosRegistros(15)
            adapter.atualizar(recentes)
            val semRegistros = recentes.isEmpty()
            binding.tvRecentesVazio.visibility = if (semRegistros) View.VISIBLE else View.GONE
            binding.rvRecentes.visibility = if (semRegistros) View.GONE else View.VISIBLE
        }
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
