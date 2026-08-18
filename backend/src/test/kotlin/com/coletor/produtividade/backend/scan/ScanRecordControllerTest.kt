package com.coletor.produtividade.backend.scan

import com.coletor.produtividade.backend.AbstractIntegrationTest
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

@SpringBootTest
@AutoConfigureMockMvc
class ScanRecordControllerTest : AbstractIntegrationTest() {

    @Autowired
    lateinit var mockMvc: MockMvc

    @Autowired
    lateinit var repository: ScanRecordRepository

    @AfterEach
    fun limpar() {
        repository.deleteAll()
    }

    @Test
    fun `lote valido e salvo e retorna 201`() {
        mockMvc.perform(
            post("/api/scan-records")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {"registros": [
                        {"deviceId":"coletor-01","cdb":"A01-02","os":"12345","ean":"7891000100103","quantidadeCaixas":3,"coletadoEm":"2026-08-17T11:00:00"}
                    ]}
                    """.trimIndent()
                )
        )
            .andExpect(status().isCreated)
            .andExpect(jsonPath("$.salvos.length()").value(1))
            .andExpect(jsonPath("$.duplicados").value(0))
    }

    @Test
    fun `cdb em branco e rejeitado com 400`() {
        mockMvc.perform(
            post("/api/scan-records")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {"registros": [
                        {"deviceId":"coletor-01","cdb":"","ean":"7891000100103","quantidadeCaixas":1,"coletadoEm":"2026-08-17T11:00:00"}
                    ]}
                    """.trimIndent()
                )
        )
            .andExpect(status().isBadRequest)

        assert(repository.count() == 0L)
    }

    @Test
    fun `reenvio do mesmo lote nao duplica registro`() {
        val payload = """
            {"registros": [
                {"deviceId":"coletor-01","cdb":"A01-02","os":"12345","ean":"7891000100103","quantidadeCaixas":3,"coletadoEm":"2026-08-17T11:00:00"}
            ]}
        """.trimIndent()

        mockMvc.perform(post("/api/scan-records").contentType(MediaType.APPLICATION_JSON).content(payload))
            .andExpect(status().isCreated)
            .andExpect(jsonPath("$.duplicados").value(0))

        mockMvc.perform(post("/api/scan-records").contentType(MediaType.APPLICATION_JSON).content(payload))
            .andExpect(status().isCreated)
            .andExpect(jsonPath("$.salvos.length()").value(0))
            .andExpect(jsonPath("$.duplicados").value(1))

        assert(repository.count() == 1L)
    }
}
