package com.example.springboot;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Teste de integração: sobe a aplicação inteira (controller + serviço + JPA + H2 em memória)
// e percorre o ciclo de vida completo de um produto, como um cliente real faria.
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ProductApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private String criar(String nome, String valor) throws Exception {
        String resposta = mockMvc.perform(post("/products").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"" + nome + "\",\"value\":" + valor + "}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(resposta, "$.id");
    }

    @Test
    void cicloCompletoCriarBuscarAtualizarEExcluir() throws Exception {
        String id = criar("Monitor", "799.90");

        mockMvc.perform(get("/products/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Monitor"))
                .andExpect(jsonPath("$.value").value(799.90));

        mockMvc.perform(put("/products/" + id).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Monitor 27\",\"value\":899.00}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Monitor 27"));

        mockMvc.perform(get("/products/" + id))
                .andExpect(jsonPath("$.value").value(899.00));

        mockMvc.perform(delete("/products/" + id)).andExpect(status().isNoContent());
        mockMvc.perform(get("/products/" + id)).andExpect(status().isNotFound());
        mockMvc.perform(delete("/products/" + id)).andExpect(status().isNotFound());
    }

    @Test
    void filtroPorNomeIgnoraMaiusculas() throws Exception {
        criar("Cadeira Gamer", "1200.00");
        criar("Mesa", "500.00");

        mockMvc.perform(get("/products").param("name", "CADEIRA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("Cadeira Gamer"));
    }

    @Test
    void validacaoImpedeSalvarDadosInvalidos() throws Exception {
        mockMvc.perform(post("/products").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\",\"value\":-1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").exists())
                .andExpect(jsonPath("$.errors.value").exists());
    }
}
