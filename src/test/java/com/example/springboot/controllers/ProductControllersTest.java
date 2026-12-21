package com.example.springboot.controllers;

import com.example.springboot.exceptions.ProductNotFoundException;
import com.example.springboot.models.ProductModel;
import com.example.springboot.services.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// @WebMvcTest sobe só a camada web (controller + handler de erros). O serviço é
// substituído por um mock, então não precisa de banco nem do contexto inteiro.
@WebMvcTest(ProductControllers.class)
class ProductControllersTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductService service;

    private static ProductModel produto(UUID id, String nome, String valor) {
        ProductModel p = new ProductModel();
        p.setIdProduct(id);
        p.setName(nome);
        p.setValue(new BigDecimal(valor));
        return p;
    }

    private static final String JSON_VALIDO = "{\"name\":\"Mouse\",\"value\":49.90}";

    // ---------- POST ----------

    @Test
    void postValidoRetorna201ComLocation() throws Exception {
        UUID id = UUID.randomUUID();
        when(service.create(any())).thenReturn(produto(id, "Mouse", "49.90"));

        mockMvc.perform(post("/products").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", org.hamcrest.Matchers.endsWith("/products/" + id)))
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.name").value("Mouse"))
                .andExpect(jsonPath("$.value").value(49.90));
    }

    @Test
    void postComNomeEmBrancoRetorna400ComErroDoCampo() throws Exception {
        mockMvc.perform(post("/products").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"  \",\"value\":10}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").value("O nome é obrigatório"));
    }

    @Test
    void postComValorNegativoOuZeroRetorna400() throws Exception {
        mockMvc.perform(post("/products").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Mouse\",\"value\":-5}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.value").value("O valor deve ser maior que zero"));

        mockMvc.perform(post("/products").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Mouse\",\"value\":0}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void postSemValorRetorna400() throws Exception {
        mockMvc.perform(post("/products").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Mouse\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.value").value("O valor é obrigatório"));
    }

    @Test
    void postComJsonMalformadoOuTipoErradoRetorna400() throws Exception {
        mockMvc.perform(post("/products").contentType(MediaType.APPLICATION_JSON).content("{nao-e-json"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post("/products").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Mouse\",\"value\":\"abc\"}"))
                .andExpect(status().isBadRequest());
    }

    // ---------- GET ----------

    @Test
    void getListaProdutos() throws Exception {
        when(service.findAll(null)).thenReturn(List.of(
                produto(UUID.randomUUID(), "Mouse", "10.00"),
                produto(UUID.randomUUID(), "Teclado", "20.00")));

        mockMvc.perform(get("/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("Mouse"));
    }

    @Test
    void getComParametroNamePassaOFiltroParaOServico() throws Exception {
        when(service.findAll("mou")).thenReturn(List.of(produto(UUID.randomUUID(), "Mouse", "10.00")));

        mockMvc.perform(get("/products").param("name", "mou"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
        verify(service).findAll("mou");
    }

    @Test
    void getPorIdExistenteRetorna200() throws Exception {
        UUID id = UUID.randomUUID();
        when(service.findById(id)).thenReturn(produto(id, "Mouse", "10.00"));

        mockMvc.perform(get("/products/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()));
    }

    @Test
    void getPorIdInexistenteRetorna404() throws Exception {
        UUID id = UUID.randomUUID();
        when(service.findById(id)).thenThrow(new ProductNotFoundException(id));

        mockMvc.perform(get("/products/" + id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Produto não encontrado"));
    }

    @Test
    void getComIdQueNaoEUuidRetorna400() throws Exception {
        mockMvc.perform(get("/products/abc")).andExpect(status().isBadRequest());
    }

    // ---------- PUT ----------

    @Test
    void putValidoRetorna200() throws Exception {
        UUID id = UUID.randomUUID();
        when(service.update(eq(id), any())).thenReturn(produto(id, "Teclado", "99.00"));

        mockMvc.perform(put("/products/" + id).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Teclado\",\"value\":99.00}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Teclado"));
    }

    @Test
    void putInvalidoRetorna400() throws Exception {
        mockMvc.perform(put("/products/" + UUID.randomUUID()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\",\"value\":1}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void putEmProdutoInexistenteRetorna404() throws Exception {
        UUID id = UUID.randomUUID();
        when(service.update(eq(id), any())).thenThrow(new ProductNotFoundException(id));

        mockMvc.perform(put("/products/" + id).contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
                .andExpect(status().isNotFound());
    }

    // ---------- DELETE ----------

    @Test
    void deleteRetorna204SemCorpo() throws Exception {
        UUID id = UUID.randomUUID();

        mockMvc.perform(delete("/products/" + id)).andExpect(status().isNoContent());
        verify(service).delete(id);
    }

    @Test
    void deleteEmProdutoInexistenteRetorna404() throws Exception {
        UUID id = UUID.randomUUID();
        doThrow(new ProductNotFoundException(id)).when(service).delete(id);

        mockMvc.perform(delete("/products/" + id)).andExpect(status().isNotFound());
    }
}
