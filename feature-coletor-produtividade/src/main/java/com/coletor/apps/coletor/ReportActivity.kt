package com.coletor.apps.coletor

import android.content.Intent
import android.os.Bundle
import android.view.WindowManager
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.coletor.apps.coletor.data.AppDatabase
import com.coletor.apps.coletor.data.ScanRecord
import com.coletor.apps.coletor.databinding.ActivityReportBinding
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class ReportActivity : AppCompatActivity() {

    private lateinit var binding: ActivityReportBinding
    private val db by lazy { AppDatabase.getInstance(applicationContext) }
    private val adapter = ScanAdapter()
    private var registrosDoDia: List<ScanRecord> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Impede captura de tela/miniatura no app recentes: o relatório mostra
        // dados de produtividade do dia (endereços, O.S., quantidades).
        window.setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE)
        // Mesma lógica do ColetorProdutividadeActivity: layout dedicado, mais compacto, só na
        // coletora (tela 480x800px); em qualquer outro aparelho, nada muda.
        val layoutRes = if (isColetora(this)) R.layout.activity_report_coletora else R.layout.activity_report
        binding = ActivityReportBinding.bind(layoutInflater.inflate(layoutRes, null))
        setContentView(binding.root)

        binding.rvRelatorio.layoutManager = LinearLayoutManager(this)
        binding.rvRelatorio.adapter = adapter
        binding.toolbar.setNavigationOnClickListener { finish() }

        val formatoData = SimpleDateFormat("dd/MM/yyyy", Locale("pt", "BR"))
        binding.tvData.text = getString(R.string.relatorio_data, formatoData.format(Date()))

        binding.btnExportarCsv.setOnClickListener { exportarCsv() }
        binding.btnEnviarServidor.setOnClickListener { enviarParaServidor() }

        carregarRelatorio()
    }

    private fun inicioDoDiaEmMillis(): Long {
        val calendario = Calendar.getInstance()
        calendario.set(Calendar.HOUR_OF_DAY, 0)
        calendario.set(Calendar.MINUTE, 0)
        calendario.set(Calendar.SECOND, 0)
        calendario.set(Calendar.MILLISECOND, 0)
        return calendario.timeInMillis
    }

    private fun carregarRelatorio() {
        lifecycleScope.launch {
            binding.progressBar.visibility = android.view.View.VISIBLE
            runCatching {
                val inicio = inicioDoDiaEmMillis()
                Triple(
                    db.scanDao().getRegistrosDoDia(inicio),
                    db.scanDao().getTotalDoDia(inicio),
                    db.scanDao().getEnderecosDistintosDoDia(inicio)
                )
            }.onSuccess { (registros, total, enderecos) ->
                registrosDoDia = registros
                adapter.atualizar(registros)
                binding.tvResumo.text = getString(R.string.resumo_relatorio, total, enderecos)
                binding.tvVazio.visibility = if (registros.isEmpty()) android.view.View.VISIBLE else android.view.View.GONE
                binding.rvRelatorio.visibility = if (registros.isEmpty()) android.view.View.GONE else android.view.View.VISIBLE
                binding.btnExportarCsv.isEnabled = registros.isNotEmpty()
                binding.btnEnviarServidor.isEnabled = registros.isNotEmpty()
            }.onFailure {
                binding.tvVazio.setText(R.string.erro_carregar_relatorio)
                binding.tvVazio.visibility = android.view.View.VISIBLE
                binding.rvRelatorio.visibility = android.view.View.GONE
                binding.btnExportarCsv.isEnabled = false
                binding.btnEnviarServidor.isEnabled = false
            }
            binding.progressBar.visibility = android.view.View.GONE
        }
    }

    private fun exportarCsv() {
        if (registrosDoDia.isEmpty()) {
            android.widget.Toast.makeText(this, "Nenhuma bipagem hoje ainda", android.widget.Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            binding.btnExportarCsv.isEnabled = false
            runCatching { CsvExporter.exportar(this@ReportActivity, registrosDoDia) }
                .onSuccess { uri ->
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/csv"
                        putExtra(Intent.EXTRA_STREAM, uri)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    startActivity(Intent.createChooser(intent, getString(R.string.compartilhar_relatorio)))
                }
                .onFailure {
                    android.widget.Toast.makeText(
                        this@ReportActivity,
                        R.string.erro_exportar_csv,
                        android.widget.Toast.LENGTH_LONG
                    ).show()
                }
            binding.btnExportarCsv.isEnabled = true
        }
    }

    private fun enviarParaServidor() {
        if (registrosDoDia.isEmpty()) {
            android.widget.Toast.makeText(this, "Nenhuma bipagem hoje ainda", android.widget.Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            binding.btnEnviarServidor.isEnabled = false
            binding.btnEnviarServidor.text = getString(R.string.enviando_para_servidor)

            when (val resultado = ScanSyncService.enviar(this@ReportActivity, registrosDoDia)) {
                is ScanSyncService.Resultado.Sucesso -> {
                    android.widget.Toast.makeText(
                        this@ReportActivity,
                        getString(R.string.envio_concluido, resultado.salvos, resultado.duplicados),
                        android.widget.Toast.LENGTH_LONG
                    ).show()
                }
                is ScanSyncService.Resultado.Erro -> {
                    android.widget.Toast.makeText(
                        this@ReportActivity,
                        getString(R.string.erro_enviar_servidor, resultado.mensagem),
                        android.widget.Toast.LENGTH_LONG
                    ).show()
                }
            }

            binding.btnEnviarServidor.text = getString(R.string.enviar_para_servidor)
            binding.btnEnviarServidor.isEnabled = true
        }
    }
}
